package com.desarrolloweb.redemprendedora.service;

import com.desarrolloweb.redemprendedora.dto.EventoRequestDTO;
import com.desarrolloweb.redemprendedora.dto.EventoResponseDTO;
import com.desarrolloweb.redemprendedora.dto.EventoUpdateDTO;
import com.desarrolloweb.redemprendedora.entity.Evento;
import com.desarrolloweb.redemprendedora.entity.Stand;
import com.desarrolloweb.redemprendedora.repository.StandRepository;
import com.desarrolloweb.redemprendedora.enums.EstadoEvento;
import com.desarrolloweb.redemprendedora.exception.ResourceNotFoundException;
import com.desarrolloweb.redemprendedora.exception.OperacionInvalidadException;
import com.desarrolloweb.redemprendedora.repository.EventoRepository;
import com.desarrolloweb.redemprendedora.entity.Localidad;
import com.desarrolloweb.redemprendedora.entity.Usuario;
import com.desarrolloweb.redemprendedora.enums.RolEnum;
import com.desarrolloweb.redemprendedora.repository.LocalidadRepository;
import com.desarrolloweb.redemprendedora.repository.UsuarioRepository;
import com.desarrolloweb.redemprendedora.enums.TipoCelda;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.Map;

@Service
public class EventoService {

    // Acepta "2026-9-20" y "2026-09-20", pero rechaza fechas inexistentes como 2026-02-31 o 2026-09-119
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("uuuu-M-d").withResolverStyle(ResolverStyle.STRICT);

    // Las ferias son en Argentina: "hoy" es el día de acá, no el del servidor (Railway usa UTC)
    private static final ZoneId ZONA_ARGENTINA =
            ZoneId.of("America/Argentina/Buenos_Aires");

    // Palabras que quedan en minúscula dentro del nombre (salvo que sean la primera)
    private static final Set<String> PALABRAS_MENORES = Set.of(
            "de", "del", "la", "las", "el", "los", "y", "e", "o", "u",
            "en", "a", "al", "con", "por", "para");

    private final EventoRepository eventoRepository;
    private final StandRepository standRepository;
    private final LocalidadRepository localidadRepository;
    private final UsuarioRepository usuarioRepository;
    private final MapaService mapaService;
    private final MailService mailService;
    private final FotoService fotoService;

    public EventoService(EventoRepository eventoRepository,
                         StandRepository standRepository,
                         LocalidadRepository localidadRepository,
                         UsuarioRepository usuarioRepository,
                         MapaService mapaService,
                         MailService mailService,
                         FotoService fotoService) {
        this.eventoRepository = eventoRepository;
        this.standRepository = standRepository;
        this.localidadRepository = localidadRepository;
        this.usuarioRepository = usuarioRepository;
        this.mapaService = mapaService;
        this.mailService = mailService;
        this.fotoService = fotoService;
    }

    // @Transactional: si falla la creación de los stands, tampoco se guarda el evento
    @Transactional
    public EventoResponseDTO crear(EventoRequestDTO dto, String emailOrganizador) {
        LocalDate inicio = parsearFecha(dto.getFechaInicio(), "fechaInicio");
        LocalDate fin = parsearFecha(dto.getFechaFin(), "fechaFin");
        validarRango(inicio, fin);

        Evento evento = new Evento();
        evento.setNombre(normalizarNombre(dto.getNombre()));
        evento.setFechaInicio(inicio.toString());
        evento.setFechaFin(fin.toString());
        evento.setEstado(EstadoEvento.ACTIVO.getValor());

        evento.setLocalidad(buscarLocalidad(dto.getIdLocalidad()));
        evento.setUsuario(buscarOrganizador(emailOrganizador));

        BigDecimal precio = (dto.getPrecioEntrada() != null) ? dto.getPrecioEntrada() : BigDecimal.ZERO;
        evento.setPrecioEntrada(precio);

        evento.setPrecioStand(dto.getPrecioStand());
        if (dto.getCupoPorRubro() != null) evento.setCupoPorRubro(dto.getCupoPorRubro());

        // Valida el mapa y calcula filas, columnas y m² antes de guardar
        Map<String, TipoCelda> especiales = mapaService.prepararMapa(evento, dto.getMapa());

        Evento guardado = eventoRepository.save(evento);
        mapaService.generar(guardado, especiales);
        return mapearAResponse(guardado);
    }

