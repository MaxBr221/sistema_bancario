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
}
