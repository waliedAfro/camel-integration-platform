package com.afro.camel.dto;

import java.util.List;

public record Declaration(
    String declarationId,
    String riskLevel,
    String status,
    List<String> items
) {}