package br.com.mecaniQA.api.mapper;

import br.com.mecaniQA.api.dto.PecaDTO;
import br.com.mecaniQA.api.model.Peca;
import org.springframework.stereotype.Component;

/**
 * Converte {@link Peca} <-> {@link PecaDTO}. Bean gerenciado pelo Spring.
 */
@Component
public class PecaMapper {

    public Peca toEntity(PecaDTO dto) {
        Peca peca = new Peca(
                dto.getNome(),
                dto.getCodigoBarras(),
                dto.getFornecedorMarca(),
                dto.getQuantidadeEstoque(),
                dto.getPrecoCusto(),
                dto.getPrecoVenda(),
                dto.getCategoria()
        );
        peca.setTamanho(dto.getTamanho());
        peca.setCor(dto.getCor());
        return peca;
    }

    /** Copia os dados do DTO para uma entidade já gerenciada (usado no PUT). */
    public void atualizarEntidade(PecaDTO dto, Peca peca) {
        peca.setNome(dto.getNome());
        peca.setCodigoBarras(dto.getCodigoBarras());
        peca.setFornecedorMarca(dto.getFornecedorMarca());
        peca.setQuantidadeEstoque(dto.getQuantidadeEstoque());
        peca.setPrecoCusto(dto.getPrecoCusto());
        peca.setPrecoVenda(dto.getPrecoVenda());
        peca.setCategoria(dto.getCategoria());
        peca.setTamanho(dto.getTamanho());
        peca.setCor(dto.getCor());
    }

    public PecaDTO toDTO(Peca peca) {
        return new PecaDTO(
                peca.getCodigo(),
                peca.getNome(),
                peca.getCodigoBarras(),
                peca.getFornecedorMarca(),
                peca.getQuantidadeEstoque(),
                peca.getPrecoCusto(),
                peca.getPrecoVenda(),
                peca.getCategoria(),
                peca.getTamanho(),
                peca.getCor()
        );
    }
}
