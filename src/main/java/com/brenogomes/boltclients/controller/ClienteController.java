package com.brenogomes.boltclients.controller;

import com.brenogomes.boltclients.model.ClientRequest;
import com.brenogomes.boltclients.model.ClientResponse;
import com.brenogomes.boltclients.service.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ClienteController implements ClientApi {

    private final ClienteService clienteService;

    @Override
    public ResponseEntity<List<ClientResponse>> listClients() {
        return ResponseEntity.ok(clienteService.findAll());
    }

    @Override
    public ResponseEntity<ClientResponse> getClientById(Long id) {
        return ResponseEntity.ok(clienteService.findById(id));
    }

    @Override
    public ResponseEntity<List<ClientResponse>> listLast20Clients() {
        return ResponseEntity.ok(clienteService.findLast20());
    }

    @Override
    public ResponseEntity<ClientResponse> createClient(ClientRequest clientRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.create(clientRequest));
    }

    @Override
    public ResponseEntity<ClientResponse> updateClient(Long id, ClientRequest clientRequest) {
        return ResponseEntity.ok(clienteService.update(id, clientRequest));
    }

    @Override
    public ResponseEntity<Void> deleteClient(Long id) {
        clienteService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
