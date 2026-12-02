package br.edu.faculdade.vagas;

public record PessoaResposta(
    Long id,
    String nome,
    String email,
    String area,
    String senioridade
) {
    public static PessoaResposta de(Pessoa p) {
        return new PessoaResposta(p.id(), p.nome(), p.email(), p.area(), p.senioridade());
    }
}
