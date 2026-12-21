package br.com.fiap.restaurante.user.exception;

import org.springframework.http.HttpStatus;

public class UsuarioDesconhecidoException extends RuntimeException{
    public UsuarioDesconhecidoException(){
        super(HttpStatus.UNAUTHORIZED.name());
    }
}
