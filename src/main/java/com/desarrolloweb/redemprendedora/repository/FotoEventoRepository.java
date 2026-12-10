package com.desarrolloweb.redemprendedora.repository;

import com.desarrolloweb.redemprendedora.entity.FotoEvento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FotoEventoRepository extends JpaRepository<FotoEvento, Integer> {

    // Las fotos de una feria, de la más vieja a la más nueva
    List<FotoEvento> findByEventoIdEventoOrderByFechaSubidaAsc(Integer idEvento);

    // Cuántas fotos tiene una feria (máximo 10)
    long countByEventoIdEvento(Integer idEvento);
}
