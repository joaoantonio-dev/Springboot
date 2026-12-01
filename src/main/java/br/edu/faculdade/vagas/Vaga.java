package br.edu.faculdade.vagas;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;

import java.util.HashSet;
import java.util.Set;

@Entity
public class Vaga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(length = 1000)
    private String descricao;

    @Column(nullable = false)
    private String area;

    @Column(nullable = false)
    private String senioridade;

    private String local;

    private boolean aceitaIniciante;

    // Muitas vagas para UMA empresa. Na tabela, vira a coluna empresa_id, com
    // chave estrangeira: o banco recusa uma vaga de empresa que não existe.
    // LAZY: a empresa só é buscada quando alguém pedir v.empresa().
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    // Muitas vagas para muitas tecnologias. A Vaga é o lado dono: é ela que
    // declara a tabela do meio (vaga_tecnologia). Set, e não List: a mesma
    // tecnologia duas vezes na mesma vaga não faz sentido.
    @ManyToMany
    @JoinTable(name = "vaga_tecnologia",
               joinColumns = @JoinColumn(name = "vaga_id"),
               inverseJoinColumns = @JoinColumn(name = "tecnologia_id"))
    private Set<Tecnologia> tecnologias = new HashSet<>();

    // Exigido pela JPA, e só por ela.
    protected Vaga() { }

    public Vaga(String titulo, String descricao, String area, String senioridade,
                String local, boolean aceitaIniciante, Empresa empresa) {
        trocarDados(titulo, descricao, area, senioridade, local, aceitaIniciante, empresa);
    }

    public void trocarDados(String titulo, String descricao, String area, String senioridade,
                            String local, boolean aceitaIniciante, Empresa empresa) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.area = area;
        this.senioridade = senioridade;
        this.local = local;
        this.aceitaIniciante = aceitaIniciante;
        this.empresa = empresa;
    }

    public Long id() { return id; }
    public String titulo() { return titulo; }
    public String descricao() { return descricao; }
    public String area() { return area; }
    public String senioridade() { return senioridade; }
    public String local() { return local; }
    public boolean aceitaIniciante() { return aceitaIniciante; }
    public Empresa empresa() { return empresa; }
    public Set<Tecnologia> tecnologias() { return Set.copyOf(tecnologias); }
}
