package br.edu.faculdade.vagas;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BuscaService {

    private final VagaRepository repositorio;

    public BuscaService(VagaRepository repositorio) {
        this.repositorio = repositorio;
    }

    // Os filtros agora estão no where do banco: voltam só as vagas que servem.
    public List<VagaResposta> buscar(String area, String senioridade, Boolean aceitaIniciante) {
        return repositorio.buscar(area, senioridade, aceitaIniciante).stream()
                .map(VagaResposta::de)
                .toList();
    }
}