package br.edu.faculdade.vagas;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VagaService {

    private final VagaRepository repositorio;

    public VagaService(VagaRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<VagaResposta> listar() {
        return repositorio.findAll().stream().map(VagaResposta::de).toList();
    }

    public Optional<VagaResposta> buscarPorId(Long id) {
        return repositorio.findById(id).map(VagaResposta::de);
    }

    public VagaResposta criar(VagaEntrada entrada) {
        Vaga nova = new Vaga(
                entrada.titulo(), entrada.descricao(), entrada.area(),
                entrada.senioridade(), entrada.local(),
                Boolean.TRUE.equals(entrada.aceitaIniciante()), entrada.empresaSlug());
        return VagaResposta.de(repositorio.save(nova));
    }

    @Transactional
    public Optional<VagaResposta> trocar(Long id, VagaEntrada nova) {
        return repositorio.findById(id).map(existente -> {
            existente.trocarDados(
                    nova.titulo(), nova.descricao(), nova.area(),
                    nova.senioridade(), nova.local(),
                    Boolean.TRUE.equals(nova.aceitaIniciante()), nova.empresaSlug());
            return VagaResposta.de(existente);
        });
    }

    // deleteById não avisa quando o id não existe, então perguntamos antes.
    public boolean apagar(Long id) {
        if (!repositorio.existsById(id)) {
            return false;
        }
        repositorio.deleteById(id);
        return true;
    }

    @Transactional(readOnly = true)
    public Page<VagaResposta> listar(Pageable pageable) {
        return repositorio.findAll(pageable).map(VagaResposta::de);
    }
}