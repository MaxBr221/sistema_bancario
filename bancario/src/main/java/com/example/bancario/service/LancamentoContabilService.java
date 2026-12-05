package com.example.bancario.service;

import com.example.bancario.dto.response.LancamentoContabilResponseDTO;
import com.example.bancario.exception.IllegalArgumentException;
import com.example.bancario.model.*;
import com.example.bancario.repository.LancamentoContabilRespository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LancamentoContabilService {
    private final LancamentoContabilRespository respository;

    @Transactional
    public void registrarLancamentos(
            Transacao transacao,
            BigDecimal valor,
            ContaBancaria contaBancaria,
            ContaContabil contaDebito,
            ContaContabil contaCredito) {

        validarDados(transacao, valor, contaBancaria, contaDebito, contaCredito);

        LancamentoContabil debito = criarLancamento(
                transacao,
                valor,
                contaBancaria,
                contaDebito,
                TipoLancamento.DEBITO
        );

        LancamentoContabil credito = criarLancamento(
                transacao,
                valor,
                contaBancaria,
                contaCredito,
                TipoLancamento.CREDITO
        );

        validarEquilibrio(List.of(debito, credito));

        respository.saveAll(List.of(debito, credito));
    }

    private LancamentoContabil criarLancamento(
            Transacao transacao,
            BigDecimal valor,
            ContaBancaria contaBancaria,
            ContaContabil contaContabil,
            TipoLancamento natureza) {

        LancamentoContabil lancamento = new LancamentoContabil();

        lancamento.setTransacao(transacao);
        lancamento.setValor(valor);
        lancamento.setContaBancaria(contaBancaria);
        lancamento.setContaContabil(contaContabil);
        lancamento.setNatureza(natureza);
        lancamento.setCriadoEm(LocalDateTime.now());

        return lancamento;
    }
    private void validarDados(
            Transacao transacao,
            BigDecimal valor,
            ContaBancaria contaBancaria,
            ContaContabil contaDebito,
            ContaContabil contaCredito) {

        if (transacao == null) {
            throw new IllegalArgumentException(
                    "Transação não informada."
            );
        }

        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "O valor do lançamento deve ser positivo."
            );
        }

        if (contaDebito == null || contaCredito == null || contaBancaria == null) {
            throw new IllegalArgumentException(
                    "As contas contábeis devem ser informadas."
            );
        }
    }
    private void validarEquilibrio(List<LancamentoContabil> lancamentos) {

        BigDecimal totalDebito = lancamentos.stream()
                .filter(l -> l.getNatureza() == TipoLancamento.DEBITO)
                .map(LancamentoContabil::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCredito = lancamentos.stream()
                .filter(l -> l.getNatureza() == TipoLancamento.CREDITO)
                .map(LancamentoContabil::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalDebito.compareTo(totalCredito) != 0) {
            throw new IllegalArgumentException(
                    "Lançamento contábil não está equilibrado."
            );
        }
    }
    @Transactional(readOnly = true)
    public List<LancamentoContabilResponseDTO> buscarPorTransacao(Long transacaoId) {
        List<LancamentoContabil> lancamentoContabils = respository.findByTransacaoId(transacaoId);
        return LancamentoContabilResponseDTO.fromList(lancamentoContabils);
    }
    //só leitura (readOnly = true)
    public List<LancamentoContabilResponseDTO> buscarPorContaContabil(
            Long contaContabilId) {
        List<LancamentoContabil> lancamentoContabils = respository.findByContaContabilId(contaContabilId);
        return LancamentoContabilResponseDTO.fromList(lancamentoContabils);
    }
    public List<LancamentoContabilResponseDTO> buscarPorPeriodo(
            LocalDateTime inicio,
            LocalDateTime fim) {

        if (inicio == null || fim == null || inicio.isAfter(fim)) {
            throw new IllegalArgumentException(
                    "Período informado é inválido."
            );
        }
        List<LancamentoContabil> lancamentoContabils = respository.findByCriadoEmBetween(inicio, fim);
        return LancamentoContabilResponseDTO.fromList(lancamentoContabils);
    }
}
