package br.com.fiap.restaurante.auth.exception;

public class InvalidCredentialsException extends RuntimeException {

  public InvalidCredentialsException() {
    super("Credenciais inválidas.");
  }
}