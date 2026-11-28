package br.com.mecaniQA.api;

import br.com.mecaniQA.api.controller.PecaController;
import br.com.mecaniQA.api.dto.PecaDTO;
import br.com.mecaniQA.api.exception.ConflitoDadosException;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.GlobalExceptionHandler;
import br.com.mecaniQA.api.exception.PersistenciaException;
import br.com.mecaniQA.api.exception.RecursoNaoEncontradoException;
import br.com.mecaniQA.api.service.PecaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Verifica, via MockMvc, que o GlobalExceptionHandler (@RestControllerAdvice)
 * converte as exceções nos Status HTTP corretos sem try/catch nos Controllers.
 */
class ControllerResponseTest {

    private PecaService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(PecaService.class);
        mvc = MockMvcBuilders.standaloneSetup(new PecaController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void invalidIdIs400() throws Exception {
        when(service.buscar(0L)).thenThrow(new DadosInvalidosException("Código deve ser positivo."));
        mvc.perform(get("/api/pecas/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Código deve ser positivo."));
    }

    @Test
    void notFoundIs404() throws Exception {
        when(service.buscar(anyLong())).thenThrow(new RecursoNaoEncontradoException("Ausente"));
        mvc.perform(get("/api/pecas/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Ausente"));
    }

    @Test
    void conflictsAre409() throws Exception {
        doThrow(new ConflitoDadosException("Vinculado")).when(service).excluir(1L);
        mvc.perform(delete("/api/pecas/1")).andExpect(status().isConflict());

        doThrow(new DataIntegrityViolationException("FK pecas")).when(service).excluir(2L);
        mvc.perform(delete("/api/pecas/2"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem", not(containsString("FK"))));
    }

    @Test
    void persistenceFailureIs500WithoutLeakingDetails() throws Exception {
        when(service.buscar(anyLong())).thenThrow(new PersistenciaException("SQL confidencial"));
        mvc.perform(get("/api/pecas/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.mensagem", not(containsString("SQL confidencial"))));
    }

    @Test
    void malformedJsonAndWrongPathTypeAre400() throws Exception {
        mvc.perform(post("/api/pecas").contentType(MediaType.APPLICATION_JSON).content("{nome:"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").exists());
        mvc.perform(get("/api/pecas/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    @Test
    void successfulCreateAndDeleteUse201And204() throws Exception {
        when(service.criar(any(PecaDTO.class))).thenAnswer(inv -> inv.getArgument(0));
        mvc.perform(post("/api/pecas").contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"Filtro\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Filtro"));
        mvc.perform(delete("/api/pecas/1")).andExpect(status().isNoContent());
        verify(service).excluir(1L);
    }
}
