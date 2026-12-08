package com.desarrolloweb.redemprendedora.repository;

import com.desarrolloweb.redemprendedora.entity.TokenRecuperacion;
import com.desarrolloweb.redemprendedora.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TokenRecuperacionRepository extends JpaRepository<TokenRecuperacion, Long> {

    Optional<TokenRecuperacion> findByTokenHash(String tokenHash);

    // Al pedir un link nuevo, los anteriores de esa usuaria dejen de servir
    @Modifying
    @Query("UPDATE TokenRecuperacion t SET t.usado = true WHERE t.usuario = :usuario AND t.usado = false")
    int invalidarTokensDe(@Param("usuario") Usuario usuario);
}
