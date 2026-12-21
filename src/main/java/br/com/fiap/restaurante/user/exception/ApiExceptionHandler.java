package br.com.fiap.restaurante.user.exception;

import br.com.fiap.restaurante.auth.exception.InvalidCredentialsException;
import br.com.fiap.restaurante.auth.exception.AuthenticationFailureException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(DuplicateUserDataException.class)
    ProblemDetail handleDuplicate(DuplicateUserDataException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Conflito de cadastro");
        return problem;
    }

    @ExceptionHandler(AuthenticationFailureException.class)
    ProblemDetail authenticationFailure() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Falha interna na autenticação.");
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    ProblemDetail invalidCredentials() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Credenciais inválidas.");
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    ProblemDetail handleValidation() {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Dados inválidos");
        problem.setDetail("Verifique os campos obrigatórios e seus formatos.");
        return problem;
    }

    @ExceptionHandler(DadosDivergentesException.class)
    ProblemDetail invalidDataIdentification (){
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Invalid Data.");
    }

    @ExceptionHandler(UsuarioDesconhecidoException.class)
    ProblemDetail unknownUser() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Unknown user");
    }
}
