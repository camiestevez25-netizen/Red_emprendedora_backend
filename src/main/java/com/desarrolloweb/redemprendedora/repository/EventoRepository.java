package com.desarrolloweb.redemprendedora.repository;

import com.desarrolloweb.redemprendedora.entity.Evento;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EventoRepository extends JpaRepository<Evento, Integer> {
    List<Evento> findByEstadoIgnoreCase(String estado);

    // Bloquea la feria mientras se controla el cupo, para que dos reservas a la vez no lo superen
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Evento e WHERE e.idEvento = :idEvento")
    Optional<Evento> findByIdParaReservar(@Param("idEvento") Integer idEvento);
}

