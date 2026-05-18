package com.trendpilot.backend.controller;

import com.trendpilot.backend.model.AssistantRequest;
import com.trendpilot.backend.model.AssistantResponse;
import com.trendpilot.backend.model.CreateTrendRequest;
import com.trendpilot.backend.model.GoogleDailyTrend;
import com.trendpilot.backend.model.Trend;
import com.trendpilot.backend.model.TrendsResponse;
import com.trendpilot.backend.service.AiAssistantService;
import com.trendpilot.backend.service.GoogleTrendsService;
import com.trendpilot.backend.service.TrendService;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TrendController {
    private final TrendService trendService;
    private final AiAssistantService assistantService;
    private final GoogleTrendsService googleTrendsService;

    public TrendController(
            TrendService trendService,
            AiAssistantService assistantService,
            GoogleTrendsService googleTrendsService
    ) {
        this.trendService = trendService;
        this.assistantService = assistantService;
        this.googleTrendsService = googleTrendsService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "service", "hasta-shilpa-backend");
    }

    @GetMapping("/trends")
    public TrendsResponse trends() {
        return new TrendsResponse(trendService.getTopTrends(), Instant.now());
    }

    @GetMapping("/trends/google-daily")
    public List<GoogleDailyTrend> googleDailyTrends(@RequestParam(required = false, defaultValue = "IN") String geo) {
        return googleTrendsService.dailyTrends(geo);
    }

    @PostMapping("/trends")
    @ResponseStatus(HttpStatus.CREATED)
    public Trend createTrend(@Valid @RequestBody CreateTrendRequest request) {
        return trendService.createTrend(request);
    }

    @DeleteMapping("/trends/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTrend(@PathVariable String id) {
        trendService.deleteTrend(id);
    }

    @PostMapping("/assistant")
    public AssistantResponse assistant(@Valid @RequestBody AssistantRequest request) {
        return assistantService.answer(request);
    }

}
