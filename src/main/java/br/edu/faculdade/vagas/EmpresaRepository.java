package br.edu.faculdade.vagas;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {

    Optional<Empresa> findBySlug(String slug);

    @Query("""
            select e from Empresa e
            where (:nome is null or lower(e.nome) like lower(concat('%', cast(:nome as String), '%')))
            order by e.id
            """)
    List<Empresa> buscarPorNome(@Param("nome") String nome);
}
