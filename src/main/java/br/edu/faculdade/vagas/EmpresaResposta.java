package br.edu.faculdade.vagas;

public record EmpresaResposta(
    Long id,
    String nome,
    String slug,
    String site,
    String descricao
) {
    public static EmpresaResposta de(Empresa e) {
        return new EmpresaResposta(e.id(), e.nome(), e.slug(), e.site(), e.descricao());
    }
}
