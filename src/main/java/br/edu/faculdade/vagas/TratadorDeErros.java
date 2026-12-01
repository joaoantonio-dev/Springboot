package br.edu.faculdade.vagas;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.dao.InvalidDataAccessApiUsageException;



import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail campoInvalido(MethodArgumentNotValidException e) {
        ProblemDetail problema = ProblemDetail
                .forStatusAndDetail(HttpStatus.BAD_REQUEST,
                        "Um ou mais campos estão inválidos.");
        problema.setTitle("Dados inválidos");

        Map<String, String> erros = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> erros.put(f.getField(), f.getDefaultMessage()));
        problema.setProperty("campos", erros);

        return problema;
    }

    @ExceptionHandler(RecursoJaExiste.class)
    public ProblemDetail recursoJaExiste(RecursoJaExiste e) {
        ProblemDetail problema = ProblemDetail
                .forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
        problema.setTitle("Conflito");
        return problema;
    }

    @ExceptionHandler(EmpresaEmUso.class)
    public ProblemDetail empresaEmUso(EmpresaEmUso e) {
        ProblemDetail problema = ProblemDetail
                .forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
        problema.setTitle("Empresa possui vagas");
        return problema;
    }
    @ExceptionHandler(InvalidDataAccessApiUsageException.class)
    public ProblemDetail sortInvalido(InvalidDataAccessApiUsageException e) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Parâmetro inválido");
        pd.setDetail("Campo de ordenação inexistente.");
        return pd;
    }
    // Aula 07: um campo que aponta para algo que não existe (o empresaSlug da vaga).
    @ExceptionHandler(CampoInvalido.class)
    public ProblemDetail referenciaInvalida(CampoInvalido e) {
        ProblemDetail problema = ProblemDetail
                .forStatusAndDetail(HttpStatus.BAD_REQUEST, "Um ou mais campos estão inválidos.");
        problema.setTitle("Dados inválidos");
        problema.setProperty("campos", Map.of(e.campo(), e.getMessage()));
        return problema;
    }
}
