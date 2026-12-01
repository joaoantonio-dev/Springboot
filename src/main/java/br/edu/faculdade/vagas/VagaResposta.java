package br.edu.faculdade.vagas;

import java.util.List;

public record VagaResposta(
        Long id,
        String titulo,
        String area,
        String senioridade,
        String local,
        boolean aceitaIniciante,
        String empresaSlug,
        List<String> tecnologias
) {
    public static VagaResposta de(Vaga v) {
        return new VagaResposta(v.id(), v.titulo(), v.area(), v.senioridade(),
                v.local(), v.aceitaIniciante(), v.empresa().slug(),
                v.tecnologias().stream().map(Tecnologia::nome).sorted().toList());
    }
}
