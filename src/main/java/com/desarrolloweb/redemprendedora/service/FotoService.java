package com.desarrolloweb.redemprendedora.service;

import com.desarrolloweb.redemprendedora.dto.FotoResponseDTO;
import com.desarrolloweb.redemprendedora.entity.Evento;
import com.desarrolloweb.redemprendedora.entity.FotoEvento;
import com.desarrolloweb.redemprendedora.entity.Usuario;
import com.desarrolloweb.redemprendedora.exception.BusinessRuleException;
import com.desarrolloweb.redemprendedora.exception.ResourceNotFoundException;
import com.desarrolloweb.redemprendedora.repository.EventoRepository;
import com.desarrolloweb.redemprendedora.repository.FotoEventoRepository;
import com.desarrolloweb.redemprendedora.repository.StandRepository;
import com.desarrolloweb.redemprendedora.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

@Service
public class FotoService {

    public static final int MAXIMO_POR_FERIA = 10;
    public static final long TAMANIO_MAXIMO = 5 * 1024 * 1024; // 5 MB
    private static final Set<String> TIPOS_PERMITIDOS = Set.of("image/jpeg", "image/png", "image/webp");

    private final FotoEventoRepository fotoRepository;
    private final EventoRepository eventoRepository;
    private final StandRepository standRepository;
    private final UsuarioRepository usuarioRepository;
    private final CloudinaryService cloudinaryService;

    public FotoService(FotoEventoRepository fotoRepository,
                       EventoRepository eventoRepository,
                       StandRepository standRepository,
                       UsuarioRepository usuarioRepository,
                       CloudinaryService cloudinaryService) {
        this.fotoRepository = fotoRepository;
        this.eventoRepository = eventoRepository;
        this.standRepository = standRepository;
        this.usuarioRepository = usuarioRepository;
        this.cloudinaryService = cloudinaryService;
    }

    // GET: las fotos de una feria (lo puede ver cualquiera)
    @Transactional(readOnly = true)
    public List<FotoResponseDTO> listar(Integer idEvento) {
        buscarEvento(idEvento);
        return fotoRepository.findByEventoIdEventoOrderByFechaSubidaAsc(idEvento).stream()
                .map(this::convertirADTO)
                .toList();
    }

    // POST: sube la foto a Cloudinary y guarda el link. Los permisos los controla @PreAuthorize (puedeSubir)
    @Transactional
    public FotoResponseDTO subir(Integer idEvento, MultipartFile archivo, String emailUsuario) {
        Evento evento = buscarEvento(idEvento);
        validarArchivo(archivo);
        if (fotoRepository.countByEventoIdEvento(idEvento) >= MAXIMO_POR_FERIA) {
            throw new BusinessRuleException("La feria ya tiene " + MAXIMO_POR_FERIA + " fotos, que es el máximo.");
        }
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        CloudinaryService.FotoSubida subida = cloudinaryService.subir(archivo, "red-emprendedora/ferias/" + idEvento);

        FotoEvento foto = new FotoEvento();
        foto.setUrl(subida.url());
        foto.setIdPublico(subida.idPublico());
        foto.setEvento(evento);
        foto.setUsuario(usuario);
        return convertirADTO(fotoRepository.save(foto));
    }

    // DELETE: la borra de la base y de Cloudinary. Los permisos los controla @PreAuthorize (puedeBorrar)
    @Transactional
    public void borrar(Integer idFoto) {
        FotoEvento foto = fotoRepository.findById(idFoto)
                .orElseThrow(() -> new ResourceNotFoundException("Foto no encontrada con id: " + idFoto));
        String idPublico = foto.getIdPublico();
        fotoRepository.delete(foto);
        cloudinaryService.borrar(idPublico);
    }

    // Lo llama EventoService al borrar una feria: saca sus fotos de la base y de Cloudinary
    @Transactional
    public void borrarTodasDeLaFeria(Integer idEvento) {
        List<FotoEvento> fotos = fotoRepository.findByEventoIdEventoOrderByFechaSubidaAsc(idEvento);
        fotoRepository.deleteAll(fotos);
        fotos.forEach(foto -> cloudinaryService.borrar(foto.getIdPublico()));
    }

    // ---- Permisos (se usan desde @PreAuthorize en FotoController) ----
    // Si la feria o la foto no existe devuelven true, así el service responde 404 (igual que Seguridad).

    // Sube fotos la organizadora de la feria o una emprendedora que tiene un stand reservado en ella
    @Transactional(readOnly = true)
    public boolean puedeSubir(Integer idEvento, Authentication authentication) {
        return eventoRepository.findById(idEvento)
                .map(evento -> esElUsuario(evento.getUsuario(), authentication)
                        || standRepository.findByEventoId(idEvento).stream()
                        .anyMatch(stand -> Boolean.FALSE.equals(stand.getEstadoStand())
                                && esElUsuario(stand.getUsuario(), authentication)))
                .orElse(true);
    }

    // Borra una foto quien la subió o la organizadora de la feria
    @Transactional(readOnly = true)
    public boolean puedeBorrar(Integer idFoto, Authentication authentication) {
        return fotoRepository.findById(idFoto)
                .map(foto -> esElUsuario(foto.getUsuario(), authentication)
                        || esElUsuario(foto.getEvento().getUsuario(), authentication))
                .orElse(true);
    }

    private void validarArchivo(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new BusinessRuleException("Elegí una foto para subir.");
        }
        if (!TIPOS_PERMITIDOS.contains(archivo.getContentType())) {
            throw new BusinessRuleException("La foto tiene que ser JPG, PNG o WebP.");
        }
        if (archivo.getSize() > TAMANIO_MAXIMO) {
            throw new BusinessRuleException("La foto no puede pesar más de 5 MB.");
        }
    }

    private Evento buscarEvento(Integer idEvento) {
        return eventoRepository.findById(idEvento)
                .orElseThrow(() -> new ResourceNotFoundException("Feria no encontrada con id: " + idEvento));
    }

    private boolean esElUsuario(Usuario usuario, Authentication authentication) {
        return usuario != null && authentication != null && usuario.getEmail() != null
                && usuario.getEmail().equalsIgnoreCase(authentication.getName());
    }

    private FotoResponseDTO convertirADTO(FotoEvento foto) {
        Usuario usuario = foto.getUsuario();
        return new FotoResponseDTO(
                foto.getIdFoto(),
                foto.getUrl(),
                foto.getFechaSubida(),
                foto.getEvento().getIdEvento(),
                usuario != null ? usuario.getIdUsuario() : null,
                usuario != null ? usuario.getNombre() : null);
    }
}
