package br.com.mecaniQA.api.exception;

import br.com.mecaniQA.api.dto.ErroDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Tratamento global de exceções da API.
 *
 * Substitui os blocos try/catch que eram repetidos em todos os métodos dos
 * Controllers na OAT 3. Cada exceção é convertida no Status HTTP adequado com
 * o mesmo payload JSON padronizado ({@link ErroDTO}: {"mensagem": "..."}).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final String MENSAGEM_CONFLITO = "Operação conflita com dados existentes ou vinculados.";
    private static final String MENSAGEM_ERRO_INTERNO = "Não foi possível concluir a operação.";

    /** 400 - regra de validação violada (exceção customizada da OAT 3). */
    @ExceptionHandler(DadosInvalidosException.class)
    public ResponseEntity<ErroDTO> tratarDadosInvalidos(DadosInvalidosException e) {
        return resposta(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /** 404 - registro inexistente (exceção customizada da OAT 3). */
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroDTO> tratarNaoEncontrado(RecursoNaoEncontradoException e) {
        return resposta(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /** 409 - conflito de dados (exceção customizada da OAT 3). */
    @ExceptionHandler(ConflitoDadosException.class)
    public ResponseEntity<ErroDTO> tratarConflito(ConflitoDadosException e) {
        LOG.warn("Conflito de persistência", e);
        return resposta(HttpStatus.CONFLICT, e.getMessage());
    }

    /**
     * 409 - violação de integridade detectada pelo banco/JPA (FK, NOT NULL, CHECK...),
     * por exemplo ao excluir uma peça que está em um pedido.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroDTO> tratarIntegridade(DataIntegrityViolationException e) {
        LOG.warn("Violação de integridade no banco de dados", e);
        return resposta(HttpStatus.CONFLICT, MENSAGEM_CONFLITO);
    }

    /** 500 - falha de persistência (exceção customizada da OAT 3). Detalhes ficam só no log. */
    @ExceptionHandler(PersistenciaException.class)
    public ResponseEntity<ErroDTO> tratarPersistencia(PersistenciaException e) {
        LOG.error("Falha de persistência", e);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, MENSAGEM_ERRO_INTERNO);
    }

    /** 500 - qualquer outra falha de acesso a dados lançada pelo Spring Data JPA. */
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErroDTO> tratarAcessoDados(DataAccessException e) {
        LOG.error("Falha de acesso ao banco de dados", e);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, MENSAGEM_ERRO_INTERNO);
    }

    /** 400 - JSON mal formado, corpo ausente ou valor de enum inexistente. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroDTO> tratarCorpoInvalido(HttpMessageNotReadableException e) {
        return resposta(HttpStatus.BAD_REQUEST, "Corpo da requisição ausente ou inválido.");
    }

    /** 400 - parâmetro de caminho com tipo errado (ex.: /api/pecas/abc). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroDTO> tratarParametroInvalido(MethodArgumentTypeMismatchException e) {
        return resposta(HttpStatus.BAD_REQUEST, "Parâmetro '" + e.getName() + "' inválido.");
    }

    private ResponseEntity<ErroDTO> resposta(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(new ErroDTO(mensagem));
    }
}
