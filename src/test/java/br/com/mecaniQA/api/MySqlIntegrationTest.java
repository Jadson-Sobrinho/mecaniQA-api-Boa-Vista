package br.com.mecaniQA.api;

import br.com.mecaniQA.api.dto.ItemPedidoPecaDTO;
import br.com.mecaniQA.api.dto.OrdemServicoDTO;
import br.com.mecaniQA.api.dto.PecaDTO;
import br.com.mecaniQA.api.dto.PedidoPecasDTO;
import br.com.mecaniQA.api.dto.ServicoDTO;
import br.com.mecaniQA.api.exception.ConflitoDadosException;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.RecursoNaoEncontradoException;
import br.com.mecaniQA.api.model.CategoriaPeca;
import br.com.mecaniQA.api.model.OrdemServico;
import br.com.mecaniQA.api.model.Peca;
import br.com.mecaniQA.api.model.PedidoPecas;
import br.com.mecaniQA.api.model.Servico;
import br.com.mecaniQA.api.model.StatusOrdemServico;
import br.com.mecaniQA.api.model.StatusPedidoPecas;
import br.com.mecaniQA.api.repository.OrdemServicoRepository;
import br.com.mecaniQA.api.repository.PecaRepository;
import br.com.mecaniQA.api.repository.PedidoPecasRepository;
import br.com.mecaniQA.api.repository.ServicoRepository;
import br.com.mecaniQA.api.service.OrdemServicoService;
import br.com.mecaniQA.api.service.PecaService;
import br.com.mecaniQA.api.service.PedidoPecasService;
import br.com.mecaniQA.api.service.ServicoService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de integração com um MySQL real usando Spring Data JPA.
 *
 * Rodam apenas quando TEST_DB_URL aponta para um banco chamado mecaniqa_test
 * (o Gradle repassa TEST_DB_* como DB_* para a JVM de teste). Exemplo:
 *   TEST_DB_URL=jdbc:mysql://localhost:3306/mecaniqa_test TEST_DB_USER=mecaniqa \
 *   TEST_DB_PASSWORD=... ./gradlew test
 *
 * O schema oficial (database/schema.sql) é aplicado antes e o Hibernate apenas
 * valida que as entidades batem com ele (ddl-auto=validate).
 */
@SpringBootTest(properties = {
        "spring.sql.init.mode=always",
        "spring.sql.init.schema-locations=file:database/schema.sql",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.jpa.show-sql=false"
})
@EnabledIfEnvironmentVariable(named = "TEST_DB_URL", matches = ".+")
class MySqlIntegrationTest {

    @Autowired PecaRepository pecas;
    @Autowired ServicoRepository servicos;
    @Autowired PedidoPecasRepository pedidos;
    @Autowired OrdemServicoRepository ordens;
    @Autowired PecaService pecaService;
    @Autowired ServicoService servicoService;
    @Autowired PedidoPecasService pedidoService;
    @Autowired OrdemServicoService ordemService;
    @Autowired TransactionTemplate transactionTemplate;

    @BeforeAll
    static void somenteBancoDeTeste() {
        String url = System.getenv("TEST_DB_URL");
        if (!url.matches("jdbc:mysql://[^/]+/mecaniqa_test(\\?.*)?")) {
            throw new IllegalArgumentException("Use exclusivamente o banco mecaniqa_test.");
        }
    }

    @BeforeEach
    void limparBanco() {
        pedidos.deleteAll();
        ordens.deleteAll();
        pecas.deleteAll();
        servicos.deleteAll();
    }

    private PecaDTO pecaDTO(String nome) {
        return new PecaDTO(null, nome, "789", "Bosch", 5, new BigDecimal("10.10"),
                new BigDecimal("20.20"), CategoriaPeca.MOTOR, null, "Preto");
    }

