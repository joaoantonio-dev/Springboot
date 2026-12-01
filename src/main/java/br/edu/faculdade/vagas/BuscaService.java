package br.edu.faculdade.vagas;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BuscaService {

    private final VagaRepository repositorio;

    public BuscaService(VagaRepository repositorio) {
        this.repositorio = repositorio;
    }

    // Os cinco filtros estão no where do banco: volta só o que sai na resposta.
    public List<VagaResposta> buscar(String area, String senioridade, Boolean aceitaIniciante,
                                     String empresa, String tecnologia) {
        return repositorio.buscar(area, senioridade, aceitaIniciante, empresa, tecnologia).stream()
                .map(VagaResposta::de)
                .toList();
    }
}
