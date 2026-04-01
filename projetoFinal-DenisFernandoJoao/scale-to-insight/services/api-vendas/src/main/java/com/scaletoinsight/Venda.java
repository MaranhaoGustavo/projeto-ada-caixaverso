package com.scaletoinsight;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "vendas", schema = "raw")
public class Venda extends PanacheEntity {

    public String produto;

    public BigDecimal valor;

    public int quantidade;

    @Column(name = "criado_em")
    public LocalDateTime criadoEm;
}
