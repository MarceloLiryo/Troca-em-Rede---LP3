package br.uneb.lp3.trocaemrede.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(RegistroNaoEncontradoException.class)
    public ProblemDetail tratarRegistroNaoEncontrado(RegistroNaoEncontradoException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, erro.getMessage());
    }

    @ExceptionHandler(ConflitoException.class)
    public ProblemDetail tratarConflito(ConflitoException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, erro.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail tratarAcessoNegado(AccessDeniedException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, erro.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail tratarCamposInvalidos(MethodArgumentNotValidException erro) {
        Map<String, String> campos = new LinkedHashMap<>();
        erro.getBindingResult().getFieldErrors().forEach(
                campo -> campos.putIfAbsent(campo.getField(), campo.getDefaultMessage()));

        ProblemDetail resposta = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Revise os campos informados.");
        resposta.setProperty("erros", campos);
        return resposta;
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ProblemDetail tratarParametroInvalido(HandlerMethodValidationException erro) {
        Map<String, String> campos = new LinkedHashMap<>();
        erro.getAllErrors().forEach(item -> {
            if (item instanceof FieldError campo) {
                campos.putIfAbsent(campo.getField(), campo.getDefaultMessage());
            }
        });
        String mensagem = erro.getAllErrors().stream()
                .map(campo -> campo.getDefaultMessage())
                .findFirst()
                .orElse("Revise os parâmetros informados.");
        ProblemDetail resposta = ProblemDetail.forStatusAndDetail(erro.getStatusCode(), mensagem);
        if (!campos.isEmpty()) {
            resposta.setProperty("erros", campos);
        }
        return resposta;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail tratarTipoInvalido(MethodArgumentTypeMismatchException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Valor inválido para " + erro.getName() + ".");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail tratarJsonInvalido() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Envie um JSON válido com os dados solicitados.");
    }
}
