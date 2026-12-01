package br.edu.faculdade.vagas;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VagaRepository extends JpaRepository<Vaga, Long> {

    // Aula 07: toda vaga que sai pela API mostra a empresa e as tecnologias.
    // Quem busca vaga busca os dois JUNTO, no mesmo select, com join. Sem isto:
    // 1 select das vagas + 1 por empresa (o N+1) ou, com o open-in-view
    // desligado, LazyInitializationException.
    @Override
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    List<Vaga> findAll();

    @Override
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    Optional<Vaga> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    Page<Vaga> findAll(Pageable pageable);

    // Aula 08: a busca dentro do banco, com os cinco filtros opcionais.
    // Cada filtro vira "(:x is null or ...)": filtro que não veio não restringe nada.
    // O cast: no PostgreSQL, um parâmetro null chega sem tipo (bytea), e
    // lower(bytea) não existe. O cast diz que é texto.
    // O exists, e não join: o join descartaria as vagas sem nenhuma tecnologia
    // mesmo quando ninguém pediu filtro de tecnologia.
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    @Query("""
            select v from Vaga v
            where (:area is null or lower(v.area) = lower(cast(:area as String)))
              and (:senioridade is null or lower(v.senioridade) = lower(cast(:senioridade as String)))
              and (:aceitaIniciante is null or v.aceitaIniciante = :aceitaIniciante)
              and (:empresa is null or v.empresa.slug = :empresa)
              and (:tecnologia is null or exists (
                    select t from v.tecnologias t
                    where lower(t.nome) = lower(cast(:tecnologia as String))))
            order by v.id
            """)
    List<Vaga> buscar(@Param("area") String area,
                      @Param("senioridade") String senioridade,
                      @Param("aceitaIniciante") Boolean aceitaIniciante,
                      @Param("empresa") String empresa,
                      @Param("tecnologia") String tecnologia);

    // Contagens feitas pelo banco, com group by.
    @Query("""
            select new br.edu.faculdade.vagas.Contagem(v.area, count(v))
            from Vaga v
            group by v.area
            order by v.area
            """)
    List<Contagem> contarPorArea();

    @Query("""
            select new br.edu.faculdade.vagas.Contagem(v.senioridade, count(v))
            from Vaga v
            group by v.senioridade
            order by v.senioridade
            """)
    List<Contagem> contarPorSenioridade();

    long countByAceitaIniciante(boolean aceitaIniciante);

    // Usadas pela frente 2 (empresa). Desde a aula 07 a vaga aponta para a
    // empresa, e não guarda mais o slug: o caminho é v.empresa.slug.
    @Query("select count(v) from Vaga v where v.empresa.slug = :slug")
    long contarPorEmpresaSlug(@Param("slug") String slug);

    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    @Query("select v from Vaga v where v.empresa.slug = :slug order by v.id")
    List<Vaga> buscarPorEmpresaSlug(@Param("slug") String slug);

    // Aula 08 · frente 4: a contagem por empresa, no banco.
    @Query("""
            select new br.edu.faculdade.vagas.Contagem(v.empresa.slug, count(v))
            from Vaga v
            group by v.empresa.slug
            order by v.empresa.slug
            """)
    List<Contagem> contarPorEmpresa();
}
