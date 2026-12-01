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

    // Quem conta é o banco: cinco consultas pequenas, e nenhuma vaga atravessa
    // a rede. LinkedHashMap: as chaves saem sempre na ordem em que foram escritas.
    public Map<String, Object> resumo() {
        Map<String, Object> resumo = new LinkedHashMap<>();
        resumo.put("totalDeVagas", vagas.count());
        resumo.put("aceitamIniciante", vagas.countByAceitaIniciante(true));
        resumo.put("porArea", comoMapa(vagas.contarPorArea()));
        resumo.put("porSenioridade", comoMapa(vagas.contarPorSenioridade()));
        resumo.put("porEmpresa", comoMapa(vagas.contarPorEmpresa()));
        return resumo;
    }

    private Map<String, Long> comoMapa(List<Contagem> contagens) {
        Map<String, Long> mapa = new LinkedHashMap<>();
        contagens.forEach(c -> mapa.put(c.chave(), c.total()));
        return mapa;
    }
}
