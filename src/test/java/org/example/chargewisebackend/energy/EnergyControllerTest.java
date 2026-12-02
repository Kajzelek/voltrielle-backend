package org.example.chargewisebackend.energy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

class EnergyControllerTest {
    private static final String BASE_URL = "https://neso.test";

    @Test
    void calculatesCleanEnergyShareFromRenewablesAndNuclear() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        String body = """
                {"data":[{"from":"2025-01-02T00:00Z","to":"2025-01-02T00:30Z","generationmix":[
                  {"fuel":"biomass","perc":4.5},{"fuel":"coal","perc":0.0},{"fuel":"imports","perc":3.0},
                  {"fuel":"gas","perc":10.0},{"fuel":"nuclear","perc":11.0},{"fuel":"hydro","perc":1.5},
                  {"fuel":"solar","perc":2.0},{"fuel":"wind","perc":58.0}]}]}
                """;
        server.expect(requestTo(BASE_URL + "/generation/2025-01-02T00:00Z/2025-01-03T00:00Z"))
                .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));
        EnergyController controller = new EnergyController(builder.build());

        EnergyController.MixResponse result = controller.getMix(LocalDate.of(2025, 1, 2));

        assertEquals(1, result.periods().size());
        assertEquals(77.0, result.periods().getFirst().cleanEnergyPercent(), 0.001);
        server.verify();
    }

    @Test
    void returnsEmptyMixWhenProviderHasNoPeriods() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo(BASE_URL + "/generation/2025-01-02T00:00Z/2025-01-03T00:00Z"))
                .andRespond(withSuccess("{\"data\":[]}", MediaType.APPLICATION_JSON));
        EnergyController controller = new EnergyController(builder.build());

        EnergyController.MixResponse result = controller.getMix(LocalDate.of(2025, 1, 2));

        assertEquals(List.of(), result.periods());
        server.verify();
    }

    @Test
    void selectsLowestContiguousWindowForRequestedDuration() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        Instant start = OffsetDateTime.now(ZoneOffset.UTC).withSecond(0).withNano(0).plusMinutes(60).toInstant();
        double[] forecasts = {300, 300, 100, 200, 250, 250};
        List<String> periods = new ArrayList<>();
        for (int i = 0; i < forecasts.length; i++) {
            Instant from = start.plusSeconds(i * 30L * 60);
            Instant to = from.plusSeconds(30L * 60);
            periods.add("{\"from\":\"" + DateTimeFormatter.ISO_INSTANT.format(from)
                    + "\",\"to\":\"" + DateTimeFormatter.ISO_INSTANT.format(to)
                    + "\",\"intensity\":{\"forecast\":" + forecasts[i] + "}}");
        }
        String body = "{\"data\":[" + String.join(",", periods) + "]}";
        server.expect(requestTo(org.hamcrest.Matchers.hasToString(org.hamcrest.Matchers.containsString(BASE_URL + "/intensity/"))))
                .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));
        EnergyController controller = new EnergyController(builder.build());

        EnergyController.BestWindow result = controller.getBestWindow(1);

        assertEquals(1, result.hours());
        assertEquals(DateTimeFormatter.ISO_INSTANT.format(start.plusSeconds(60L * 60)), result.from());
        assertEquals(DateTimeFormatter.ISO_INSTANT.format(start.plusSeconds(120L * 60)), result.to());
        assertEquals(150.0, result.averageCarbonIntensity(), 0.001);
        server.verify();
    }

    @Test
    void rejectsDurationsOutsideOneToSixHoursWithoutCallingProvider() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        EnergyController controller = new EnergyController(builder.build());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> controller.getBestWindow(7));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        server.verify();
    }

    @Test
    void returnsNotFoundWhenForecastDoesNotContainACompleteWindow() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        Instant from = OffsetDateTime.now(ZoneOffset.UTC).plusHours(1).toInstant();
        String body = "{\"data\":[{\"from\":\"" + DateTimeFormatter.ISO_INSTANT.format(from)
                + "\",\"to\":\"" + DateTimeFormatter.ISO_INSTANT.format(from.plusSeconds(30L * 60))
                + "\",\"intensity\":{\"forecast\":120}}]}";
        server.expect(requestTo(org.hamcrest.Matchers.hasToString(org.hamcrest.Matchers.containsString(BASE_URL + "/intensity/"))))
                .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));
        EnergyController controller = new EnergyController(builder.build());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> controller.getBestWindow(1));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        server.verify();
    }
}
