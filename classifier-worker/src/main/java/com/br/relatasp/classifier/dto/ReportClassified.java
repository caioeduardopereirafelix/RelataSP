package com.br.relatasp.classifier.dto;

public record ReportClassified(Long reportId, String predictedCategory, double confidence, String modelVersion,
                               String source) {
}
