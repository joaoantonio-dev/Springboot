package br.edu.faculdade.vagas;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/empresas")
public class EmpresaController {

    private final EmpresaService servico;

    public EmpresaController(EmpresaService servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<EmpresaResposta> listar(@RequestParam(required = false) String nome) {
        return servico.listar(nome);
    }

    @GetMapping("/{slug}")
    public ResponseEntity<EmpresaResposta> porSlug(@PathVariable String slug) {
        return servico.buscarPorSlug(slug)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{slug}/vagas")
    public ResponseEntity<List<VagaResposta>> vagasDaEmpresa(@PathVariable String slug) {
        return servico.listarVagasDaEmpresa(slug)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<EmpresaResposta> criar(@Valid @RequestBody EmpresaEntrada entrada) {
        EmpresaResposta salva = servico.criar(entrada);
        URI onde = URI.create("/empresas/" + salva.slug());
        return ResponseEntity.created(onde).body(salva);
    }

    @DeleteMapping("/{slug}")
    public ResponseEntity<Void> apagar(@PathVariable String slug) {
        return switch (servico.apagar(slug)) {
            case APAGADA -> ResponseEntity.noContent().build();
            case NAO_ENCONTRADA -> ResponseEntity.notFound().build();
        };
    }
}
