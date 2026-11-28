package br.com.mecaniQA.api.controller;

import br.com.mecaniQA.api.dto.PecaDTO;
import br.com.mecaniQA.api.service.PecaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints REST de peças. Erros são tratados pelo GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/pecas")
public class PecaController {

    private final PecaService service;

    public PecaController(PecaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<PecaDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<PecaDTO> buscar(@PathVariable Long codigo) {
        return ResponseEntity.ok(service.buscar(codigo));
    }

    @PostMapping
    public ResponseEntity<PecaDTO> criar(@RequestBody PecaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dto));
    }

    @PutMapping("/{codigo}")
    public ResponseEntity<PecaDTO> atualizar(@PathVariable Long codigo, @RequestBody PecaDTO dto) {
        return ResponseEntity.ok(service.atualizar(codigo, dto));
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> excluir(@PathVariable Long codigo) {
        service.excluir(codigo);
        return ResponseEntity.noContent().build();
    }
}
