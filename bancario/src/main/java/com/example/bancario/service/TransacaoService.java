package com.example.bancario.service;

import com.example.bancario.dto.response.TransacaoResponseDTO;
import com.example.bancario.model.*;
import com.example.bancario.repository.ContaBancariaRepository;
import com.example.bancario.repository.ContaContabilRepository;
import com.example.bancario.repository.TransacaoRepository;
import com.example.bancario.validator.ContaBancariaValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransacaoService {
    private final ContaBancariaRepository contaBancariaRepository;
    private final TransacaoRepository transacaoRepository;
    private final ContaContabilRepository contaContabilRepository;
    private final ContaBancariaValidator contaBancariaValidator;
    private final LancamentoContabilService lancamentoContabilService;

    @Transactional
    public TransacaoResponseDTO deposito(Long id, BigDecimal valorDeposito){
        ContaBancaria contaBancaria = contaBancariaRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Conta Bancaria não encontrada!"));
        contaBancariaValidator.isAtiva(contaBancaria);

        if(valorDeposito.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Não é possivel depositar valor menor ou igual a zero.");
        }
        ContaContabil contaCaixa =
                contaContabilRepository.findByCodigo("1.01")
                        .orElseThrow(() -> new RuntimeException("Conta Caixa não encontrada"));

        ContaContabil contaDepositosClientes =
                contaContabilRepository.findByCodigo("2.01")
                        .orElseThrow(() -> new RuntimeException("Conta de depósitos não encontrada"));

        Transacao transacao = new Transacao();

        transacao.setContaDestino(contaBancaria);
        transacao.setStatus(StatusTransacao.PENDENTE);
        transacao.setCriadaEm(LocalDateTime.now());
        transacao.setValor(valorDeposito);
        transacao.setTipo(TipoTransacao.DEPOSITO);
        Transacao transacaoSalva = transacaoRepository.save(transacao);

        lancamentoContabilService.registrarLancamentos(transacao, valorDeposito, contaCaixa, contaDepositosClientes);

        transacaoSalva.setStatus(StatusTransacao.CONCLUIDA);
        transacaoSalva.setConcluidaEm(LocalDateTime.now());
        transacaoRepository.save(transacaoSalva);

        BigDecimal saldo = transacao.getValor().add(valorDeposito);
        contaBancaria.setSaldo(saldo);
        contaBancariaRepository.save(contaBancaria);

        return new TransacaoResponseDTO(transacaoSalva);
    }
    @Transactional
    public TransacaoResponseDTO transferencia(Long idContaDestino, BigDecimal valorTransferencia){
        ContaBancaria contaBancariaDestino = contaBancariaRepository.findById(idContaDestino)
                .orElseThrow(() -> new UsernameNotFoundException("Conta Bancaria não encontrada!"));
        contaBancariaValidator.isAtiva(contaBancariaDestino);

        ContaContabil contaCaixa =
                contaContabilRepository.findByCodigo("1.01")
                        .orElseThrow(() -> new RuntimeException("Conta Caixa não encontrada"));

        ContaContabil contaDepositosClientes =
                contaContabilRepository.findByCodigo("2.01")
                        .orElseThrow(() -> new RuntimeException("Conta de depósitos não encontrada"));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Cliente cliente = (Cliente) authentication.getPrincipal();

        ContaBancaria contaBancariaOrigem = contaBancariaRepository.findClienteById(cliente.getId())
                .orElseThrow(()-> new UsernameNotFoundException("Conta Bancaria não encontrada!"));

        Transacao transacao = new Transacao();

        transacao.setContaDestino(contaBancariaDestino);
        transacao.setCriadaEm(LocalDateTime.now());
        transacao.setTipo(TipoTransacao.TRANSFERENCIA);
        transacao.setValor(valorTransferencia);
        transacao.setStatus(StatusTransacao.PENDENTE);
        transacao.setContaOrigem(contaBancariaOrigem);
        Transacao transacaoSalva = transacaoRepository.save(transacao);

        lancamentoContabilService.registrarLancamentos(transacao, valorTransferencia, contaCaixa, contaDepositosClientes);

        transacaoSalva.setConcluidaEm(LocalDateTime.now());
        transacaoSalva.setStatus(StatusTransacao.CONCLUIDA);

        transacaoRepository.save(transacaoSalva);

        BigDecimal saldo = transacao.getValor().add(valorTransferencia);
        contaBancariaDestino.setSaldo(saldo);
        contaBancariaRepository.save(contaBancariaDestino);

        return new TransacaoResponseDTO(transacaoSalva);
    }
    @Transactional
    public TransacaoResponseDTO saque(Long id, BigDecimal valorSaque){
        ContaBancaria contaBancaria = contaBancariaRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Conta Bancaria não encontrada!"));
        contaBancariaValidator.isAtiva(contaBancaria);

        Transacao transacao = new Transacao();
        ContaContabil contaCaixa =
                contaContabilRepository.findByCodigo("1.01")
                        .orElseThrow(() -> new RuntimeException("Conta Caixa não encontrada"));

        ContaContabil contaDepositosClientes =
                contaContabilRepository.findByCodigo("2.01")
                        .orElseThrow(() -> new RuntimeException("Conta de depósitos não encontrada"));
        if(valorSaque.compareTo(transacao.getValor()) > 0){
            throw new IllegalArgumentException("Valor de saque maior que valor disponivel em conta.");
        }
        transacao.setStatus(StatusTransacao.PENDENTE);
        transacao.setValor(valorSaque);
        transacao.setCriadaEm(LocalDateTime.now());
        transacao.setTipo(TipoTransacao.SAQUE);
        Transacao transacaoSalva = transacaoRepository.save(transacao);
        lancamentoContabilService.registrarLancamentos(transacao, valorSaque, contaCaixa, contaDepositosClientes);
        transacaoSalva.setStatus(StatusTransacao.CONCLUIDA);
        transacaoSalva.setConcluidaEm(LocalDateTime.now());
        transacaoRepository.save(transacaoSalva);

        BigDecimal saldo = transacao.getValor().subtract(valorSaque);
        contaBancaria.setSaldo(saldo);
        contaBancariaRepository.save(contaBancaria);

        return new TransacaoResponseDTO(transacaoSalva);
    }

}
