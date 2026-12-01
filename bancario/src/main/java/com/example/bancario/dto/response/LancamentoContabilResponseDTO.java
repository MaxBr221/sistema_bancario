package com.example.bancario.dto.response;

import com.example.bancario.model.ContaContabil;
import com.example.bancario.model.LancamentoContabil;
import com.example.bancario.model.TipoLancamento;
import com.example.bancario.model.Transacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record LancamentoContabilResponseDTO(Long id, Transacao transacao, ContaContabil contaContabil, TipoLancamento natureza,
                                            BigDecimal valor, LocalDateTime criadoEm) {

    public LancamentoContabilResponseDTO (LancamentoContabil lancamentoContabil){
        this(lancamentoContabil.getId(), lancamentoContabil.getTransacao(),
                lancamentoContabil.getContaContabil(), lancamentoContabil.getNatureza(),
                lancamentoContabil.getValor(), lancamentoContabil.getCriadoEm());
    }
    public static List<LancamentoContabilResponseDTO> fromList(List<LancamentoContabil> lancamentoContabils) {
        return lancamentoContabils.stream()
                .map(lancamento -> new LancamentoContabilResponseDTO(lancamento))
                .toList();
    }
}
