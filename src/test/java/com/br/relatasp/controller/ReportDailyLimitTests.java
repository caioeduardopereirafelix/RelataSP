package com.br.relatasp.controller;

import com.br.relatasp.TestPhotos;
import com.br.relatasp.TestReporters;
import com.br.relatasp.TestcontainersConfiguration;
import com.br.relatasp.dto.ReportResponse;
import com.br.relatasp.service.CitizenAccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ReportDailyLimitTests {

    static final double LON = -45.10;

    @Autowired MockMvcTester mvc;
    @Autowired JsonMapper json;
    @Autowired JdbcTemplate jdbc;
    @Autowired CitizenAccountService citizens;

    @Test
    void fourthReportOfTheDayIsRefused() {
        String person = TestReporters.bearer(citizens);
        for (int i = 0; i < 3; i++) {
            assertThat(send(person, -21.10 - i * 0.01)).hasStatus(HttpStatus.CREATED);
        }

        MvcTestResult refused = send(person, -21.20);

        assertThat(refused).hasStatus(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(refused).headers().containsHeader(HttpHeaders.RETRY_AFTER);
        assertThat(refused).bodyJson().extractingPath("$.detail").asString()
                .contains("3 relatos hoje");
        assertThat(refused).bodyJson().extractingPath("$.dailyLimit").isEqualTo(3);
    }

    @Test
    void limitIsPerPerson() {
        String first = TestReporters.bearer(citizens);
        for (int i = 0; i < 3; i++) {
            assertThat(send(first, -21.30 - i * 0.01)).hasStatus(HttpStatus.CREATED);
        }

        assertThat(send(TestReporters.bearer(citizens), -21.40)).hasStatus(HttpStatus.CREATED);
    }

    @Test
    void reportsFromYesterdayDoNotCount() throws Exception {
        String person = TestReporters.bearer(citizens);
        Long last = null;
        for (int i = 0; i < 3; i++) {
            MvcTestResult created = send(person, -21.50 - i * 0.01);
            assertThat(created).hasStatus(HttpStatus.CREATED);
            last = json.readValue(created.getResponse().getContentAsByteArray(), ReportResponse.class).reportId();
        }
        jdbc.update("""
                UPDATE report SET created_at = created_at - interval '1 day'
                WHERE reporter_hash = (SELECT reporter_hash FROM report WHERE id = ?)
                """, last);

        assertThat(send(person, -21.60)).hasStatus(HttpStatus.CREATED);
    }

    private MvcTestResult send(String authorization, double latitude) {
        return mvc.post().uri("/api/v1/reports").multipart()
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .file("photo", TestPhotos.jpeg())
                .param("category", "TRASH")
                .param("latitude", String.valueOf(latitude))
                .param("longitude", String.valueOf(LON))
                .exchange();
    }
}
