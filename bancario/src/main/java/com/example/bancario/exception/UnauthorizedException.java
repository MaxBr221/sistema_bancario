package com.example.bancario.exception;

public class UnauthorizedException extends RuntimeException{
    public UnauthorizedException(String mensagem) {
        super(mensagem);
    }

}
