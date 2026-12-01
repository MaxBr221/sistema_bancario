package com.example.bancario.dto.request;

import com.example.bancario.model.ContaContabil;
import com.example.bancario.model.TipoLancamento;
import com.example.bancario.model.Transacao;

import java.math.BigDecimal;

public record LancamentoContabilRequestDTO(Transacao transacao, ContaContabil contaContabil, TipoLancamento natureza,
                                           BigDecimal valor) {
}