    public List<EventoResponseDTO> listar(String estado, Long idLocalidad, Long idUsuario) {
        EstadoEvento estadoEvento = null;
        if (estado != null && !estado.isBlank()) {
            estadoEvento = EstadoEvento.buscarPorValor(estado);
            if (estadoEvento == null) {
                throw new OperacionInvalidadException("El estado '" + estado + "' no es válido. Los estados válidos son: " + EstadoEvento.valoresValidos());
            }
        }

        // Se filtra por el estao calculado (no el guardao): una feria Activa que ya terminó cuenta como Finalizada.
        String estadoBuscado = (estadoEvento == null) ? null : estadoEvento.getValor();
        LocalDate hoy = LocalDate.now(ZONA_ARGENTINA);

        return eventoRepository.findAll().stream()
                .filter(e -> estadoBuscado == null || estadoBuscado.equals(estadoActual(e, hoy)))

                // Si mandan idLocalidad, quedan solo los eventos de esa localidad
                .filter(e -> idLocalidad == null
                        || (e.getLocalidad() != null && e.getLocalidad().getIdLocalidad().equals(idLocalidad)))
                // Si mandan idUsuario, quedan solo los eventos de ese organizador
                .filter(e -> idUsuario == null
                        || (e.getUsuario() != null && e.getUsuario().getIdUsuario().equals(idUsuario)))
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    public EventoResponseDTO obtenerPorId(Integer id) {
        Evento evento = buscarOFallar(id);
        return mapearAResponse(evento);
    }

    private Localidad buscarLocalidad(Long idLocalidad) {
        return localidadRepository.findById(idLocalidad)
                .orElseThrow(() -> new ResourceNotFoundException("Localidad no encontrada con id: " + idLocalidad));
    }

    // Busca el usuario y controla que tenga rol Organizador (RF-02)
    private Usuario buscarOrganizador(String email) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con email: " + email));

        if (!usuario.tieneRol(RolEnum.ORGANIZADOR)) {
            throw new OperacionInvalidadException("Solo un Organizador puede crear eventos");
        }
        return usuario;
    }

    @Transactional
    public EventoResponseDTO actualizar(Integer id, EventoUpdateDTO dto) {
        Evento evento = buscarOFallar(id);

        if (EstadoEvento.CANCELADO.getValor().equals(evento.getEstado())) {
            throw new OperacionInvalidadException("No se puede editar un evento cancelado");
        }

        if (dto.getNombre() != null) {
            if (dto.getNombre().isBlank()) {
                throw new OperacionInvalidadException("El nombre no puede estar vacío");
            }
            evento.setNombre(normalizarNombre(dto.getNombre()));
        }

        // Si se cambia solo una fecha, se compara contra la que ya estaba guardada
        if (dto.getFechaInicio() != null || dto.getFechaFin() != null) {
            LocalDate inicio = parsearFecha(
                    dto.getFechaInicio() != null ? dto.getFechaInicio() : evento.getFechaInicio(), "fechaInicio");
            LocalDate fin = parsearFecha(
                    dto.getFechaFin() != null ? dto.getFechaFin() : evento.getFechaFin(), "fechaFin");
            validarRango(inicio, fin);
            evento.setFechaInicio(inicio.toString());
            evento.setFechaFin(fin.toString());
        }

        if (dto.getPrecioEntrada() != null) evento.setPrecioEntrada(dto.getPrecioEntrada());
        if (dto.getCupoPorRubro() != null) evento.setCupoPorRubro(dto.getCupoPorRubro());

        // El precio nuevo se aplica a los stands libres (los reservados mantienen el suyo)
        if (dto.getPrecioStand() != null) {
            evento.setPrecioStand(dto.getPrecioStand());
            mapaService.actualizarPrecioStandsLibres(evento);
        }

        // Rediseñar el mapa: se borran los stands y celdas y se generan de nuevo
        if (dto.getMapa() != null) {
            if (tieneStandsReservados(evento)) {
                throw new OperacionInvalidadException(
                        "No se puede cambiar el mapa: la feria ya tiene stands reservados");
            }
            Map<String, TipoCelda> especiales = mapaService.prepararMapa(evento, dto.getMapa());
            mapaService.borrar(evento.getIdEvento());
            mapaService.generar(evento, especiales);
        }

        if (dto.getIdLocalidad() != null) {
            evento.setLocalidad(buscarLocalidad(dto.getIdLocalidad()));
        }

        Evento actualizado = eventoRepository.save(evento);
        return mapearAResponse(actualizado);
    }

