package com.desarrolloweb.redemprendedora.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// Cada minuto libera los stands reservados cuyo plazo de pago ya venció
@Component
@RequiredArgsConstructor
public class ReservasVencidasTask {

    private static final Logger log = LoggerFactory.getLogger(ReservasVencidasTask.class);

    private final StandService standService;

    @Scheduled(fixedDelayString = "${pago.revision-ms:60000}")
    public void liberarVencidas() {
        int liberados = standService.liberarReservasVencidas();
        if (liberados > 0) {
            log.info("Se liberaron {} stands cuyo plazo de pago venció", liberados);
        }
    }
}
