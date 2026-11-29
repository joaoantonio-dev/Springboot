package br.edu.faculdade.vagas;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EmpresaService {

    private final EmpresaRepository repositorio;
    private final VagaRepository vagaRepositorio;

    public EmpresaService(EmpresaRepository repositorio, VagaRepository vagaRepositorio) {
        this.repositorio = repositorio;
        this.vagaRepositorio = vagaRepositorio;
    }

    @Transactional(readOnly = true)
    public List<EmpresaResposta> listar(String nome) {
        String filtro = (nome == null || nome.isBlank()) ? null : nome.trim();
        return repositorio.buscarPorNome(filtro).stream()
                .map(EmpresaResposta::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<EmpresaResposta> buscarPorSlug(String slug) {
        return repositorio.findBySlug(slug).map(EmpresaResposta::de);
    }

    @Transactional
    public EmpresaResposta criar(EmpresaEntrada entrada) {
        String slugNormalizado = entrada.slug().trim();
        if (repositorio.findBySlug(slugNormalizado).isPresent()) {
            throw new RecursoJaExiste("Empresa '" + slugNormalizado + "' já existe.");
        }

        Empresa nova = new Empresa(
                entrada.nome().trim(),
                slugNormalizado,
                entrada.site(),
                entrada.descricao()
        );
        return EmpresaResposta.de(repositorio.save(nova));
    }

    @Transactional
    public ResultadoExclusao apagar(String slug) {
        Optional<Empresa> encontrada = repositorio.findBySlug(slug);
        if (encontrada.isEmpty()) {
            return ResultadoExclusao.NAO_ENCONTRADA;
        }

        if (vagaRepositorio.contarPorEmpresaSlug(slug) > 0) {
            throw new EmpresaEmUso("Não é possível apagar a empresa '" + slug + "' porque ela possui vagas.");
        }

        repositorio.delete(encontrada.get());
        return ResultadoExclusao.APAGADA;
    }

    @Transactional(readOnly = true)
    public Optional<List<VagaResposta>> listarVagasDaEmpresa(String slug) {
        if (repositorio.findBySlug(slug).isEmpty()) {
            return Optional.empty();
        }
        List<VagaResposta> vagas = vagaRepositorio.buscarPorEmpresaSlug(slug).stream()
                .map(VagaResposta::de)
                .toList();
        return Optional.of(vagas);
    }

    public enum ResultadoExclusao {
        APAGADA,
        NAO_ENCONTRADA
    }
}
