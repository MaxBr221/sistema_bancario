package com.example.bancario.repository;

import com.example.bancario.model.LancamentoContabil;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface LancamentoContabilRespository extends JpaRepository<LancamentoContabil, Long> {
    List<LancamentoContabil> findByTransacaoId(Long transacaoId);

    List<LancamentoContabil> findByContaContabilId(Long contaContabilId);

    List<LancamentoContabil> findByCriadoEmBetween(
            LocalDateTime inicio,
            LocalDateTime fim
    );
}
