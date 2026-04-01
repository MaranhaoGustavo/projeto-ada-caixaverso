package com.scaletoinsight;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Path("/relatorios")
@Produces(MediaType.APPLICATION_JSON)
public class RelatorioResource {

    @Inject
    EntityManager em;

    @GET
    @Path("/relatorio/vendas")
    public List<Map<String, Object>> relatorioVendas() {
        String sql = """
                SELECT p.nome, t.data, f.total_vendas, f.receita_total
                FROM datamart_vendas.fato_vendas f
                JOIN datamart_vendas.dim_produto p ON p.id = f.id_produto
                JOIN datamart_vendas.dim_tempo t ON t.id = f.id_tempo
                ORDER BY t.data DESC
                """;
        @SuppressWarnings("unchecked")
        List<Object[]> results = em.createNativeQuery(sql).getResultList();

        List<Map<String, Object>> resultado = new ArrayList<>();
        for (Object[] result : results) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("produto", result[0]);
            item.put("data", result[1].toString());
            item.put("totalVendas", result[2]);
            item.put("receitaTotal", result[3]);
            resultado.add(item);
        }
        return resultado;
    }
}