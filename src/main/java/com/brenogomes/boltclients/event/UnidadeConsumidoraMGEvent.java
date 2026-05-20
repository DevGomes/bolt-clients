package com.brenogomes.boltclients.event;

import com.brenogomes.boltclients.model.entity.UnidadeConsumidora;
import org.springframework.context.ApplicationEvent;

public class UnidadeConsumidoraMGEvent extends ApplicationEvent {
    private final UnidadeConsumidora unidadeConsumidora;

    public UnidadeConsumidoraMGEvent(Object source, UnidadeConsumidora unidadeConsumidora) {
        super(source);
        this.unidadeConsumidora = unidadeConsumidora;
    }

    public UnidadeConsumidora getUnidadeConsumidora() {
        return unidadeConsumidora;
    }
}