    @Transactional
    public String eliminar(Integer id) {
        Evento evento = buscarOFallar(id);

        // Si ya estaba cancelada no se vuelve a avisar a las emprendedoras
        if (EstadoEvento.CANCELADO.getValor().equals(evento.getEstado())) {
            return "La feria ya estaba cancelada";
        }

        if (tieneStandsReservados(evento)) {
            evento.setEstado(EstadoEvento.CANCELADO.getValor());
            eventoRepository.save(evento);
            avisarCancelacion(evento);
            return "El evento tiene stands reservados, por eso se canceló en lugar de borrarse. "
                    + "Les avisamos por mail a las emprendedoras que habían reservado";
        }

        // Las fotos también, y además se sacan en Cloudinary para no dejar imagenes sueltas
        fotoService.borrarTodasDeLaFeria(id);

        //Los stands libres y las celdas del mapa no tienen historial: se borran junto con el evento
        mapaService.borrar(id);
        eventoRepository.delete(evento);
        return "Evento eliminado";
    }

    // Lo llama StandService cuando se reservva el último stand libre
    @Transactional
    public void marcarComoAgotado(Integer idEvento) {
        Evento evento = buscarOFallar(idEvento);

        if (EstadoEvento.CANCELADO.getValor().equals(evento.getEstado())) {
            throw new OperacionInvalidadException("No se puede reservar en un evento cancelado.");
        }

        if (EstadoEvento.AGOTADO.getValor().equals(evento.getEstado())) {
            return; // ya estaba agotado, no hay nada que cambiar.
        }

        evento.setEstado(EstadoEvento.AGOTADO.getValor());
        eventoRepository.save(evento);
    }

    //Lo llama StandService cuando se libera un stand de un evento agotado
    @Transactional
    public void reactivar(Integer idEvento) {
        Evento evento = buscarOFallar(idEvento);

        //Solo un evento agotado vuelve a estar activo. Si está cancelado, sigue cancelado.
        if (EstadoEvento.AGOTADO.getValor().equals(evento.getEstado())) {
            evento.setEstado(EstadoEvento.ACTIVO.getValor());
            eventoRepository.save(evento);
        }
    }

    // Un mail por emprendedora, con todos los stands que había reservado en la feria
    private void avisarCancelacion(Evento evento) {
        // Se agrupan por id de la usuaria: si reservó varios stands, le llega un solo mail
        Map<Long, List<Stand>> standsPorUsuaria = standRepository.findOcupadosByEventoId(evento.getIdEvento())
                .stream()
                .filter(stand -> stand.getUsuario() != null)
                .sorted(Comparator.comparing(Stand::getNumeroStand))
                .collect(Collectors.groupingBy(stand -> stand.getUsuario().getIdUsuario(),
                        LinkedHashMap::new, Collectors.toList()));

        String cuandoYDonde = fechasParaMostrar(evento)
                + (evento.getLocalidad() != null ? " en " + evento.getLocalidad().getNombreLocalidad() : "");

        standsPorUsuaria.values().forEach(stands -> mailService.enviarFeriaCancelada(
                stands.get(0).getUsuario().getEmail(),
                stands.get(0).getUsuario().getNombre(),
                evento.getNombre(),
                cuandoYDonde,
                stands.stream().map(Stand::getNumeroStand).toList()));
    }

    // "el 15/12/2026" o "del 15/12/2026 al 16/12/2026"
    private String fechasParaMostrar(Evento evento) {
        String inicio = fechaParaMostrar(evento.getFechaInicio());
        String fin = fechaParaMostrar(evento.getFechaFin());
        return inicio.equals(fin) ? "el " + inicio : "del " + inicio + " al " + fin;
    }

