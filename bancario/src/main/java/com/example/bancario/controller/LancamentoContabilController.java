package com.example.bancario.controller;

import com.example.bancario.dto.response.LancamentoContabilResponseDTO;
import com.example.bancario.service.LancamentoContabilService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/lancamento")
@Slf4j
public class LancamentoContabilController {

    private final LancamentoContabilService lancamentoContabilService;

    @GetMapping("/transacao/{transacaoId}")
    public ResponseEntity<List<LancamentoContabilResponseDTO>> buscarPorTransacao(
            @PathVariable Long transacaoId) {
        log.info("Buscando lançamento por transação");
        return ResponseEntity.ok(
                lancamentoContabilService.buscarPorTransacao(transacaoId)
        );
    }
    @GetMapping("/conta-contabil/{contaContabilId}")
    public ResponseEntity<List<LancamentoContabilResponseDTO>> buscarPorContaContabil(
            @PathVariable Long contaContabilId) {
        log.info("Buscando lançamento por conta");
        return ResponseEntity.ok(
                lancamentoContabilService.buscarPorContaContabil(contaContabilId)
        );
    }
    @GetMapping("/periodo")
    public ResponseEntity<List<LancamentoContabilResponseDTO>> buscarPorPeriodo(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime inicio,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fim) {
        log.info("Buscando lançamento por periodo");
        return ResponseEntity.ok(
                lancamentoContabilService.buscarPorPeriodo(inicio, fim)
        );
    }
}
