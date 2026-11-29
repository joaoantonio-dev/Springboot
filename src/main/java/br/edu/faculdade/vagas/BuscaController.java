package br.edu.faculdade.vagas;

import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/vagas")
public class BuscaController {

    private final BuscaService servico;

    public BuscaController(BuscaService servico) {
        this.servico = servico;
    }

    // Filtro que não veio = sem restrição (200 com a lista inteira).
    // Filtro com mais de 60 caracteres = 400.
    @GetMapping("/busca")
    public List<VagaResposta> buscar(
            @RequestParam(required = false)
            @Size(max = 60, message = "a área aceita no máximo 60 caracteres") String area,

            @RequestParam(required = false)
            @Size(max = 60, message = "a senioridade aceita no máximo 60 caracteres") String senioridade,

            @RequestParam(required = false) Boolean aceitaIniciante) {
        return servico.buscar(area, senioridade, aceitaIniciante);
    }
}