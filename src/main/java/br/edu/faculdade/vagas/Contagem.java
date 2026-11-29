package br.edu.faculdade.vagas;

/**
 * Uma linha de "group by": a chave (a área, a senioridade...) e quantas
 * vagas têm aquela chave. Não é entidade e não tem tabela: é só o formato
 * da resposta que o banco devolve (isso se chama projeção).
 */
public record Contagem(String chave, Long total) { }