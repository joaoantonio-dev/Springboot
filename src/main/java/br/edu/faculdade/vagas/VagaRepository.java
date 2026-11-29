package br.edu.faculdade.vagas;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VagaRepository extends JpaRepository<Vaga, Long> {
    // Busca no banco: cada filtro opcional vira "(:x is null or ...)".
    // O cast é necessário no PostgreSQL: sem ele, um filtro que não veio
    // chega como bytes, e lower(bytes) não existe (dá erro 500).
    @Query("""
            select v from Vaga v
            where (:area is null or lower(v.area) = lower(cast(:area as String)))
              and (:senioridade is null or lower(v.senioridade) = lower(cast(:senioridade as String)))
              and (:aceitaIniciante is null or v.aceitaIniciante = :aceitaIniciante)
            order by v.id
            """)
    List<Vaga> buscar(@Param("area") String area,
                      @Param("senioridade") String senioridade,
                      @Param("aceitaIniciante") Boolean aceitaIniciante);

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

    @Query("select count(v) from Vaga v where v.empresaSlug = :slug")
    long contarPorEmpresaSlug(@Param("slug") String slug);

    @Query("select v from Vaga v where v.empresaSlug = :slug order by v.id")
    List<Vaga> buscarPorEmpresaSlug(@Param("slug") String slug);
}