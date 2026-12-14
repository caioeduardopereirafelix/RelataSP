package com.br.relatasp.classifier.dto;

public record ClassifyResponse(String label, double confidence, String modelVersion, String source) {
}
