package com.scaletoinsight;

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;

@ApplicationScoped
public class EtlJob {

    private static final Logger log = LoggerFactory.getLogger(EtlJob.class);

    @Inject
    DataSource dataSource;

    void executar(@Observes StartupEvent ev) {
        log.info("Iniciando carga do Data Mart...");

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {

            // 1. Popula dimensão de produtos
            stmt.execute(
                "INSERT INTO datamart_vendas.dim_produto (nome) " +
                "SELECT DISTINCT produto FROM raw.vendas " +
                "ON CONFLICT (nome) DO NOTHING"
            );

            // 2. Popula dimensão de tempo
            stmt.execute(
                "INSERT INTO datamart_vendas.dim_tempo (data, ano, mes, dia) " +
                "SELECT DISTINCT " +
                "  DATE(criado_em), " +
                "  EXTRACT(YEAR  FROM criado_em)::int, " +
                "  EXTRACT(MONTH FROM criado_em)::int, " +
                "  EXTRACT(DAY   FROM criado_em)::int " +
                "FROM raw.vendas " +
                "ON CONFLICT (data) DO NOTHING"
            );

            // 3. Recarrega a tabela fato com dados agregados
            stmt.execute("DELETE FROM datamart_vendas.fato_vendas");

            stmt.execute(
                "INSERT INTO datamart_vendas.fato_vendas (id_produto, id_tempo, total_vendas, receita_total) " +
                "SELECT " +
                "  p.id, " +
                "  t.id, " +
                "  SUM(v.quantidade), " +
                "  SUM(v.valor * v.quantidade) " +
                "FROM raw.vendas v " +
                "JOIN datamart_vendas.dim_produto p ON p.nome = v.produto " +
                "JOIN datamart_vendas.dim_tempo   t ON t.data = DATE(v.criado_em) " +
                "GROUP BY p.id, t.id"
            );

            log.info("Carga concluída com sucesso.");

        } catch (Exception e) {
            log.error("Erro durante a carga do Data Mart", e);
            Quarkus.asyncExit(1);
            return;
        }

        Quarkus.asyncExit(0);
    }
}
