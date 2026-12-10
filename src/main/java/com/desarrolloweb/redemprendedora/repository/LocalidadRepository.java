package com.desarrolloweb.redemprendedora.repository;

import com.desarrolloweb.redemprendedora.entity.Localidad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LocalidadRepository extends JpaRepository<Localidad, Long> {

    // Todas, ordenadas por nombre (son más de 850)
    List<Localidad> findAllByOrderByNombreLocalidadAsc();

    // Las del mismo partido: se usan para controlar que no se repita el nombre
    List<Localidad> findByPartidoIgnoreCase(String partido);
}