    private String fechaParaMostrar(String fecha) {
        if (fecha == null) {
            return "";
        }
        try {
            return LocalDate.parse(fecha.trim(), FORMATO_FECHA).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (DateTimeParseException e) {
            return fecha; // fecha vieja mal cargada: se muestra como está
        }
    }


    private boolean tieneStandsReservados(Evento evento) {
        return standRepository.countOcupadosByEventoId(evento.getIdEvento()) > 0;
    }

    private Evento buscarOFallar(Integer id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evento no encontrado con id: " + id));
    }

    private LocalDate parsearFecha(String fecha, String campo) {
        try {
            return LocalDate.parse(fecha.trim(), FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            throw new OperacionInvalidadException(
                    "La " + campo + " '" + fecha + "' no es una fecha válida. Formato esperado: aaaa-mm-dd");
        }
    }

    private void validarRango(LocalDate inicio, LocalDate fin) {
        if (inicio.isAfter(fin)) {
            throw new OperacionInvalidadException("La fecha de inicio no puede ser posterior a la fecha de fin");
        }
    }

    // "  feria   DE la PRIMAVERA " -> "Feria de la Primavera"
    private String normalizarNombre(String nombre) {
        String[] palabras = nombre.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT).split(" ");
        StringBuilder resultado = new StringBuilder();
        for (int i = 0; i < palabras.length; i++) {
            String palabra = palabras[i];
            if (i > 0) resultado.append(' ');
            if (i > 0 && PALABRAS_MENORES.contains(palabra)) {
                resultado.append(palabra);
            } else {
                resultado.append(Character.toUpperCase(palabra.charAt(0))).append(palabra.substring(1));
            }
        }
        return resultado.toString();
    }

    // true si la fecha de fin ya pasó ( y no está cancelada). Lo usa StandService para no dejar reservar
    public boolean estaFinalizado(Evento evento) {
        return EstadoEvento.FINALIZADO.getValor().equals(estadoActual(evento, LocalDate.now(ZONA_ARGENTINA)));
    }

    // El estado que se muestra el guardado, salvo que la feria ya haya terminado.
    // Cancelado tiene prioridad: una feria cancelada sigue cancelada aunque haya pasado la fecha
    String estadoActual(Evento evento, LocalDate hoy) {
        if (EstadoEvento.CANCELADO.getValor().equals(evento.getEstado()) || evento.getFechaFin() == null) {
            return evento.getEstado();
        }
        try {
            LocalDate fin = LocalDate.parse(evento.getFechaFin().trim(), FORMATO_FECHA);
            if (fin.isBefore(hoy)) {
                return EstadoEvento.FINALIZADO.getValor();
            }
        } catch (DateTimeParseException e) {
            // Fecha vieja mal cargadda: se muestra el estado guardado
        }
        return evento.getEstado();
    }

    private EventoResponseDTO mapearAResponse(Evento evento) {
        EventoResponseDTO dto = new EventoResponseDTO();
        dto.setId(evento.getIdEvento());
        dto.setNombre(evento.getNombre());
        dto.setFechaInicio(evento.getFechaInicio());
        dto.setFechaFin(evento.getFechaFin());
        dto.setEstado(estadoActual(evento, LocalDate.now(ZONA_ARGENTINA)));
        dto.setPrecioEntrada(evento.getPrecioEntrada());

        boolean gratuita = evento.getPrecioEntrada().compareTo(BigDecimal.ZERO) == 0;
        dto.setEntradaGratuita(gratuita);
        dto.setPrecioEntradaTexto(gratuita ? "Entrada gratuita" : "$ " + evento.getPrecioEntrada().toPlainString());

        dto.setMetrosCuadrados(evento.getMetrosCuadrados());
        dto.setFilasMapa(evento.getFilasMapa());
        dto.setColumnasMapa(evento.getColumnasMapa());
        dto.setPrecioStand(evento.getPrecioStand());
        dto.setCupoPorRubro(evento.getCupoPorRubro());

        // Los eventos creados antes de este cambio no tienen localidad ni organizador
        if (evento.getLocalidad() != null) {
            dto.setIdLocalidad(evento.getLocalidad().getIdLocalidad());
            dto.setNombreLocalidad(evento.getLocalidad().getNombreLocalidad());
        }
        if (evento.getUsuario() != null) {
            dto.setIdUsuario(evento.getUsuario().getIdUsuario());
            dto.setNombreOrganizador(evento.getUsuario().getNombre());
        }
        return dto;
    }
}
