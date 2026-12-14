package com.br.relatasp.service;

import com.br.relatasp.dto.MyImpact;
import com.br.relatasp.dto.MyReportItem;
import com.br.relatasp.dto.PageResponse;
import com.br.relatasp.model.Issue;
import com.br.relatasp.model.Report;
import com.br.relatasp.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MyReportsService {

    private final ReportRepository reports;
    private final ReporterHasher hasher;

    @Transactional(readOnly = true)
    public PageResponse<MyReportItem> list(UUID reporterId, int page, int size) {
        return PageResponse.of(reports.findByReporter(hasher.reporterHash(reporterId), PageRequest.of(page, size)),
                MyReportsService::item);
    }

    @Transactional(readOnly = true)
    public MyImpact impact(UUID reporterId) {
        ReportRepository.ImpactRow row = reports.impactOf(hasher.reporterHash(reporterId));
        return new MyImpact(row.getReported(), row.getFixed(), row.getPeople());
    }

    private static MyReportItem item(Report report) {
        Issue issue = report.getIssue();
        return new MyReportItem(
                report.getId(),
                issue.getId(),
                report.getCategory().getCode(),
                report.getCategory().getName(),
                issue.getStatus().name(),
                report.getCreatedAt(),
                issue.latitude(),
                issue.longitude(),
                new MyReportItem.PhotoCheck(report.getClassificationStatus().name(), report.getPredictedCategory(),
                        report.getClassifiedBy()));
    }
}
