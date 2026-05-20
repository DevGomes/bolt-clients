package com.brenogomes.boltclients.service;

import com.brenogomes.boltclients.client.ViaCepClient;
import com.brenogomes.boltclients.model.dto.ViaCepResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ViaCepService {

    private final ViaCepClient viaCepClient;

    public ViaCepResponse consultarCep(String cep) {
        String cepFormatado = cep.replaceAll("[^0-9]", "");

        log.info("Consultando CEP: {}", cepFormatado);

        ViaCepResponse response = viaCepClient.consultarCep(cepFormatado);

        if (response.isCepInvalido()) {
            throw new EntityNotFoundException("CEP não encontrado: " + cep);
        }

        return response;
    }
}
