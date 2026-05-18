package com.trendpilot.backend.service;

import com.trendpilot.backend.entity.TrendEntity;
import com.trendpilot.backend.model.CreateTrendRequest;
import com.trendpilot.backend.model.Trend;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class TrendService {
    private final com.trendpilot.backend.repository.TrendRepository repository;

    public TrendService(com.trendpilot.backend.repository.TrendRepository repository) {
        this.repository = repository;
    }

    public List<Trend> getTopTrends() {
        return repository.findAllByOrderByMomentumDesc().stream()
                .map(this::toModel)
                .toList();
    }

    public Trend createTrend(CreateTrendRequest request) {
        TrendEntity entity = new TrendEntity(
                uniqueSlug(request.title()),
                request.title().trim(),
                request.category().trim(),
                request.summary().trim(),
                request.momentum(),
                request.timeframe().trim(),
                request.opportunity().trim()
        );
        return toModel(repository.save(entity));
    }

    public void deleteTrend(String id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Trend not found: " + id);
        }
        repository.deleteById(id);
    }

    public List<Trend> matchTrends(String text, List<String> interests) {
        String haystack = ((text == null ? "" : text) + " " + String.join(" ", interests == null ? List.of() : interests)).toLowerCase();

        List<Trend> matches = getTopTrends().stream()
                .filter(trend -> haystack.contains(trend.category().toLowerCase())
                        || haystack.contains(firstWord(trend.title()).toLowerCase())
                        || trend.summary().toLowerCase().contains(anyKnownTerm(haystack)))
                .limit(3)
                .toList();

        return matches.isEmpty() ? getTopTrends().stream().limit(3).toList() : matches;
    }

    private Trend toModel(TrendEntity entity) {
        return new Trend(
                entity.getId(),
                entity.getTitle(),
                entity.getCategory(),
                entity.getSummary(),
                entity.getMomentum(),
                entity.getTimeframe(),
                entity.getOpportunity()
        );
    }

    private String uniqueSlug(String title) {
        String base = title.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        if (base.isBlank()) {
            base = "trend";
        }

        String candidate = base;
        int suffix = 2;
        while (repository.existsById(candidate)) {
            candidate = base + "-" + suffix;
            suffix++;
        }
        return candidate;
    }

    private String firstWord(String value) {
        return value.split("\\s+")[0];
    }

    private String anyKnownTerm(String value) {
        if (value.contains("craft") || value.contains("handmade")) {
            return "handmade";
        }
        if (value.contains("search") || value.contains("content")) {
            return "search";
        }
        if (value.contains("commerce") || value.contains("shop")) {
            return "commerce";
        }
        if (value.contains("ai") || value.contains("assistant")) {
            return "assistant";
        }
        return value;
    }
}
