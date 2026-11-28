package br.com.mecaniQA.api.mapper;

import br.com.mecaniQA.api.dto.ServicoDTO;
import br.com.mecaniQA.api.model.Servico;
import org.springframework.stereotype.Component;

/**
 * Converte {@link Servico} <-> {@link ServicoDTO}. Bean gerenciado pelo Spring.
 */
@Component
public class ServicoMapper {

    public Servico toEntity(ServicoDTO dto) {
        return new Servico(
                dto.getNome(),
                dto.getTempoEstimado(),
                dto.getCustoTabelado()
        );
    }

    /** Copia os dados do DTO para uma entidade já gerenciada (usado no PUT). */
    public void atualizarEntidade(ServicoDTO dto, Servico servico) {
        servico.setNome(dto.getNome());
        servico.setTempoEstimado(dto.getTempoEstimado());
        servico.setCustoTabelado(dto.getCustoTabelado());
    }

    public ServicoDTO toDTO(Servico servico) {
        return new ServicoDTO(
                servico.getCodigo(),
                servico.getNome(),
                servico.getTempoEstimado(),
                servico.getCustoTabelado()
        );
    }
}
