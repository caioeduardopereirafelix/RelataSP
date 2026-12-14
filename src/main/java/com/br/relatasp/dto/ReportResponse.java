package com.br.relatasp.dto;

import com.br.relatasp.service.ReportService;


public record ReportResponse(Long reportId, Long issueId, boolean newIssue, int issueReportCount,
                             String issueStatus) {

    public static ReportResponse from(ReportService.ReportResult result) {
        return new ReportResponse(result.reportId(), result.issueId(), result.newIssue(),
                result.issueReportCount(), result.issueStatus());
    }
}