    @Test
    void crudDePecaPreservaDataDeCadastro() {
        PecaDTO criada = pecaService.criar(pecaDTO("Filtro"));
        assertNotNull(criada.getCodigo());
        Peca salva = pecas.findById(criada.getCodigo()).orElseThrow();
        LocalDateTime cadastro = salva.getDataCadastro();
        assertNotNull(cadastro);

        PecaDTO alteracao = pecaDTO("Filtro novo");
        PecaDTO atualizada = pecaService.atualizar(criada.getCodigo(), alteracao);
        assertEquals("Filtro novo", atualizada.getNome());
        assertEquals(new BigDecimal("20.20"), atualizada.getPrecoVenda());

        Peca recarregada = pecas.findById(criada.getCodigo()).orElseThrow();
        assertEquals(cadastro, recarregada.getDataCadastro());
        assertFalse(recarregada.getDataUltimaAtualizacao().isBefore(cadastro));

        assertEquals(1, pecaService.listar().size());
        pecaService.excluir(criada.getCodigo());
        assertThrows(RecursoNaoEncontradoException.class, () -> pecaService.buscar(criada.getCodigo()));
    }

    @Test
    void crudDeServico() {
        ServicoDTO criado = servicoService.criar(new ServicoDTO(null, "Troca de óleo", 60, new BigDecimal("100.00")));
        assertEquals(60, servicoService.buscar(criado.getCodigo()).getTempoEstimado());
        ServicoDTO atualizado = servicoService.atualizar(criado.getCodigo(),
                new ServicoDTO(null, "Troca de óleo sintético", 90, new BigDecimal("150.00")));
        assertEquals(90, atualizado.getTempoEstimado());
        assertEquals("Troca de óleo sintético", atualizado.getNome());
        assertEquals(1, servicoService.listar().size());
        servicoService.excluir(criado.getCodigo());
        assertTrue(servicos.findById(criado.getCodigo()).isEmpty());
    }

    @Test
    void ordemPreservaVinculosNoUpdateEProtegeReferencias() {
        Peca peca = pecas.save(new Peca("Pastilha", "1", "Cobreq", 3, BigDecimal.ONE, BigDecimal.TEN, CategoriaPeca.FREIOS));
        Servico servico = servicos.save(new Servico("Troca de pastilha", 45, BigDecimal.TEN));
        OrdemServico ordem = ordens.save(new OrdemServico.Builder()
                .descricao("Revisão").pecas(List.of(peca)).servicos(List.of(servico)).build());

        ordemService.atualizar(ordem.getCodigo(), new OrdemServicoDTO(null, "Revisão anual", StatusOrdemServico.PAGO));

        transactionTemplate.executeWithoutResult(status -> {
            OrdemServico recarregada = ordens.findById(ordem.getCodigo()).orElseThrow();
            assertEquals("Revisão anual", recarregada.getDescricao());
            assertEquals(StatusOrdemServico.PAGO, recarregada.getStatus());
            assertEquals(1, recarregada.getPecas().size());
            assertEquals(1, recarregada.getServicos().size());
        });

        // serviço/peça vinculados a uma ordem não podem ser excluídos (409)
        assertThrows(ConflitoDadosException.class, () -> servicoService.excluir(servico.getCodigo()));
        assertThrows(ConflitoDadosException.class, () -> pecaService.excluir(peca.getCodigo()));
        assertTrue(ordens.existsByPecas_Codigo(peca.getCodigo()));
        assertTrue(ordens.existsByServicos_Codigo(servico.getCodigo()));

        ordemService.excluir(ordem.getCodigo());
        servicoService.excluir(servico.getCodigo());
        pecaService.excluir(peca.getCodigo());
        assertEquals(0, ordens.count());
    }

    @Test
    void itensEStatusDoPedidoPersistemEProtegemPecas() {
        Long pecaId = pecaService.criar(pecaDTO("Vela")).getCodigo();
        Long pedidoId = pedidoService.criar(new PedidoPecasDTO()).getCodigo();
        assertEquals(StatusPedidoPecas.EM_ORCAMENTO, pedidoService.buscar(pedidoId).getStatus());

        PedidoPecasDTO comItem = pedidoService.adicionarItem(pedidoId, new ItemPedidoPecaDTO(null, pecaId, 2));
        assertEquals(1, comItem.getItens().size());
        assertNotNull(comItem.getItens().get(0).getCodigo());
        assertEquals(pecaId, comItem.getItens().get(0).getPecaCodigo());

        // peça usada em pedido não pode ser excluída (409)
        assertTrue(pedidos.existsByItens_Peca_Codigo(pecaId));
        assertThrows(ConflitoDadosException.class, () -> pecaService.excluir(pecaId));

        PedidoPecasDTO status = new PedidoPecasDTO();
        status.setStatus(StatusPedidoPecas.PAGO);
        assertEquals(StatusPedidoPecas.PAGO, pedidoService.alterarStatus(pedidoId, status).getStatus());
        assertThrows(DadosInvalidosException.class,
                () -> pedidoService.adicionarItem(pedidoId, new ItemPedidoPecaDTO(null, pecaId, 1)));

        assertEquals(1, pedidoService.listar().size());
        pedidos.deleteById(pedidoId); // cascade remove os itens
        pecaService.excluir(pecaId);
    }

