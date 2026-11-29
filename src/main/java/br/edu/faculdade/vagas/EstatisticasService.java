package br.edu.faculdade.vagas;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class EstatisticasService {

    private final VagaRepository vagas;

    public EstatisticasService(VagaRepository vagas) {
        this.vagas = vagas;
    }

    // LinkedHashMap: as chaves saem sempre na ordem em que foram escritas.
    public Map<String, Object> resumo() {
        Map<String, Object> resumo = new LinkedHashMap<>();
        resumo.put("totalDeVagas", vagas.count());
        resumo.put("aceitamIniciante", vagas.countByAceitaIniciante(true));
        resumo.put("porArea", comoMapa(vagas.contarPorArea()));
        resumo.put("porSenioridade", comoMapa(vagas.contarPorSenioridade()));
        return resumo;
    }

    private Map<String, Long> comoMapa(List<Contagem> contagens) {
        Map<String, Long> mapa = new LinkedHashMap<>();
        contagens.forEach(c -> mapa.put(c.chave(), c.total()));
        return mapa;
    }
}