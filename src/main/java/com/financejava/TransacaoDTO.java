package com.financejava;

import java.math.BigDecimal;

public record TransacaoDTO(

    int id,
    String descricao,
    BigDecimal valor,
    String tipo

) {}