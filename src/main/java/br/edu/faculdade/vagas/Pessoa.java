package br.edu.faculdade.vagas;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Pessoa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    private String area;

    private String senioridade;

    // Exigido pela JPA, e so por ela.
    protected Pessoa() { }

    public Pessoa(String nome, String email, String area, String senioridade) {
        trocarDados(nome, email, area, senioridade);
    }

    public void trocarDados(String nome, String email, String area, String senioridade) {
        this.nome = nome;
        this.email = email;
        this.area = area;
        this.senioridade = senioridade;
    }

    public Long id() { return id; }
    public String nome() { return nome; }
    public String email() { return email; }
    public String area() { return area; }
    public String senioridade() { return senioridade; }
}