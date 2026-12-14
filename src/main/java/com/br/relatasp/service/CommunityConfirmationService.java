package com.br.relatasp.service;

import com.br.relatasp.config.CommunityProperties;
import com.br.relatasp.dto.ConfirmationSummary;
import com.br.relatasp.exception.IssueClosedException;
import com.br.relatasp.exception.ResourceNotFoundException;
import com.br.relatasp.model.Issue;
import com.br.relatasp.model.IssueConfirmation;
import com.br.relatasp.repository.IssueConfirmationRepository;
import com.br.relatasp.repository.IssueRepository;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@EnableConfigurationProperties(CommunityProperties.class)
public class CommunityConfirmationService {

    private final IssueRepository issues;
    private final IssueConfirmationRepository confirmations;
    private final ReporterHasher hasher;
    private final PriorityService priority;
    private final CommunityProperties properties;
    private final MeterRegistry meters;
    private final Clock clock;

    @Transactional
    public ConfirmationSummary confirm(UUID reporterId, Long issueId, boolean stillThere) {
        Issue issue = issues.findForUpdate(issueId).orElseThrow(() -> new ResourceNotFoundException("Chamado", issueId));
        if (!issue.isOpen()) {
            throw new IssueClosedException(issueId);
        }
        Instant now = Instant.now(clock).truncatedTo(ChronoUnit.MICROS);
        String reporterHash = hasher.reporterHash(reporterId);
        confirmations.findByIssueIdAndReporterHash(issueId, reporterHash).ifPresentOrElse(
                existing -> existing.change(stillThere, now),
                () -> confirmations.save(IssueConfirmation.of(issueId, reporterHash, stillThere, now)));
        confirmations.flush();
        meters.counter("relatasp.community.confirmations", "vote", stillThere ? "still_there" : "fixed").increment();
        priority.recalculate(issueId);

        long fixed = confirmations.countByIssueIdAndStillThere(issueId, false);
        long stillThereCount = confirmations.countByIssueIdAndStillThere(issueId, true);
        if (fixed >= properties.fixedConfirmations() && fixed > stillThereCount) {
            issue.resolveByCommunity(now);
            meters.counter("relatasp.issues.resolved.by.community").increment();
            log.info("Chamado {} encerrado pela comunidade ({} confirmações de conserto)", issueId, fixed);
        }
        return summary(issue, stillThereCount, fixed);
    }

    @Transactional(readOnly = true)
    public ConfirmationSummary summary(Issue issue) {
        return summary(issue, confirmations.countByIssueIdAndStillThere(issue.getId(), true),
                confirmations.countByIssueIdAndStillThere(issue.getId(), false));
    }

    private ConfirmationSummary summary(Issue issue, long stillThere, long fixed) {
        return new ConfirmationSummary(stillThere, fixed, properties.fixedConfirmations(),
                confirmations.lastStillThere(issue.getId()).orElse(null), !issue.isOpen());
    }
}
