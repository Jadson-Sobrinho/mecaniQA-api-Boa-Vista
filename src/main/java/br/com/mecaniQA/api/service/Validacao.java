package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.exception.DadosInvalidosException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Utilitário de validação das regras de entrada, gerenciado pelo Spring
 * (@Component) e injetado nos Services.
 */
@Component
public class Validacao {

    private static final BigDecimal VALOR_MAXIMO = new BigDecimal("9999999999.99");

    public void id(Long id) {
        if (id == null || id <= 0) {
            throw new DadosInvalidosException("Código deve ser positivo.");
        }
    }

    public void required(Object valor, String campo) {
        if (valor == null) {
            throw new DadosInvalidosException(campo + " é obrigatório.");
        }
    }

    public void text(String valor, String campo, int max) {
        if (valor == null || valor.isBlank() || valor.length() > max) {
            throw new DadosInvalidosException(campo + " é obrigatório e deve ter até " + max + " caracteres.");
        }
    }

    public void optional(String valor, String campo, int max) {
        if (valor != null && valor.length() > max) {
            throw new DadosInvalidosException(campo + " deve ter até " + max + " caracteres.");
        }
    }

    public void money(BigDecimal valor, String campo) {
        if (valor == null || valor.signum() < 0 || valor.compareTo(VALOR_MAXIMO) > 0
                || valor.stripTrailingZeros().scale() > 2) {
            throw new DadosInvalidosException(campo
                    + " deve ser informado, não negativo e ter até duas casas decimais (máximo 9999999999.99).");
        }
    }
}
