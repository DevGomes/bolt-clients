package com.brenogomes.boltclients.listener;

import com.brenogomes.boltclients.event.UnidadeConsumidoraMGEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UnidadeConsumidoraMGListener {

    @EventListener
    public void onUnidadeConsumidoraMG(UnidadeConsumidoraMGEvent event) {
        var unidade = event.getUnidadeConsumidora();
        log.info("Nova unidade consumidora de MG cadastrada: {} - código: {}",
                unidade.getNomeUnidade(), unidade.getCodigoUnidade());
    }
}
