package com.desarrolloweb.redemprendedora.service;

import com.desarrolloweb.redemprendedora.dto.LocalidadDTO;
import com.desarrolloweb.redemprendedora.entity.Localidad;
import com.desarrolloweb.redemprendedora.repository.LocalidadRepository;
import com.desarrolloweb.redemprendedora.exception.ResourceNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class LocalidadService {
    private final LocalidadRepository repository;

    public LocalidadService(LocalidadRepository repository) {
        this.repository = repository;
    }

    public List<LocalidadDTO> obtenerTodas() {
        return repository.findAllByOrderByNombreLocalidadAsc().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public LocalidadDTO obtenerPorId(Long id) {
        Localidad localidad = buscarEntidadPorId(id);
        return convertirADTO(localidad);
    }

    public LocalidadDTO crear(LocalidadDTO dto) {
        Localidad localidad = new Localidad();
        completarDatos(localidad, dto, null);
        return convertirADTO(repository.save(localidad));
    }

    public LocalidadDTO actualizar(Long id, LocalidadDTO dto) {
        Localidad localidad = buscarEntidadPorId(id);
        completarDatos(localidad, dto, id);
        return convertirADTO(repository.save(localidad));
    }

    public void eliminar(Long id) {
        Localidad localidad = buscarEntidadPorId(id);
        try {
            repository.delete(localidad);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException(
                    "No se puede eliminar la localidad porque tiene usuarios o eventos asociados");
        }
    }

    // Limpia los textos, controla que no esté repetida y los guarda en la entidad.
    // idActual es la localidad que se está editando (null si es nueva).
    private void completarDatos(Localidad localidad, LocalidadDTO dto, Long idActual) {
        String nombre = limpiar(dto.getNombreLocalidad());
        String provincia = limpiar(dto.getProvinciaLocalidad());
        String partido = limpiar(dto.getPartido());

        if (estaRepetida(nombre, partido, idActual)) {
            throw new IllegalArgumentException(
                    "Ya existe la localidad " + nombre + " en el partido de " + partido);
        }
        localidad.setNombreLocalidad(nombre);
        localidad.setProvinciaLocalidad(provincia);
        localidad.setPartido(partido);
    }

    // Repetida = mismo partido y mismo nombre sin importar tildes, mayúsculas ni espacios.
    // Ej: "Junín", "junin" y "  JUNIN " cuentan como la misma.
    private boolean estaRepetida(String nombre, String partido, Long idActual) {
        String buscado = normalizar(nombre);
        return repository.findByPartidoIgnoreCase(partido).stream()
                .filter(l -> !Objects.equals(l.getIdLocalidad(), idActual))
                .anyMatch(l -> normalizar(l.getNombreLocalidad()).equals(buscado));
    }

    // Saca espacios de más: "  Villa   Gesell " -> "Villa Gesell"
    private String limpiar(String texto) {
        return texto == null ? null : texto.trim().replaceAll("\\s+", " ");
    }

    // Saca tildes y pasa a minúsculas: "Junín" -> "junin"
    private String normalizar(String texto) {
        String limpio = limpiar(texto);
        if (limpio == null) return "";
        return Normalizer.normalize(limpio, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase();
    }

    private Localidad buscarEntidadPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Localidad no encontrada con id: " + id));
    }

    private LocalidadDTO convertirADTO(Localidad localidad) {
        return new LocalidadDTO(
                localidad.getIdLocalidad(),
                localidad.getNombreLocalidad(),
                localidad.getProvinciaLocalidad(),
                localidad.getPartido());
    }
}