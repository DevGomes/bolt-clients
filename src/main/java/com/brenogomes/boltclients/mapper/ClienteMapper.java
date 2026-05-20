package com.brenogomes.boltclients.mapper;

import com.brenogomes.boltclients.model.*;
import com.brenogomes.boltclients.model.entity.Cliente;
import com.brenogomes.boltclients.model.entity.Endereco;
import com.brenogomes.boltclients.model.entity.UnidadeConsumidora;
import org.springframework.stereotype.Component;

import java.time.ZoneOffset;
import java.util.List;

@Component
public class ClienteMapper {

    public ClientResponse toResponse(Cliente cliente) {
        ClientResponse response = new ClientResponse();

        response.setId(cliente.getClientId());
        response.setNome(cliente.getNome());
        response.setDocumento(cliente.getDocumento());
        response.setAtivo(cliente.getAtivo());
        response.setCreatedAt(cliente.getCreatedAt().atStartOfDay().atOffset(ZoneOffset.UTC));
        response.setUpdatedAt(cliente.getUpdatedAt().atStartOfDay().atOffset(ZoneOffset.UTC));
        response.setEndereco(toEnderecoResponse(cliente.getEndereco()));
        response.setUnidadesConsumidoras(toUnidadeConsumidoraResponseList(cliente.getUnidadeConsumidoras()));

        return response;
    }

    public List<ClientResponse> toResponseList(List<Cliente> clientes) {
        return clientes.stream()
                .map(this::toResponse)
                .toList();
    }

    public Cliente toEntity(ClientRequest request) {
        Cliente cliente = Cliente.builder()
                .nome(request.getNome())
                .documento(request.getDocumento())
                .ativo(request.getAtivo())
                .endereco(toEnderecoEntity(request.getEndereco()))
                .build();

        List<UnidadeConsumidora> unidades = toUnidadeConsumidoraEntityList(
                request.getUnidadesConsumidoras(), cliente);
        cliente.setUnidadeConsumidoras(unidades);

        return cliente;
    }

    public Endereco toEnderecoEntity(EnderecoRequest request) {
        return Endereco.builder()
                .endereco(request.getEndereco())
                .numero(Integer.valueOf(request.getNumero()))
                .cep(request.getCep())
                .complemento(request.getComplemento())
                .cidade(request.getCidade())
                .uf(request.getUf())
                .build();
    }

    public List<UnidadeConsumidora> toUnidadeConsumidoraEntityList(
            List<UnidadeConsumidoraRequest> requests, Cliente cliente) {
        if (requests == null) return List.of();
        return requests.stream()
                .map(req -> toUnidadeConsumidoraEntity(req, cliente))
                .toList();
    }

    private UnidadeConsumidora toUnidadeConsumidoraEntity(
            UnidadeConsumidoraRequest request, Cliente cliente) {
        return UnidadeConsumidora.builder()
                .nomeUnidade(request.getNomeUnidade())
                .codigoUnidade(Long.valueOf(request.getCodigoUnidade()))
                .endereco(toEnderecoEntity(request.getEndereco()))
                .cliente(cliente)
                .build();
    }

    private EnderecoResponse toEnderecoResponse(Endereco endereco) {
        if (endereco == null) return null;
        EnderecoResponse response = new EnderecoResponse();
        response.setId(endereco.getIdEndereco());
        response.setEndereco(endereco.getEndereco());
        response.setNumero(String.valueOf(endereco.getNumero()));
        response.setCep(endereco.getCep());
        response.setComplemento(endereco.getComplemento());
        response.setCidade(endereco.getCidade());
        response.setUf(endereco.getUf());
        return response;
    }

    private UnidadeConsumidoraResponse toUnidadeConsumidoraResponse(UnidadeConsumidora unidade) {
        UnidadeConsumidoraResponse response = new UnidadeConsumidoraResponse();
        response.setId(unidade.getUnidadeConsumidoraId());
        response.setNomeUnidade(unidade.getNomeUnidade());
        response.setCodigoUnidade(String.valueOf(unidade.getCodigoUnidade()));
        response.setEndereco(toEnderecoResponse(unidade.getEndereco()));
        return response;
    }

    private List<UnidadeConsumidoraResponse> toUnidadeConsumidoraResponseList(
            List<UnidadeConsumidora> unidades) {
        if (unidades == null) return List.of();
        return unidades.stream()
                .map(this::toUnidadeConsumidoraResponse)
                .toList();
    }
}
