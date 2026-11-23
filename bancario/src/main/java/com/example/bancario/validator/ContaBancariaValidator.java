package com.example.bancario.validator;

import com.example.bancario.model.*;
import com.example.bancario.repository.LancamentoContabilRespository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class ContaBancariaValidator {
    private LancamentoContabilRespository lancamentoContabilRespository;


    public void isAtiva(ContaBancaria contaBancaria){
        Cliente cliente = contaBancaria.getCliente();
        if(cliente.getStatusConta() != StatusConta.ATIVA){
            throw new IllegalArgumentException("Cliente não está ativo!");
        }
        if(contaBancaria.getStatus() != StatusConta.ATIVA){
            throw new IllegalArgumentException("Erro, Conta Bancaria não ativa!");
        }
    }
    public void salvarLancamentoContabil(Transacao transacao, BigDecimal valorDeposito, ContaContabil contaCaixa, ContaContabil contaDepositosClientes){
        LancamentoContabil debito = new LancamentoContabil();
        debito.setTransacao(transacao);
        debito.setValor(valorDeposito);
        debito.setContaContabil(contaCaixa);
        debito.setNatureza(TipoLancamento.DEBITO);
        debito.setCriadoEm(LocalDateTime.now());

        LancamentoContabil credito = new LancamentoContabil();
        credito.setTransacao(transacao);
        credito.setValor(valorDeposito);
        credito.setContaContabil(contaDepositosClientes);
        credito.setNatureza(TipoLancamento.CREDITO);
        credito.setCriadoEm(LocalDateTime.now());

        lancamentoContabilRespository.save(debito);
        lancamentoContabilRespository.save(credito);
    }
}
