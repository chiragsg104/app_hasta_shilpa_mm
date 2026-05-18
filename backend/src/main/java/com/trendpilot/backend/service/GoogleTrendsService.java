package com.trendpilot.backend.service;

import com.trendpilot.backend.model.GoogleDailyTrend;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

@Service
public class GoogleTrendsService {
    private static final Pattern ITEM_BLOCK = Pattern.compile("<item>([\\s\\S]*?)</item>", Pattern.CASE_INSENSITIVE);
    private static final Pattern TITLE_TAG = Pattern.compile("<title><!\\[CDATA\\[([^\\]]*)\\]\\]></title>|<title>([^<]*)</title>", Pattern.CASE_INSENSITIVE);
    private static final Pattern LINK_TAG = Pattern.compile("<link>([^<]*)</link>", Pattern.CASE_INSENSITIVE);
    private static final Pattern PUB_TAG = Pattern.compile("<pubDate>([^<]*)</pubDate>", Pattern.CASE_INSENSITIVE);

    private static final List<GoogleDailyTrend> FALLBACK_IN = List.of(
            new GoogleDailyTrend("handmade bamboo organizers", "", "", false),
            new GoogleDailyTrend("cane accent chairs modern cafe", "", "", false),
            new GoogleDailyTrend("natural fiber lamps home decor", "", "", false),
            new GoogleDailyTrend("eco-friendly wooden shelves", "", "", false),
            new GoogleDailyTrend("woven baskets gifts India", "", "", false),
            new GoogleDailyTrend("DIY bamboo laptop riser", "", "", false),
            new GoogleDailyTrend("sustainable furniture small apartments", "", "", false),
            new GoogleDailyTrend("artisan marketplace handmade gifts", "", "", false)
    );

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private volatile List<GoogleDailyTrend> cache = List.of();
    private volatile Instant cacheExpiry = Instant.EPOCH;

    public List<GoogleDailyTrend> dailyTrends(String geo) {
        String safeGeo = geo == null || geo.isBlank() ? "IN" : geo.trim().toUpperCase(Locale.ROOT);
        if (Instant.now().isBefore(cacheExpiry) && !cache.isEmpty()) {
            return cache;
        }

        String url = "https://trends.google.com/trends/trendingsearches/daily/rss?geo=" + safeGeo;
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .header("User-Agent", "HastaShilpaTrendBot/1.0")
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                List<GoogleDailyTrend> parsed = parseRss(response.body());
                if (!parsed.isEmpty()) {
                    cache = parsed;
                    cacheExpiry = Instant.now().plusSeconds(1800);
                    return parsed;
                }
            }
        } catch (Exception ignored) {
            // fall through to static snapshot
        }

        cache = FALLBACK_IN;
        cacheExpiry = Instant.now().plusSeconds(600);
        return cache;
    }

    private List<GoogleDailyTrend> parseRss(String xml) {
        Set<String> seen = new LinkedHashSet<>();
        List<GoogleDailyTrend> out = new ArrayList<>();
        Matcher itemMatcher = ITEM_BLOCK.matcher(xml);
        while (itemMatcher.find()) {
            String block = itemMatcher.group(1);
            String title = firstTitle(block);
            if (title == null || title.isBlank()) {
                continue;
            }
            if ("daily search trends".equalsIgnoreCase(title.trim())) {
                continue;
            }
            String norm = title.toLowerCase(Locale.ROOT).trim();
            if (!seen.add(norm)) {
                continue;
            }
            String link = firstMatch(LINK_TAG, block);
            String pub = firstMatch(PUB_TAG, block);
            out.add(new GoogleDailyTrend(title.trim(), pub != null ? pub : "", link != null ? link : "", true));
            if (out.size() >= 12) {
                break;
            }
        }
        return out;
    }

    private static String firstTitle(String block) {
        Matcher m = TITLE_TAG.matcher(block);
        if (m.find()) {
            String a = m.group(1);
            String b = m.group(2);
            if (a != null && !a.isBlank()) {
                return stripEntities(a);
            }
            if (b != null && !b.isBlank()) {
                return stripEntities(b);
            }
        }
        return null;
    }

    private static String firstMatch(Pattern p, String block) {
        Matcher m = p.matcher(block);
        return m.find() ? stripEntities(m.group(1).trim()) : null;
    }

    private static String stripEntities(String s) {
        return s.replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"");
    }
}
