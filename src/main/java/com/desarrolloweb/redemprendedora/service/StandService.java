package com.desarrolloweb.redemprendedora.service;

import com.desarrolloweb.redemprendedora.dto.StandFiltroDTO;
import com.desarrolloweb.redemprendedora.dto.StandRequestDTO;
import com.desarrolloweb.redemprendedora.dto.StandResponseDTO;
import com.desarrolloweb.redemprendedora.dto.PagoDTOs.CuposEvento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StandService {

    StandResponseDTO crearStand(StandRequestDTO standRequestDTO);

    Page<StandResponseDTO> listarStands(StandFiltroDTO filtro, Pageable pageable);

    StandResponseDTO obtenerStandPorId(Integer id);

    StandResponseDTO actualizarStand(Integer id, StandRequestDTO standRequestDTO);

    void eliminarStand(Integer id);

    StandResponseDTO obtenerEventoPorStand(Integer id);

    long contarStandsOcupadosPorEvento(Integer idEvento);

    boolean existeStandConNumeroEnEvento(Integer idEvento, Integer numeroStand);

    StandResponseDTO reservarStand(Integer idStand, String emailUsuario);

    // Quien reservó: si el stand está PENDIENTE se libera; si ya está PAGADO queda como CANCELACION_SOLICITADA.
    // La organizadora de la feria siempre lo libera.
    StandResponseDTO cancelarReserva(Integer idStand, String emailActor);

    // La organizadora rechaza el pedido de cancelación: el stand vuelve a PAGADO
    StandResponseDTO rechazarCancelacion(Integer idStand);

    // Mercado Pago confirmó el pago de la reserva (la usuaria es idUsuario)
    StandResponseDTO confirmarPago(Integer idStand, Long idUsuario, String idPagoMp);

    // Libera los stands PENDIENTES cuyo plazo de pago venció. Devuelve cuántos liberó.
    int liberarReservasVencidas();

    // Cuántos stands de cada rubro hay reservados y cuántos lugares quedan (máx. por rubro de la feria)
    CuposEvento cuposPorEvento(Integer idEvento);
}