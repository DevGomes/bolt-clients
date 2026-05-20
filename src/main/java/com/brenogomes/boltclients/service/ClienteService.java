package com.brenogomes.boltclients.service;

import com.brenogomes.boltclients.event.UnidadeConsumidoraMGEvent;
import com.brenogomes.boltclients.mapper.ClienteMapper;
import com.brenogomes.boltclients.model.ClientRequest;
import com.brenogomes.boltclients.model.ClientResponse;
import com.brenogomes.boltclients.model.UnidadeConsumidoraRequest;
import com.brenogomes.boltclients.model.dto.ViaCepResponse;
import com.brenogomes.boltclients.model.entity.Cliente;
import com.brenogomes.boltclients.model.entity.UnidadeConsumidora;
import com.brenogomes.boltclients.repository.ClienteRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final ViaCepService viaCepService;

    @Transactional(readOnly = true)
    public List<ClientResponse> findAll() {
        return clienteMapper.toResponseList(clienteRepository.findByAtivoTrue());
    }

    @Transactional(readOnly = true)
    public ClientResponse findById(Long id) {
        Cliente cliente = findClienteById(id);
        return clienteMapper.toResponse(cliente);
    }

    @Transactional(readOnly = true)
    public List<ClientResponse> findLast20() {
        return clienteMapper.toResponseList(clienteRepository.findLast20Clients());
    }

    @Transactional
    public ClientResponse create(ClientRequest clientRequest) {
        validarDocumentoCliente(clientRequest);
        validarRegiaoUnidadeConsumidora(clientRequest);

        Cliente cliente = clienteMapper.toEntity(clientRequest);
        cliente.setCreatedAt(LocalDate.now());
        cliente.setUpdatedAt(LocalDate.now());

        ViaCepResponse result = viaCepService.consultarCep(clientRequest.getEndereco().getCep());

        String cepCliente = clientRequest.getEndereco().getCep();

        vincularUnidadeConsumidoraCliente(clientRequest, cliente, cepCliente);

        validarEnderecoViaCep(cliente, clientRequest);

        Cliente clienteSaved = clienteRepository.save(cliente);

        mgEventHandler(clienteSaved);

        return clienteMapper.toResponse(clienteSaved);
    }

    @Transactional
    public ClientResponse update(Long id, ClientRequest clientRequest) {
        Cliente clienteFound = findClienteById(id);

        updateObjectCliente(clientRequest, clienteFound);

        subsituirListaUnidadeConsumidora(clientRequest, clienteFound);

        return clienteMapper.toResponse(clienteRepository.save(clienteFound));
    }

    @Transactional
    public void delete(Long id) {
        Cliente cliente = findClienteById(id);
        cliente.setAtivo(false);
        clienteRepository.save(cliente);
    }

    private void subsituirListaUnidadeConsumidora(ClientRequest clientRequest, Cliente existing) {
        existing.getUnidadeConsumidoras().clear();
        List<UnidadeConsumidora> novasUnidades =
                clienteMapper.toUnidadeConsumidoraEntityList(clientRequest.getUnidadesConsumidoras(), existing);
        existing.getUnidadeConsumidoras().addAll(novasUnidades);
    }

    private void updateObjectCliente(ClientRequest clientRequest, Cliente existing) {
        existing.setNome(clientRequest.getNome());
        existing.setDocumento(clientRequest.getDocumento());
        existing.setAtivo(clientRequest.getAtivo());
        existing.setUpdatedAt(LocalDate.now());
        existing.setEndereco(clienteMapper.toEnderecoEntity(clientRequest.getEndereco()));
    }

    private void vincularUnidadeConsumidoraCliente(ClientRequest clientRequest, Cliente cliente, String cepCliente) {
        if (cliente.getUnidadeConsumidoras() != null) {
            cliente.getUnidadeConsumidoras().forEach(unidade -> {
                unidade.setCliente(cliente);
                compartilharEnderecoSeNecessario(unidade, cliente, cepCliente, clientRequest);
            });
        }
    }

    private static void validarRegiaoUnidadeConsumidora(ClientRequest clientRequest) {
        clientRequest.getUnidadesConsumidoras().stream()
                .filter(unidade ->
                        unidade.getEndereco().getUf().equalsIgnoreCase("SP") ||
                                unidade.getEndereco().getUf().equalsIgnoreCase("RS") ||
                                unidade.getEndereco().getUf().equalsIgnoreCase("PR"))
                .findAny().ifPresent(unidade -> {
                    throw new IllegalArgumentException("Desculpe, não atendemos na região " + unidade.getEndereco().getUf());
                });
    }

    private void validarDocumentoCliente(ClientRequest clientRequest) {
        clienteRepository.findByDocumento(clientRequest.getDocumento()).ifPresent(cliente -> {
            throw new IllegalArgumentException("Cliente já cadastrado com o documento: " + clientRequest.getDocumento());
        });
    }

    private Cliente findClienteById(Long id) {
        return clienteRepository.findByClientIdAndAtivoTrue(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado com id: " + id));
    }

    private void compartilharEnderecoSeNecessario(UnidadeConsumidora unidade, Cliente cliente,
                                                  String cepCliente, ClientRequest clientRequest) {
        UnidadeConsumidoraRequest unidadeRequest = clientRequest.getUnidadesConsumidoras().stream()
                .filter(req -> req.getNomeUnidade().equals(unidade.getNomeUnidade()))
                .findFirst()
                .orElse(null);

        if (unidadeRequest != null) {
            String cepUnidade = unidadeRequest.getEndereco().getCep();
            if (cepCliente.equals(cepUnidade)) {
                // CEPs iguais: unidade referencia o mesmo endereço do cliente
                unidade.setEndereco(cliente.getEndereco());
            }
        }
    }

    private void validarEnderecoViaCep(Cliente cliente, ClientRequest clientRequest) {
        viaCepService.consultarCep(clientRequest.getEndereco().getCep());
        log.info("CEP do cliente validado: {}", clientRequest.getEndereco().getCep());

        clientRequest.getUnidadesConsumidoras().forEach(unidadeRequest -> {
            String cepUnidade = unidadeRequest.getEndereco().getCep();
            if (!cepUnidade.equals(clientRequest.getEndereco().getCep())) {
                viaCepService.consultarCep(cepUnidade);
                log.info("CEP da unidade {} validado: {}", unidadeRequest.getNomeUnidade(), cepUnidade);
            }
        });
    }


    private void mgEventHandler(Cliente clienteSaved) {
        clienteSaved.getUnidadeConsumidoras().stream()
                .filter(unidade -> "MG".equalsIgnoreCase(unidade.getEndereco().getUf()))
                .forEach(unidade ->
                        eventPublisher.publishEvent(
                                new UnidadeConsumidoraMGEvent(this, unidade)));
    }
}
