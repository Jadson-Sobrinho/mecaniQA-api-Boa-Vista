package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.dto.ServicoDTO;
import br.com.mecaniQA.api.exception.ConflitoDadosException;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.RecursoNaoEncontradoException;
import br.com.mecaniQA.api.mapper.ServicoMapper;
import br.com.mecaniQA.api.model.Servico;
import br.com.mecaniQA.api.repository.OrdemServicoRepository;
import br.com.mecaniQA.api.repository.ServicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras de negócio de serviços. Dependências recebidas por injeção via construtor.
 */
@Service
@Transactional(readOnly = true)
public class ServicoService {

    private final ServicoRepository repository;
    private final OrdemServicoRepository ordens;
    private final ServicoMapper mapper;
    private final Validacao validacao;

    public ServicoService(ServicoRepository repository, OrdemServicoRepository ordens,
                          ServicoMapper mapper, Validacao validacao) {
        this.repository = repository;
        this.ordens = ordens;
        this.mapper = mapper;
        this.validacao = validacao;
    }

    public List<ServicoDTO> listar() {
        return repository.findAllByOrderByCodigoAsc().stream().map(mapper::toDTO).toList();
    }

    public ServicoDTO buscar(Long id) {
        return mapper.toDTO(require(id));
    }

    @Transactional
    public ServicoDTO criar(ServicoDTO dto) {
        validar(dto);
        Servico servico = mapper.toEntity(dto);
        return mapper.toDTO(repository.save(servico));
    }

    @Transactional
    public ServicoDTO atualizar(Long id, ServicoDTO dto) {
        Servico existente = require(id);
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
        // Regra de negócio: serviço usado em ordem de serviço não pode ser excluído (409).
        if (ordens.existsByServicos_Codigo(id)) {
            throw new ConflitoDadosException(PecaService.MENSAGEM_VINCULADA);
        }
        repository.deleteById(id);
        // Executa o DELETE agora: a FK do banco continua como proteção final (-> 409).
        repository.flush();
    }

    private Servico require(Long id) {
        validacao.id(id);
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Servico não encontrado(a)."));
    }

    private void validar(ServicoDTO dto) {
        validacao.required(dto, "Dados");
        validacao.text(dto.getNome(), "Nome", 150);
        if (dto.getTempoEstimado() == null || dto.getTempoEstimado() <= 0) {
            throw new DadosInvalidosException("Tempo estimado deve ser informado em minutos e ser maior que zero.");
        }
        validacao.money(dto.getCustoTabelado(), "Custo tabelado");
    }
}
