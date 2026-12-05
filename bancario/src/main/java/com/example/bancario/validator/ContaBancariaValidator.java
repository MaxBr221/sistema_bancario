package com.example.bancario.validator;

import com.example.bancario.model.Cliente;
import com.example.bancario.model.ContaBancaria;
import com.example.bancario.model.StatusConta;
import com.example.bancario.repository.LancamentoContabilRespository;
import org.springframework.stereotype.Component;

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
