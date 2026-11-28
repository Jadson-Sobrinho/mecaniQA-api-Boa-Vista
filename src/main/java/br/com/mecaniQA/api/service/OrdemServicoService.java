package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.dto.OrdemServicoDTO;
import br.com.mecaniQA.api.exception.RecursoNaoEncontradoException;
import br.com.mecaniQA.api.mapper.OrdemServicoMapper;
import br.com.mecaniQA.api.model.OrdemServico;
import br.com.mecaniQA.api.repository.OrdemServicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras de negócio de ordens de serviço. Dependências recebidas por injeção via construtor.
 */
@Service
@Transactional(readOnly = true)
public class OrdemServicoService {

    private final OrdemServicoRepository repository;
    private final OrdemServicoMapper mapper;
    private final Validacao validacao;

    public OrdemServicoService(OrdemServicoRepository repository, OrdemServicoMapper mapper,
                               Validacao validacao) {
        this.repository = repository;
        this.mapper = mapper;
        this.validacao = validacao;
    }

    public List<OrdemServicoDTO> listar() {
        return repository.findAllByOrderByCodigoAsc().stream().map(mapper::toDTO).toList();
    }

    public OrdemServicoDTO buscar(Long id) {
        validacao.id(id);
        return mapper.toDTO(repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ordem não encontrada.")));
    }

    @Transactional
    public OrdemServicoDTO criar(OrdemServicoDTO dto) {
        validar(dto);
        OrdemServico ordem = mapper.toEntity(dto);
        ordem.setCodigo(null);
        return mapper.toDTO(repository.save(ordem));
    }

    /**
     * Atualiza descrição e status com lock pessimista. Os vínculos com peças e
     * serviços são preservados, pois a entidade gerenciada mantém as coleções.
     */
    @Transactional
    public OrdemServicoDTO atualizar(Long id, OrdemServicoDTO dto) {
        validacao.id(id);
        validar(dto);
        OrdemServico existente = repository.findByIdForUpdate(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ordem não encontrada."));
        existente.setDescricao(dto.getDescricao());
        existente.setStatus(dto.getStatus());
        return mapper.toDTO(repository.saveAndFlush(existente));
    }

    @Transactional
    public void excluir(Long id) {
        validacao.id(id);
        if (!repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Registro não encontrado.");
        }
        repository.deleteById(id);
        repository.flush();
    }

    private void validar(OrdemServicoDTO dto) {
        validacao.required(dto, "Dados");
        validacao.text(dto.getDescricao(), "Descrição", 2000);
        validacao.required(dto.getStatus(), "Status");
    }
}
