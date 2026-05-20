package com.brenogomes.boltclients.service;

import com.brenogomes.boltclients.event.UnidadeConsumidoraMGEvent;
import com.brenogomes.boltclients.mapper.ClienteMapper;
import com.brenogomes.boltclients.model.ClientRequest;
import com.brenogomes.boltclients.model.ClientResponse;
import com.brenogomes.boltclients.model.EnderecoRequest;
import com.brenogomes.boltclients.model.UnidadeConsumidoraRequest;
import com.brenogomes.boltclients.model.dto.ViaCepResponse;
import com.brenogomes.boltclients.model.entity.Cliente;
import com.brenogomes.boltclients.model.entity.Endereco;
import com.brenogomes.boltclients.model.entity.UnidadeConsumidora;
import com.brenogomes.boltclients.repository.ClienteRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ViaCepService viaCepService;

    private CollectingApplicationEventPublisher eventPublisher;
    private ClienteService clienteService;

    @BeforeEach
    void setUp() {
        eventPublisher = new CollectingApplicationEventPublisher();
        clienteService = new ClienteService(
                clienteRepository,
                new ClienteMapper(),
                eventPublisher,
                viaCepService);
    }

    @Test
    void findAllDeveRetornarClientesAtivosMapeados() {
        Cliente cliente = cliente(1L, "Maria Silva", "12345678900", true);
        when(clienteRepository.findByAtivoTrue()).thenReturn(List.of(cliente));

        List<ClientResponse> response = clienteService.findAll();

        assertThat(response).hasSize(1);
        assertThat(response.get(0).getId()).isEqualTo(1L);
        assertThat(response.get(0).getNome()).isEqualTo("Maria Silva");
        verify(clienteRepository).findByAtivoTrue();
    }

    @Test
    void findByIdDeveRetornarClienteQuandoAtivo() {
        Cliente cliente = cliente(1L, "Maria Silva", "12345678900", true);
        when(clienteRepository.findByClientIdAndAtivoTrue(1L)).thenReturn(Optional.of(cliente));

        ClientResponse response = clienteService.findById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getDocumento()).isEqualTo("12345678900");
    }

    @Test
    void findByIdDeveLancarErroQuandoClienteNaoExisteOuEstaInativo() {
        when(clienteRepository.findByClientIdAndAtivoTrue(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.findById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Cliente n\u00e3o encontrado com id: 99");
    }

    @Test
    void findLast20DeveRetornarUltimosClientesMapeados() {
        when(clienteRepository.findLast20Clients())
                .thenReturn(List.of(cliente(1L, "Cliente 1", "111", true)));

        List<ClientResponse> response = clienteService.findLast20();

        assertThat(response).hasSize(1);
        assertThat(response.get(0).getNome()).isEqualTo("Cliente 1");
        verify(clienteRepository).findLast20Clients();
    }

    @Test
    void createDeveSalvarClienteValidarCepsCompartilharEnderecoEPublicarEventoParaMg() {
        ClientRequest request = clientRequest("12345678900", "30130-010", "MG", "30130-010");
        request.getEndereco().setUf("MG");
        ViaCepResponse viaCepResponse = new ViaCepResponse();

        when(clienteRepository.findByDocumento("12345678900")).thenReturn(Optional.empty());
        when(viaCepService.consultarCep("30130-010")).thenReturn(viaCepResponse);
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocation -> {
            Cliente cliente = invocation.getArgument(0);
            cliente.setClientId(10L);
            return cliente;
        });

        ClientResponse response = clienteService.create(request);

        ArgumentCaptor<Cliente> clienteCaptor = ArgumentCaptor.forClass(Cliente.class);
        verify(clienteRepository).save(clienteCaptor.capture());
        Cliente clienteSalvo = clienteCaptor.getValue();
        UnidadeConsumidora unidadeSalva = clienteSalvo.getUnidadeConsumidoras().get(0);

        assertThat(response.getId()).isEqualTo(10L);
        assertThat(clienteSalvo.getCreatedAt()).isEqualTo(LocalDate.now());
        assertThat(clienteSalvo.getUpdatedAt()).isEqualTo(LocalDate.now());
        assertThat(unidadeSalva.getCliente()).isSameAs(clienteSalvo);
        assertThat(unidadeSalva.getEndereco()).isSameAs(clienteSalvo.getEndereco());
        verify(viaCepService, times(2)).consultarCep("30130-010");
        assertThat(eventPublisher.events).hasOnlyElementsOfType(UnidadeConsumidoraMGEvent.class);
    }

    @Test
    void createDeveValidarCepDaUnidadeQuandoCepForDiferenteDoCliente() {
        ClientRequest request = clientRequest("12345678900", "88010-400", "MG", "30130-010");

        when(clienteRepository.findByDocumento("12345678900")).thenReturn(Optional.empty());
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        clienteService.create(request);

        verify(viaCepService, times(2)).consultarCep("88010-400");
        verify(viaCepService).consultarCep("30130-010");
        assertThat(eventPublisher.events).hasOnlyElementsOfType(UnidadeConsumidoraMGEvent.class);
    }

    @Test
    void createDeveLancarErroQuandoDocumentoJaExiste() {
        ClientRequest request = clientRequest("12345678900", "88010-400", "SC", "88010-400");
        when(clienteRepository.findByDocumento("12345678900"))
                .thenReturn(Optional.of(cliente(1L, "Maria Silva", "12345678900", true)));

        assertThatThrownBy(() -> clienteService.create(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cliente j\u00e1 cadastrado com o documento: 12345678900");

        verify(clienteRepository, never()).save(any());
        verifyNoInteractions(viaCepService);
        assertThat(eventPublisher.events).isEmpty();
    }

    @Test
    void createDeveLancarErroQuandoUnidadeEstaEmRegiaoNaoAtendida() {
        ClientRequest request = clientRequest("12345678900", "88010-400", "SP", "01001-000");
        when(clienteRepository.findByDocumento("12345678900")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.create(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Desculpe, n\u00e3o atendemos na regi\u00e3o SP");

        verify(clienteRepository, never()).save(any());
        verifyNoInteractions(viaCepService);
        assertThat(eventPublisher.events).isEmpty();
    }

    @Test
    void updateDeveAtualizarClienteESubstituirUnidadesConsumidoras() {
        Cliente clienteExistente = cliente(1L, "Nome Antigo", "111", true);
        clienteExistente.getUnidadeConsumidoras().add(unidade("Antiga", 1L, "88010-400", "SC", clienteExistente));

        ClientRequest request = clientRequest("222", "30130-010", "MG", "30130-011");
        request.setNome("Nome Novo");
        request.setAtivo(false);

        when(clienteRepository.findByClientIdAndAtivoTrue(1L)).thenReturn(Optional.of(clienteExistente));
        when(clienteRepository.save(clienteExistente)).thenReturn(clienteExistente);

        ClientResponse response = clienteService.update(1L, request);

        assertThat(response.getNome()).isEqualTo("Nome Novo");
        assertThat(response.getDocumento()).isEqualTo("222");
        assertThat(response.getAtivo()).isFalse();
        assertThat(clienteExistente.getUnidadeConsumidoras()).hasSize(1);
        assertThat(clienteExistente.getUnidadeConsumidoras().get(0).getNomeUnidade()).isEqualTo("Unidade Centro");
        assertThat(clienteExistente.getUnidadeConsumidoras().get(0).getCliente()).isSameAs(clienteExistente);
        verify(clienteRepository).save(clienteExistente);
    }

    @Test
    void deleteDeveDesativarCliente() {
        Cliente cliente = cliente(1L, "Maria Silva", "12345678900", true);
        when(clienteRepository.findByClientIdAndAtivoTrue(1L)).thenReturn(Optional.of(cliente));

        clienteService.delete(1L);

        assertThat(cliente.getAtivo()).isFalse();
        verify(clienteRepository).save(cliente);
    }

    private static ClientRequest clientRequest(String documento, String cepCliente, String ufUnidade, String cepUnidade) {
        return new ClientRequest()
                .nome("Maria Silva")
                .documento(documento)
                .ativo(true)
                .endereco(enderecoRequest(cepCliente, "SC"))
                .unidadesConsumidoras(List.of(unidadeRequest("Unidade Centro", 1001L, cepUnidade, ufUnidade)));
    }

    private static EnderecoRequest enderecoRequest(String cep, String uf) {
        return new EnderecoRequest()
                .endereco("Rua Principal")
                .numero("100")
                .cep(cep)
                .complemento("Sala 1")
                .cidade("Cidade")
                .uf(uf);
    }

    private static UnidadeConsumidoraRequest unidadeRequest(String nome, Long codigo, String cep, String uf) {
        return new UnidadeConsumidoraRequest()
                .nomeUnidade(nome)
                .codigoUnidade(codigo)
                .endereco(enderecoRequest(cep, uf));
    }

    private static Cliente cliente(Long id, String nome, String documento, Boolean ativo) {
        Cliente cliente = Cliente.builder()
                .clientId(id)
                .nome(nome)
                .documento(documento)
                .ativo(ativo)
                .createdAt(LocalDate.now().minusDays(1))
                .updatedAt(LocalDate.now())
                .endereco(endereco("88010-400", "SC"))
                .build();
        cliente.setUnidadeConsumidoras(new ArrayList<>(List.of(unidade("Unidade Centro", 1001L, "88010-400", "SC", cliente))));
        return cliente;
    }

    private static UnidadeConsumidora unidade(String nome, Long codigo, String cep, String uf, Cliente cliente) {
        return UnidadeConsumidora.builder()
                .unidadeConsumidoraId(1L)
                .nomeUnidade(nome)
                .codigoUnidade(codigo)
                .endereco(endereco(cep, uf))
                .cliente(cliente)
                .build();
    }

    private static Endereco endereco(String cep, String uf) {
        return Endereco.builder()
                .idEndereco(1L)
                .endereco("Rua Principal")
                .numero(100)
                .cep(cep)
                .complemento("Sala 1")
                .cidade("Cidade")
                .uf(uf)
                .build();
    }

    private static class CollectingApplicationEventPublisher implements ApplicationEventPublisher {

        private final List<Object> events = new ArrayList<>();

        @Override
        public void publishEvent(Object event) {
            events.add(event);
        }
    }
}
