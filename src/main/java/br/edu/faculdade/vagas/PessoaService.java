package br.edu.faculdade.vagas;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PessoaService {

    private final PessoaRepository repositorio;

    public PessoaService(PessoaRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<PessoaResposta> listar() {
        return repositorio.findAll().stream().map(PessoaResposta::de).toList();
    }

    public Optional<PessoaResposta> buscarPorId(Long id) {
        return repositorio.findById(id).map(PessoaResposta::de);
    }

    // Sem checagem de e-mail repetido aqui: o unique da coluna recusa,
    // e o TratadorDeErros transforma a recusa em 409.
    public PessoaResposta criar(PessoaEntrada entrada) {
        Pessoa nova = new Pessoa(
                entrada.nome(), entrada.email(), entrada.area(), entrada.senioridade());
        return PessoaResposta.de(repositorio.save(nova));
    }

    @Transactional
    public Optional<PessoaResposta> trocar(Long id, PessoaEntrada nova) {
        return repositorio.findById(id).map(existente -> {
            existente.trocarDados(nova.nome(), nova.email(), nova.area(), nova.senioridade());
            return PessoaResposta.de(existente);
        });
    }

    // Por enquanto so apaga a pessoa. Quando existir Candidatura, o apagar
    // passa a levar as candidaturas dela junto, numa transacao.
    public boolean apagar(Long id) {
        if (!repositorio.existsById(id)) {
            return false;
        }
        repositorio.deleteById(id);
        return true;
    }
}