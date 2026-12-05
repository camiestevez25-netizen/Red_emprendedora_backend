package com.desarrolloweb.redemprendedora.service;

import com.desarrolloweb.redemprendedora.dto.CeldaRequestDTO;
import com.desarrolloweb.redemprendedora.dto.CeldaResponseDTO;
import com.desarrolloweb.redemprendedora.dto.MapaRequestDTO;
import com.desarrolloweb.redemprendedora.dto.MapaResponseDTO;
import com.desarrolloweb.redemprendedora.entity.CeldaMapa;
import com.desarrolloweb.redemprendedora.entity.Evento;
import com.desarrolloweb.redemprendedora.entity.Stand;
import com.desarrolloweb.redemprendedora.enums.TipoCelda;
import com.desarrolloweb.redemprendedora.exception.OperacionInvalidadException;
import com.desarrolloweb.redemprendedora.exception.ResourceNotFoundException;
import com.desarrolloweb.redemprendedora.repository.CeldaMapaRepository;
import com.desarrolloweb.redemprendedora.repository.EventoRepository;
import com.desarrolloweb.redemprendedora.repository.StandRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MapaService {

    // Cada celda mide 3 x 3 m
    private static final BigDecimal METROS_POR_CELDA = BigDecimal.valueOf(9);

    private final StandRepository standRepository;
    private final CeldaMapaRepository celdaMapaRepository;
    private final EventoRepository eventoRepository;

    public MapaService(StandRepository standRepository,
                       CeldaMapaRepository celdaMapaRepository,
                       EventoRepository eventoRepository) {
        this.standRepository = standRepository;
        this.celdaMapaRepository = celdaMapaRepository;
        this.eventoRepository = eventoRepository;
    }

    // Valida el diseño y deja en el evento el tamaño del mapa y los m² (filas x columnas x 9).
    // Se llama ANTES de guardar el evento. Devuelve las celdas que no son stands, por posición.
    public Map<String, TipoCelda> prepararMapa(Evento evento, MapaRequestDTO mapa) {
        int filas = mapa.getFilas();
        int columnas = mapa.getColumnas();
        Map<String, TipoCelda> especiales = new HashMap<>();

        List<CeldaRequestDTO> celdas = (mapa.getCeldas() != null) ? mapa.getCeldas() : new ArrayList<>();
        for (CeldaRequestDTO celda : celdas) {
            if (celda.getFila() < 1 || celda.getFila() > filas
                    || celda.getColumna() < 1 || celda.getColumna() > columnas) {
                throw new OperacionInvalidadException("La celda (" + celda.getFila() + ", " + celda.getColumna()
                        + ") está fuera del mapa de " + filas + " x " + columnas);
            }

            TipoCelda tipo = TipoCelda.buscarPorCodigo(celda.getTipo());
            if (tipo == null || tipo == TipoCelda.STAND) {
                throw new OperacionInvalidadException("El tipo de celda '" + celda.getTipo()
                        + "' no es válido. En las celdas van solo las que no son stands: "
                        + TipoCelda.codigosValidos().replace("STAND, ", ""));
            }

            String posicion = clave(celda.getFila(), celda.getColumna());
            if (especiales.containsKey(posicion)) {
                throw new OperacionInvalidadException("La celda (" + celda.getFila() + ", "
                        + celda.getColumna() + ") está repetida");
            }
            especiales.put(posicion, tipo);
        }

        if (especiales.size() == filas * columnas) {
            throw new OperacionInvalidadException("El mapa tiene que tener al menos un stand");
        }

        evento.setFilasMapa(filas);
        evento.setColumnasMapa(columnas);
        evento.setMetrosCuadrados(METROS_POR_CELDA.multiply(BigDecimal.valueOf((long) filas * columnas)));
        return especiales;
    }

    // Crea un stand por cada celda que no es especial y guarda las celdas especiales.
    // Se llama DESPUÉS de guardar el evento. Los stands se numeran de izquierda a derecha y de arriba abajo.
    @Transactional
    public void generar(Evento evento, Map<String, TipoCelda> especiales) {
        if (evento.getPrecioStand() == null) {
            throw new OperacionInvalidadException("Para generar los stands hay que cargar el precio del stand");
        }

        List<Stand> stands = new ArrayList<>();
        List<CeldaMapa> celdas = new ArrayList<>();
        int numero = 1;

        for (int fila = 1; fila <= evento.getFilasMapa(); fila++) {
            for (int columna = 1; columna <= evento.getColumnasMapa(); columna++) {
                TipoCelda tipo = especiales.get(clave(fila, columna));
                if (tipo == null) {
                    Stand stand = new Stand();
                    stand.setEvento(evento);
                    stand.setNumeroStand(numero++);
                    stand.setFila(fila);
                    stand.setColumna(columna);
                    stand.setCostoStand(evento.getPrecioStand());
                    stand.setEstadoStand(true);
                    stands.add(stand);
                } else {
                    CeldaMapa celda = new CeldaMapa();
                    celda.setEvento(evento);
                    celda.setFila(fila);
                    celda.setColumna(columna);
                    celda.setTipo(tipo);
                    celdas.add(celda);
                }
            }
        }

        standRepository.saveAll(stands);
        celdaMapaRepository.saveAll(celdas);
    }

    // Borra los stands y las celdas de una feria (para rediseñar el mapa o borrar la feria).
    // Solo se llama cuando la feria no tiene stands reservados.
    @Transactional
    public void borrar(Integer idEvento) {
        standRepository.deleteAll(standRepository.findByEventoId(idEvento));
        // flush: que los stands viejos se borren antes de crear los nuevos
        standRepository.flush();
        celdaMapaRepository.deleteByEventoId(idEvento);
    }

    // Cuando cambia el precio de la feria, se actualizan los stands libres.
    // Los reservados mantienen el precio con el que se reservaron.
    @Transactional
    public void actualizarPrecioStandsLibres(Evento evento) {
        List<Stand> libres = standRepository.findDisponiblesByEventoId(evento.getIdEvento());
        libres.forEach(stand -> stand.setCostoStand(evento.getPrecioStand()));
        standRepository.saveAll(libres);
    }

    @Transactional(readOnly = true)
    public MapaResponseDTO obtener(Integer idEvento) {
        Evento evento = eventoRepository.findById(idEvento)
                .orElseThrow(() -> new ResourceNotFoundException("Evento no encontrado con id: " + idEvento));

        List<Stand> stands = new ArrayList<>(standRepository.findByEventoId(idEvento));
        stands.sort(Comparator.comparing(Stand::getNumeroStand));

        MapaResponseDTO respuesta = new MapaResponseDTO();

        if (evento.getFilasMapa() != null) {
            // Mapa diseñado por la organizadora
            respuesta.setFilas(evento.getFilasMapa());
            respuesta.setColumnas(evento.getColumnasMapa());
            respuesta.setAEscala(true);
            for (Stand stand : stands) {
                respuesta.getCeldas().add(celdaDeStand(stand, stand.getFila(), stand.getColumna()));
            }
            for (CeldaMapa celda : celdaMapaRepository.findByEventoId(idEvento)) {
                respuesta.getCeldas().add(celdaEspecial(celda));
            }
            respuesta.getCeldas().sort(Comparator.comparing(CeldaResponseDTO::getFila)
                    .thenComparing(CeldaResponseDTO::getColumna));
        } else {
            // Feria creada antes del mapa: grilla simple, lo más cuadrada posible
            int cantidad = stands.size();
            int columnas = (int) Math.ceil(Math.sqrt(cantidad));
            int filas = (columnas == 0) ? 0 : (int) Math.ceil((double) cantidad / columnas);
            respuesta.setFilas(filas);
            respuesta.setColumnas(columnas);
            respuesta.setAEscala(false);
            for (int i = 0; i < cantidad; i++) {
                respuesta.getCeldas().add(celdaDeStand(stands.get(i), i / columnas + 1, i % columnas + 1));
            }
        }
        return respuesta;
    }

    private CeldaResponseDTO celdaDeStand(Stand stand, int fila, int columna) {
        CeldaResponseDTO dto = new CeldaResponseDTO();
        dto.setFila(fila);
        dto.setColumna(columna);
        dto.setTipo(TipoCelda.STAND.name());
        dto.setIdStand(stand.getIdStand());
        dto.setNumeroStand(stand.getNumeroStand());
        dto.setEstadoStand(stand.getEstadoStand());
        return dto;
    }

    private CeldaResponseDTO celdaEspecial(CeldaMapa celda) {
        CeldaResponseDTO dto = new CeldaResponseDTO();
        dto.setFila(celda.getFila());
        dto.setColumna(celda.getColumna());
        dto.setTipo(celda.getTipo().name());
        dto.setNombreEspacio(celda.getTipo().getNombre());
        return dto;
    }

    // "3-5" = fila 3, columna 5
    private String clave(int fila, int columna) {
        return fila + "-" + columna;
    }
}