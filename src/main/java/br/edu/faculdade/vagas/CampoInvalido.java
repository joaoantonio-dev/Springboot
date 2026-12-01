package br.edu.faculdade.vagas;

/**
 * Um campo que passou na validação de formato, mas aponta para algo que não
 * existe: o empresaSlug de uma empresa que ninguém cadastrou. É erro de quem
 * chamou (400), e sai no mesmo formato do @Valid: uma lista de campos.
 */
public class CampoInvalido extends RuntimeException {

    private final String campo;

    public CampoInvalido(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    public String campo() {
        return campo;
    }
}
