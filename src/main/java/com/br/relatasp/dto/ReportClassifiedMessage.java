package com.br.relatasp.dto;

public record ReportClassifiedMessage(Long reportId, String predictedCategory, Double confidence,
                                      String modelVersion, String source) {
}
