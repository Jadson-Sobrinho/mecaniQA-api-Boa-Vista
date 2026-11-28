package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.dto.PecaDTO;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.RecursoNaoEncontradoException;
import br.com.mecaniQA.api.mapper.PecaMapper;
import br.com.mecaniQA.api.model.Peca;
import br.com.mecaniQA.api.repository.PecaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras de negócio de peças. Dependências recebidas por injeção via construtor.
 */
@Service
@Transactional(readOnly = true)
public class PecaService {

    private final PecaRepository repository;
    private final PecaMapper mapper;
    private final Validacao validacao;

    public PecaService(PecaRepository repository, PecaMapper mapper, Validacao validacao) {
        this.repository = repository;
        this.mapper = mapper;
        this.validacao = validacao;
    }

    public List<PecaDTO> listar() {
        return repository.findAllByOrderByCodigoAsc().stream().map(mapper::toDTO).toList();
    }

    public PecaDTO buscar(Long id) {
        return mapper.toDTO(require(id));
    }

    @Transactional
    public PecaDTO criar(PecaDTO dto) {
        validar(dto);
        Peca peca = mapper.toEntity(dto);
        return mapper.toDTO(repository.save(peca));
    }

    @Transactional
    public PecaDTO atualizar(Long id, PecaDTO dto) {
        Peca existente = require(id);
        validar(dto);
        mapper.atualizarEntidade(dto, existente);
        return mapper.toDTO(repository.saveAndFlush(existente));
    }

    @Transactional
    public void excluir(Long id) {
        validacao.id(id);
        if (!repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Registro não encontrado.");
        }
        repository.deleteById(id);
        // Executa o DELETE agora para que violações de FK virem 409 nesta chamada.
        repository.flush();
    }

    private Peca require(Long id) {
        validacao.id(id);
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peca não encontrado(a)."));
    }

    private void validar(PecaDTO dto) {
        validacao.required(dto, "Dados");
        validacao.text(dto.getNome(), "Nome", 150);
        validacao.text(dto.getCodigoBarras(), "Código de barras", 100);
        validacao.text(dto.getFornecedorMarca(), "Fornecedor/marca", 150);
        validacao.required(dto.getCategoria(), "Categoria");
        if (dto.getQuantidadeEstoque() == null || dto.getQuantidadeEstoque() < 0) {
            throw new DadosInvalidosException("Quantidade em estoque deve ser informada e não negativa.");
        }
        validacao.money(dto.getPrecoCusto(), "Preço de custo");
        validacao.money(dto.getPrecoVenda(), "Preço de venda");
        validacao.optional(dto.getTamanho(), "Tamanho", 50);
        validacao.optional(dto.getCor(), "Cor", 50);
    }
}
