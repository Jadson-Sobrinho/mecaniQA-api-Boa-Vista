package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.dto.ItemPedidoPecaDTO;
import br.com.mecaniQA.api.dto.PedidoPecasDTO;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.RecursoNaoEncontradoException;
import br.com.mecaniQA.api.mapper.PedidoPecasMapper;
import br.com.mecaniQA.api.model.ItemPedidoPeca;
import br.com.mecaniQA.api.model.Peca;
import br.com.mecaniQA.api.model.PedidoPecas;
import br.com.mecaniQA.api.model.StatusPedidoPecas;
import br.com.mecaniQA.api.repository.PecaRepository;
import br.com.mecaniQA.api.repository.PedidoPecasRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras de negócio de pedidos de peças. Dependências recebidas por injeção via construtor.
 */
@Service
@Transactional(readOnly = true)
public class PedidoPecasService {

    private final PedidoPecasRepository repository;
    private final PecaRepository pecas;
    private final PedidoPecasMapper mapper;
    private final Validacao validacao;

    public PedidoPecasService(PedidoPecasRepository repository, PecaRepository pecas,
                              PedidoPecasMapper mapper, Validacao validacao) {
        this.repository = repository;
        this.pecas = pecas;
        this.mapper = mapper;
        this.validacao = validacao;
    }

    public List<PedidoPecasDTO> listar() {
        return repository.findAllByOrderByCodigoAsc().stream().map(mapper::toDTO).toList();
    }

    public PedidoPecasDTO buscar(Long id) {
        validacao.id(id);
        return mapper.toDTO(repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado.")));
    }

    /** Todo pedido nasce EM_ORCAMENTO e sem itens; o corpo da requisição só é exigido. */
    @Transactional
    public PedidoPecasDTO criar(PedidoPecasDTO dto) {
        validacao.required(dto, "Dados");
        return mapper.toDTO(repository.save(new PedidoPecas.Builder().build()));
    }

    /**
     * Adiciona um item ao pedido. O pedido é bloqueado (lock pessimista) durante
     * a transação para que uma mudança de status concorrente não seja ignorada.
     */
    @Transactional
    public PedidoPecasDTO adicionarItem(Long id, ItemPedidoPecaDTO dto) {
        validacao.id(id);
        validacao.required(dto, "Item");
        validacao.id(dto.getPecaCodigo());
        if (dto.getQuantidade() == null || dto.getQuantidade() <= 0) {
            throw new DadosInvalidosException("Quantidade deve ser maior que zero.");
        }

        PedidoPecas pedido = repository.findByIdForUpdate(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado."));
        if (pedido.getStatus() != StatusPedidoPecas.EM_ORCAMENTO) {
            throw new DadosInvalidosException("Só é possível adicionar peças a pedidos EM_ORCAMENTO.");
        }
        Peca peca = pecas.findById(dto.getPecaCodigo())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada."));

        pedido.adicionarItem(new ItemPedidoPeca.Builder()
                .peca(peca)
                .quantidade(dto.getQuantidade())
                .build());
        // flush para o banco gerar o código do novo item antes de montar o DTO
        return mapper.toDTO(repository.saveAndFlush(pedido));
    }

    @Transactional
    public PedidoPecasDTO alterarStatus(Long id, PedidoPecasDTO dto) {
        validacao.id(id);
        validacao.required(dto, "Dados");
        validacao.required(dto.getStatus(), "Status");

        PedidoPecas pedido = repository.findByIdForUpdate(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado."));
        pedido.setStatus(dto.getStatus());
        return mapper.toDTO(repository.saveAndFlush(pedido));
    }
}
