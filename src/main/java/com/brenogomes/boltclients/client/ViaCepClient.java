package com.brenogomes.boltclients.client;

import com.brenogomes.boltclients.model.dto.ViaCepResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "viacep", url = "${viacep.api.url}")
public interface ViaCepClient {

    @GetMapping("/ws/{cep}/json")
    ViaCepResponse consultarCep(@PathVariable("cep") String cep);
}
