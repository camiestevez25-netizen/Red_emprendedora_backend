package com.desarrolloweb.redemprendedora.repository;

import com.desarrolloweb.redemprendedora.entity.CeldaMapa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CeldaMapaRepository extends JpaRepository<CeldaMapa, Integer> {

    @Query("SELECT c FROM CeldaMapa c WHERE c.evento.idEvento = :idEvento ORDER BY c.fila, c.columna")
    List<CeldaMapa> findByEventoId(@Param("idEvento") Integer idEvento);

    // Borra todas las celdas de una feria (se usa al rediseñar el mapa o al borrar la feria)
    @Modifying
    @Query("DELETE FROM CeldaMapa c WHERE c.evento.idEvento = :idEvento")
    void deleteByEventoId(@Param("idEvento") Integer idEvento);
}