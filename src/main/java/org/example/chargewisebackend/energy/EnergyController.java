package org.example.chargewisebackend.energy;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.net.URI;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/api/energy")
public class EnergyController {
    private static final DateTimeFormatter API_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm'Z'");
    private final RestClient client;

    public EnergyController(RestClient client) { this.client = client; }

    @GetMapping("/mix")
    public MixResponse getMix(@RequestParam(required = false) LocalDate date) {
        LocalDate day = date == null ? LocalDate.now(ZoneOffset.UTC) : date;
        String from = day.atStartOfDay().atOffset(ZoneOffset.UTC).format(API_DATE);
        String to = day.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC).format(API_DATE);
        URI uri = URI.create("/generation/" + from + "/" + to);
        ApiResponse response = client.get().uri(uri)
                .retrieve().body(ApiResponse.class);
        List<Period> periods = response == null || response.data() == null ? List.of() : response.data();
        return new MixResponse(day, periods.stream().map(period -> new MixPeriod(period.from(), period.to(),
                period.generationmix(), period.generationmix() == null ? 0 : period.generationmix().stream()
                .filter(fuel -> List.of("biomass", "nuclear", "hydro", "wind", "solar").contains(fuel.fuel()))
                .mapToDouble(FuelShare::perc).sum())).toList());
    }

    @GetMapping("/best-window")
    public BestWindow getBestWindow(@RequestParam int hours) {
        if (hours < 1 || hours > 6) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "hours must be between 1 and 6");
        ForecastResponse forecast = getForecast();
        int needed = hours * 2;
        List<ForecastPeriod> periods = forecast.periods().stream()
                .filter(p -> p.intensity() != null && p.intensity().forecast() != null)
                .filter(p -> OffsetDateTime.parse(p.from()).toInstant().isAfter(java.time.Instant.now()))
                .toList();
        BestWindow best = null;
        for (int i = 0; i + needed <= periods.size(); i++) {
            List<ForecastPeriod> window = periods.subList(i, i + needed);
            boolean contiguous = true;
            for (int j = 1; j < window.size(); j++) {
                if (!window.get(j - 1).to().equals(window.get(j).from())) { contiguous = false; break; }
            }
            if (!contiguous) continue;
            double average = window.stream().mapToDouble(p -> p.intensity().forecast()).average().orElse(0);
            if (best == null || average < best.averageCarbonIntensity()) {
                best = new BestWindow(hours, window.getFirst().from(), window.getLast().to(), average);
            }
        }
        if (best == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No forecast window is available.");
        return best;
    }

    @GetMapping("/forecast")
    public ForecastResponse getForecast() {
        String from = java.time.OffsetDateTime.now(ZoneOffset.UTC).withSecond(0).withNano(0)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm'Z'"));
        URI uri = URI.create("/intensity/" + from + "/fw48h");
        ForecastApiResponse response = client.get().uri(uri).retrieve().body(ForecastApiResponse.class);
        List<ForecastPeriod> periods = response == null || response.data() == null ? List.of() : response.data();
        return new ForecastResponse("forecasted-carbon-intensity", "gCO2/kWh", periods);
    }

    public record MixResponse(LocalDate date, List<MixPeriod> periods) {}
    public record MixPeriod(String from, String to, List<FuelShare> generationmix, double cleanEnergyPercent) {}
    public record FuelShare(String fuel, double perc) {}
    public record ApiResponse(List<Period> data) {}
    public record Period(String from, String to, List<FuelShare> generationmix) {}
    public record BestWindow(int hours, String from, String to, double averageCarbonIntensity) {}
    public record ForecastResponse(String metric, String unit, List<ForecastPeriod> periods) {}
    public record ForecastApiResponse(List<ForecastPeriod> data) {}
    public record ForecastPeriod(String from, String to, Intensity intensity) {}
    public record Intensity(Double forecast, Double actual, String index) {}
}
