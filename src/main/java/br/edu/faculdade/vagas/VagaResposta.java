package br.edu.faculdade.vagas;

public record VagaResposta(
        Long id,
        String titulo,
        String area,
        String senioridade,
        String local,
        boolean aceitaIniciante,
        String empresaSlug
) {
    public static VagaResposta de(Vaga v) {
        return new VagaResposta(v.id(), v.titulo(), v.area(), v.senioridade(),
                v.local(), v.aceitaIniciante(), v.empresaSlug());
    }
}