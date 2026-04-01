package com.scaletoinsight;

import java.math.BigDecimal;

public record VendaRequest(String produto, BigDecimal valor, int quantidade) {}
