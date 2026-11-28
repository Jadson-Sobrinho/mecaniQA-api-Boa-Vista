package br.com.mecaniQA.api.mapper;

import br.com.mecaniQA.api.dto.OrdemServicoDTO;
import br.com.mecaniQA.api.model.OrdemServico;
import org.springframework.stereotype.Component;

/**
 * Converte {@link OrdemServico} <-> {@link OrdemServicoDTO}. Bean gerenciado pelo Spring.
 */
@Component
public class OrdemServicoMapper {

    public OrdemServico toEntity(OrdemServicoDTO dto) {
        return new OrdemServico.Builder()
                .codigo(dto.getCodigo())
                .descricao(dto.getDescricao())
                .status(dto.getStatus())
                .build();
    }

    public OrdemServicoDTO toDTO(OrdemServico ordemServico) {
        return new OrdemServicoDTO(
                ordemServico.getCodigo(),
                ordemServico.getDescricao(),
                ordemServico.getStatus()
        );
    }
}
