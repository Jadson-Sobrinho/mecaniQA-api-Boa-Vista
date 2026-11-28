package br.com.mecaniQA.api;

import br.com.mecaniQA.api.dto.ItemPedidoPecaDTO;
import br.com.mecaniQA.api.dto.PecaDTO;
import br.com.mecaniQA.api.dto.ServicoDTO;
import br.com.mecaniQA.api.exception.ConflitoDadosException;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.RecursoNaoEncontradoException;
import br.com.mecaniQA.api.mapper.PecaMapper;
import br.com.mecaniQA.api.mapper.PedidoPecasMapper;
import br.com.mecaniQA.api.mapper.ServicoMapper;
import br.com.mecaniQA.api.model.CategoriaPeca;
import br.com.mecaniQA.api.model.Peca;
import br.com.mecaniQA.api.model.Servico;
import br.com.mecaniQA.api.repository.OrdemServicoRepository;
import br.com.mecaniQA.api.repository.PecaRepository;
import br.com.mecaniQA.api.repository.PedidoPecasRepository;
import br.com.mecaniQA.api.repository.ServicoRepository;
import br.com.mecaniQA.api.service.PecaService;
import br.com.mecaniQA.api.service.PedidoPecasService;
import br.com.mecaniQA.api.service.ServicoService;
import br.com.mecaniQA.api.service.Validacao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Testes unitários das regras de validação dos Services.
 * As dependências são passadas pelo construtor (mesma injeção feita pelo Spring),
 * com os repositórios substituídos por mocks do Mockito.
 */
class ServiceValidationTest {

    private PecaRepository pecaRepository;
    private PedidoPecasRepository pedidoRepository;
    private OrdemServicoRepository ordemRepository;
    private ServicoRepository servicoRepository;
    private PecaService pecaService;
    private ServicoService servicoService;
    private PedidoPecasService pedidoService;

    @BeforeEach
    void setUp() {
        Validacao validacao = new Validacao();
        pecaRepository = mock(PecaRepository.class);
        pedidoRepository = mock(PedidoPecasRepository.class);
        ordemRepository = mock(OrdemServicoRepository.class);
        servicoRepository = mock(ServicoRepository.class);
        pecaService = new PecaService(pecaRepository, pedidoRepository, ordemRepository, new PecaMapper(), validacao);
        servicoService = new ServicoService(servicoRepository, ordemRepository, new ServicoMapper(), validacao);
        pedidoService = new PedidoPecasService(pedidoRepository, pecaRepository, new PedidoPecasMapper(), validacao);
    }

    private PecaDTO peca() {
        return new PecaDTO(null, "Filtro", "123", "Marca", 1, new BigDecimal("10.10"),
                new BigDecimal("20.20"), CategoriaPeca.MOTOR, null, null);
    }

    @Test
    void rejectsMissingStock() {
        PecaDTO dto = peca();
        dto.setQuantidadeEstoque(null);
        assertThrows(DadosInvalidosException.class, () -> pecaService.criar(dto));
        verify(pecaRepository, never()).save(any());
    }

    @Test
    void rejectsNegativePrice() {
        PecaDTO dto = peca();
        dto.setPrecoCusto(new BigDecimal("-0.01"));
        assertThrows(DadosInvalidosException.class, () -> pecaService.criar(dto));
    }

    @Test
    void rejectsMissingBarcode() {
        PecaDTO dto = peca();
        dto.setCodigoBarras(" ");
        assertThrows(DadosInvalidosException.class, () -> pecaService.criar(dto));
    }

    @Test
    void rejectsFractionBeyondCents() {
        PecaDTO dto = peca();
        dto.setPrecoVenda(new BigDecimal("1.001"));
        assertThrows(DadosInvalidosException.class, () -> pecaService.criar(dto));
    }

    @Test
    void rejectsMissingServiceCost() {
        ServicoDTO dto = new ServicoDTO(null, "Troca", 60, null);
        assertThrows(DadosInvalidosException.class, () -> servicoService.criar(dto));
    }

    @Test
    void rejectsMissingOrNonPositiveServiceDuration() {
        assertThrows(DadosInvalidosException.class,
                () -> servicoService.criar(new ServicoDTO(null, "Troca", null, BigDecimal.TEN)));
        assertThrows(DadosInvalidosException.class,
                () -> servicoService.criar(new ServicoDTO(null, "Troca", 0, BigDecimal.TEN)));
        assertThrows(DadosInvalidosException.class,
                () -> servicoService.criar(new ServicoDTO(null, "Troca", -15, BigDecimal.TEN)));
    }

    @Test
    void rejectsInvalidIdsAndItemQuantity() {
        ItemPedidoPecaDTO item = new ItemPedidoPecaDTO(null, 1L, 0);
        assertThrows(DadosInvalidosException.class, () -> pedidoService.adicionarItem(1L, item));
        assertThrows(DadosInvalidosException.class, () -> pecaService.buscar(0L));
    }

    @Test
    void validPecaIsSavedThroughRepository() {
        when(pecaRepository.save(any(Peca.class))).thenAnswer(inv -> {
            Peca salva = inv.getArgument(0);
            salva.setCodigo(7L);
            return salva;
        });
        PecaDTO criada = pecaService.criar(peca());
        assertEquals(7L, criada.getCodigo());
        assertEquals("Filtro", criada.getNome());
    }

    @Test
    void deletingMissingPecaIsNotFound() {
        when(pecaRepository.existsById(99L)).thenReturn(false);
        assertThrows(RecursoNaoEncontradoException.class, () -> pecaService.excluir(99L));
        verify(pecaRepository, never()).deleteById(any());
    }

    @Test
    void deletingPecaUsedInPedidoOrOrdemIsConflict() {
        when(pecaRepository.existsById(1L)).thenReturn(true);
        when(pedidoRepository.existsByItens_Peca_Codigo(1L)).thenReturn(true);
        assertThrows(ConflitoDadosException.class, () -> pecaService.excluir(1L));

        when(pecaRepository.existsById(2L)).thenReturn(true);
        when(ordemRepository.existsByPecas_Codigo(2L)).thenReturn(true);
        assertThrows(ConflitoDadosException.class, () -> pecaService.excluir(2L));

        verify(pecaRepository, never()).deleteById(any());
    }

    @Test
    void deletingServicoUsedInOrdemIsConflict() {
        when(servicoRepository.existsById(1L)).thenReturn(true);
        when(ordemRepository.existsByServicos_Codigo(1L)).thenReturn(true);
        assertThrows(ConflitoDadosException.class, () -> servicoService.excluir(1L));
        verify(servicoRepository, never()).deleteById(any());
    }

    @Test
    void deletingUnlinkedPecaCallsRepository() {
        when(pecaRepository.existsById(3L)).thenReturn(true);
        pecaService.excluir(3L);
        verify(pecaRepository).deleteById(3L);
    }

    @Test
    void updatingMissingPecaIsNotFound() {
        when(pecaRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class, () -> pecaService.atualizar(99L, peca()));
    }

    @Test
    void newModelsHaveNoMemoryGeneratedIds() {
        Peca p = new Peca("Filtro", "123", "Marca", 1, BigDecimal.ONE, BigDecimal.TEN, CategoriaPeca.MOTOR);
        Servico s = new Servico("Troca", 60, BigDecimal.TEN);
        assertNull(p.getCodigo());
        assertNull(s.getCodigo());
    }
}
