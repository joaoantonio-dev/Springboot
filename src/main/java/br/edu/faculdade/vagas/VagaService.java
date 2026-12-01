package br.edu.faculdade.vagas;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class VagaService {

    private final VagaRepository repositorio;
    private final EmpresaRepository empresas;

    public VagaService(VagaRepository repositorio, EmpresaRepository empresas) {
        this.repositorio = repositorio;
        this.empresas = empresas;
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
                Boolean.TRUE.equals(entrada.aceitaIniciante()), empresaDo(entrada.empresaSlug()));
        return VagaResposta.de(repositorio.save(nova));
    }

    // @Transactional: buscar, trocar e montar a resposta acontecem na mesma
    // sessão. Sem ele, com o open-in-view desligado, ler a empresa depois de
    // gravar daria LazyInitializationException.
    @Transactional
    public Optional<VagaResposta> trocar(Long id, VagaEntrada nova) {
        return repositorio.findById(id).map(existente -> {
            existente.trocarDados(
                    nova.titulo(), nova.descricao(), nova.area(),
                    nova.senioridade(), nova.local(),
                    Boolean.TRUE.equals(nova.aceitaIniciante()), empresaDo(nova.empresaSlug()));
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

    // O contrato não mudou: o cliente continua mandando o slug. Quem o troca
    // pela empresa de verdade é o service. Slug que não existe é erro de quem
    // chamou (400), e não 500 vindo da chave estrangeira.
    private Empresa empresaDo(String slug) {
        return empresas.findBySlug(slug)
                .orElseThrow(() -> new CampoInvalido("empresaSlug", "não existe empresa com o slug " + slug));
    }
}
