package br.com.mecaniQA.api.controller;

import br.com.mecaniQA.api.dto.ItemPedidoPecaDTO;
import br.com.mecaniQA.api.dto.PedidoPecasDTO;
import br.com.mecaniQA.api.service.PedidoPecasService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints REST de pedidos de peças. Erros são tratados pelo GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/pedidos-pecas")
public class PedidoPecasController {

    private final PedidoPecasService service;

    public PedidoPecasController(PedidoPecasService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<PedidoPecasDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<PedidoPecasDTO> buscar(@PathVariable Long codigo) {
        return ResponseEntity.ok(service.buscar(codigo));
    }

    @PostMapping
    public ResponseEntity<PedidoPecasDTO> criar(@RequestBody PedidoPecasDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dto));
    }

    @PostMapping("/{codigo}/itens")
    public ResponseEntity<PedidoPecasDTO> adicionarItem(@PathVariable Long codigo,
                                                        @RequestBody ItemPedidoPecaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.adicionarItem(codigo, dto));
    }

    @PatchMapping("/{codigo}/status")
    public ResponseEntity<PedidoPecasDTO> alterarStatus(@PathVariable Long codigo,
                                                        @RequestBody PedidoPecasDTO dto) {
        return ResponseEntity.ok(service.alterarStatus(codigo, dto));
    }
}
