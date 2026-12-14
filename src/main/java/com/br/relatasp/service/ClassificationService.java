package com.br.relatasp.service;

import com.br.relatasp.config.ClassificationProperties;
import com.br.relatasp.exception.ResourceNotFoundException;
import com.br.relatasp.model.ClassificationStatus;
import com.br.relatasp.model.Report;
import com.br.relatasp.repository.ReportRepository;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class ClassificationService {

    private final ReportRepository reports;
    private final ClassificationProperties properties;
    private final MeterRegistry meters;

    @Transactional
    public ClassificationStatus apply(Long reportId, String predictedCategory, double confidence) {
        return apply(reportId, predictedCategory, confidence, null);
    }

    @Transactional
    public ClassificationStatus apply(Long reportId, String predictedCategory, double confidence, String source) {
        Report report = reports.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Relato", reportId));
        if (report.getClassificationStatus() != ClassificationStatus.PENDING) {
            return null;
        }
        report.applyClassification(predictedCategory,
                BigDecimal.valueOf(confidence).setScale(3, RoundingMode.HALF_UP), properties.minConfidence(), source);
        meters.counter("relatasp.reports.classified", "status", report.getClassificationStatus().name()).increment();
        return report.getClassificationStatus();
    }
}
