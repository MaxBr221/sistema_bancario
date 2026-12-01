package com.example.bancario.service;

import com.example.bancario.dto.request.ContaBancariaRequest;
import com.example.bancario.dto.response.ContaBancariaResponse;
import com.example.bancario.dto.response.TransacaoResponseDTO;
import com.example.bancario.model.Cliente;
import com.example.bancario.model.ContaBancaria;
import com.example.bancario.model.StatusConta;
import com.example.bancario.model.Transacao;
import com.example.bancario.repository.ClienteRepository;
import com.example.bancario.repository.ContaBancariaRepository;
import com.example.bancario.repository.TransacaoRepository;
import com.example.bancario.validator.ContaBancariaValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContaBancariaService {
    private final ContaBancariaRepository contaBancariaRepository;
    private final TransacaoRepository transacaoRepository;
    private final ClienteRepository clienteRepository;
    private final ContaBancariaValidator contaBancariaValidator;

    @Transactional
    public ContaBancariaResponse criarContaBancaria(ContaBancariaRequest contaBancariaRequest){
        if(contaBancariaRepository.existsByNumero(contaBancariaRequest.numero())){
            throw new IllegalArgumentException("Conta já criada!");
        }
        if(!clienteRepository.existsByCpf(contaBancariaRequest.cliente().getCpf())){
            throw new UsernameNotFoundException("Cliente não ativo ainda!");
        }
        ContaBancaria contaBancaria = new ContaBancaria();
        contaBancaria.setCliente(contaBancaria.getCliente());
        contaBancaria.setNumero(contaBancaria.getNumero());
        contaBancaria.setAgencia(contaBancaria.getAgencia());
        contaBancaria.setTipo(contaBancaria.getTipo());
        contaBancaria.setCriadaEm(LocalDateTime.now());
        contaBancaria.setStatus(StatusConta.ATIVA);
        ContaBancaria contaSalva = contaBancariaRepository.save(contaBancaria);

        return new ContaBancariaResponse(contaSalva);
    }
    public ContaBancariaResponse consultaConta(String numero){
        ContaBancaria contaBancaria = contaBancariaRepository.findContaBancariaByNumero(numero)
                .orElseThrow(()-> new UsernameNotFoundException("Conta Bancária não existente!"));
        contaBancariaValidator.isAtiva(contaBancaria);

        return new ContaBancariaResponse(contaBancaria);
    }
    public BigDecimal consultaSaldo(String numero){
        ContaBancaria contaBancaria = contaBancariaRepository.findContaBancariaByNumero(numero)
                .orElseThrow(()-> new UsernameNotFoundException("Conta Bancária não existente!"));
        contaBancariaValidator.isAtiva(contaBancaria);
        return contaBancaria.getSaldo();
    }
    public List<TransacaoResponseDTO> extratoBancario(String numero){
        ContaBancaria contaBancaria = contaBancariaRepository.findContaBancariaByNumero(numero)
                .orElseThrow(()-> new UsernameNotFoundException("Conta Bancária não existente!"));
        contaBancariaValidator.isAtiva(contaBancaria);

        List<Transacao> transacaos = transacaoRepository.findContaBancariaByNumero(numero);
        return TransacaoResponseDTO.fromList(transacaos);
    }

    @Transactional
    public void desativarConta(String numero){
        ContaBancaria contaBancaria = contaBancariaRepository.findContaBancariaByNumero(numero)
                .orElseThrow(()-> new UsernameNotFoundException("Conta Bancária não existente!"));
        if(contaBancaria.getStatus() == StatusConta.ENCERRADA){
            throw new IllegalArgumentException("Sua conta já está encerrada!");
        }
        if(contaBancaria.getSaldo().compareTo(BigDecimal.ZERO) != 0){
            throw new IllegalArgumentException("Seu saldo deve ser igual a zero para desativar a conta.");
        }
        contaBancaria.setStatus(StatusConta.ENCERRADA);
        contaBancariaRepository.save(contaBancaria);
    }
    @Transactional
    public void bloquearConta(String numero){
        ContaBancaria contaBancaria = contaBancariaRepository.findContaBancariaByNumero(numero)
                .orElseThrow(()-> new UsernameNotFoundException("Conta bancaria não existente!"));
        contaBancariaValidator.isAtiva(contaBancaria);
        contaBancaria.setStatus(StatusConta.BLOQUEADA);
        contaBancariaRepository.save(contaBancaria);
    }
    @Transactional
    public void desbloquearConta(String numero){
        ContaBancaria contaBancaria = contaBancariaRepository.findContaBancariaByNumero(numero)
                .orElseThrow(()-> new UsernameNotFoundException("Conta bancaria não existente!"));
        Cliente cliente = contaBancaria.getCliente();
        if(!clienteRepository.existsByCpf(cliente.getCpf())){
            throw new UsernameNotFoundException("Usuário não existente!");
        }
        if(contaBancaria.getStatus() != StatusConta.BLOQUEADA){
            throw new IllegalArgumentException("Essa conta não está bloqueada!");
        }
        contaBancaria.setStatus(StatusConta.ATIVA);
        contaBancariaRepository.save(contaBancaria);
    }
}