    @Test
    void orphanRemovalApagaItemRemovidoDoPedido() {
        Long pecaId = pecaService.criar(pecaDTO("Correia")).getCodigo();
        Long pedidoId = pedidoService.criar(new PedidoPecasDTO()).getCodigo();
        pedidoService.adicionarItem(pedidoId, new ItemPedidoPecaDTO(null, pecaId, 1));

        transactionTemplate.executeWithoutResult(s -> {
            PedidoPecas pedido = pedidos.findById(pedidoId).orElseThrow();
            pedido.removerItem(pedido.getItens().get(0));
        });

        assertTrue(pedidoService.buscar(pedidoId).getItens().isEmpty());
        assertFalse(pedidos.existsByItens_Peca_Codigo(pecaId));
        pecaService.excluir(pecaId); // sem itens, a peça pode ser excluída
    }

    @Test
    void registrosInexistentesRetornamNaoEncontrado() {
        assertThrows(RecursoNaoEncontradoException.class, () -> pecaService.buscar(Long.MAX_VALUE));
        assertThrows(RecursoNaoEncontradoException.class, () -> pecaService.excluir(Long.MAX_VALUE));
        assertThrows(RecursoNaoEncontradoException.class, () -> pecaService.atualizar(Long.MAX_VALUE, pecaDTO("X")));
        assertThrows(RecursoNaoEncontradoException.class, () -> pedidoService.buscar(Long.MAX_VALUE));
        assertThrows(RecursoNaoEncontradoException.class, () -> ordemService.excluir(Long.MAX_VALUE));
    }

    /**
     * O lock pessimista (@Lock PESSIMISTIC_WRITE) faz a inclusão de item esperar a
     * transação que muda o status e, depois, rejeitar o pedido já PAGO.
     */
    @Test
    void inclusaoConcorrenteEsperaMudancaDeStatusERejeitaPedidoPago() throws Exception {
        Long pecaId = pecaService.criar(pecaDTO("Bateria")).getCodigo();
        Long pedidoId = pedidoService.criar(new PedidoPecasDTO()).getCodigo();

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch lockAdquirido = new CountDownLatch(1);
        CountDownLatch liberarLock = new CountDownLatch(1);
        try {
            Future<?> mudancaStatus = pool.submit(() -> transactionTemplate.executeWithoutResult(s -> {
                PedidoPecas pedido = pedidos.findByIdForUpdate(pedidoId).orElseThrow();
                lockAdquirido.countDown();
                try {
                    assertTrue(liberarLock.await(10, TimeUnit.SECONDS));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                pedido.setStatus(StatusPedidoPecas.PAGO);
            }));
            assertTrue(lockAdquirido.await(10, TimeUnit.SECONDS));

            Future<PedidoPecasDTO> inclusao = pool.submit(
                    () -> pedidoService.adicionarItem(pedidoId, new ItemPedidoPecaDTO(null, pecaId, 1)));
            assertThrows(TimeoutException.class, () -> inclusao.get(300, TimeUnit.MILLISECONDS));

            liberarLock.countDown();
            mudancaStatus.get(10, TimeUnit.SECONDS);

            ExecutionException erro = assertThrows(ExecutionException.class, () -> inclusao.get(10, TimeUnit.SECONDS));
            assertInstanceOf(DadosInvalidosException.class, erro.getCause());
            assertTrue(pedidoService.buscar(pedidoId).getItens().isEmpty());
        } finally {
            pool.shutdownNow();
        }
    }
}
