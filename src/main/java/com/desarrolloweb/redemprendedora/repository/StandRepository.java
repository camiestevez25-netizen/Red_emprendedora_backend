package com.desarrolloweb.redemprendedora.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import com.desarrolloweb.redemprendedora.entity.Stand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.desarrolloweb.redemprendedora.enums.EstadoPago;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface StandRepository extends JpaRepository<Stand, Integer>, JpaSpecificationExecutor<Stand> {

    @Query("SELECT s FROM Stand s WHERE s.evento.idEvento = :idEvento")
    List<Stand> findByEventoId(@Param("idEvento") Integer idEvento);

    @Query("SELECT s FROM Stand s WHERE s.evento.idEvento = :idEvento AND s.estadoStand = true")
    List<Stand> findDisponiblesByEventoId(@Param("idEvento") Integer idEvento);

    @Query("SELECT s FROM Stand s WHERE s.evento.idEvento = :idEvento AND s.estadoStand = false")
    List<Stand> findOcupadosByEventoId(@Param("idEvento") Integer idEvento);

    @Query("SELECT s FROM Stand s WHERE s.evento.idEvento = :idEvento AND s.numeroStand = :numeroStand")
    Optional<Stand> findByEventoIdEventoAndNumeroStand(Integer idEvento, Integer numeroStand);
    @Query("SELECT COUNT(s) FROM Stand s WHERE s.evento.idEvento = :idEvento AND s.estadoStand = false")
    Long countOcupadosByEventoId(@Param("idEvento") Integer idEvento);

    @Query("SELECT s FROM Stand s WHERE s.usuario.idUsuario = :idUsuario")
    List<Stand> findByUsuarioId(@Param("idUsuario") Long idUsuario);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Stand s WHERE s.idStand = :idStand")
    Optional<Stand> findByIdParaReservar(@Param("idStand") Integer idStand);

    @Query("SELECT COUNT(s) FROM Stand s WHERE s.evento.idEvento = :idEvento AND s.estadoStand = true")
    Long countDisponiblesByEventoId(@Param("idEvento") Integer idEvento);

    // Stands ocupados (reservados, pagos o pendientes) de un rubro en una feria
    @Query("SELECT COUNT(s) FROM Stand s WHERE s.evento.idEvento = :idEvento AND s.estadoStand = false "
            + "AND LOWER(s.usuario.tipoEmprendimiento) = LOWER(:rubro)")
    long countOcupadosPorRubro(@Param("idEvento") Integer idEvento, @Param("rubro") String rubro);

    // [rubro, cantidad de stands ocupados] de una feria
    @Query("SELECT s.usuario.tipoEmprendimiento, COUNT(s) FROM Stand s "
            + "WHERE s.evento.idEvento = :idEvento AND s.estadoStand = false "
            + "AND s.usuario.tipoEmprendimiento IS NOT NULL GROUP BY s.usuario.tipoEmprendimiento")
    List<Object[]> contarOcupadosPorRubro(@Param("idEvento") Integer idEvento);

    // Reservas pendientes cuyo plazo de pago ya venció
    List<Stand> findByEstadoPagoAndReservadoHastaBefore(EstadoPago estadoPago, Instant limite);
}
