package task4;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TagFrequencyAnalyzer {
    private static final Pattern COMMENT_PATTERN = Pattern.compile("<!--.*?-->", Pattern.DOTALL);
    private static final Pattern TAG_PATTERN = Pattern.compile("<([a-zA-Z][a-zA-Z0-9]*)\\b");

    private final HttpClient client;

    public TagFrequencyAnalyzer() {
        this.client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public Map<String, Integer> analyzeUrl(String rawUrl) throws IOException, InterruptedException {
        URI uri = URI.create(rawUrl);
        String scheme = uri.getScheme();
        if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
            throw new IllegalArgumentException("URL must start with http:// or https://");
        }

        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(15))
                .header("User-Agent", "Mozilla/5.0")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) {
            throw new IOException("HTTP status " + response.statusCode());
        }

        return countTags(response.body());
    }

    public Map<String, Integer> countTags(String html) {
        String cleaned = COMMENT_PATTERN.matcher(html).replaceAll("");
        Map<String, Integer> counts = new HashMap<>();
        Matcher matcher = TAG_PATTERN.matcher(cleaned);

        while (matcher.find()) {
            String tag = matcher.group(1).toLowerCase(Locale.ROOT);
            counts.merge(tag, 1, Integer::sum);
        }

        return counts;
    }

    public Map<String, Integer> sortByTagName(Map<String, Integer> counts) {
        return new TreeMap<>(counts);
    }

    public Map<String, Integer> sortByFrequency(Map<String, Integer> counts) {
        var entries = new ArrayList<>(counts.entrySet());
        entries.sort((a, b) -> {
            int cmp = Integer.compare(a.getValue(), b.getValue());
            return cmp != 0 ? cmp : a.getKey().compareTo(b.getKey());
        });

        Map<String, Integer> sorted = new LinkedHashMap<>();
        for (var entry : entries) {
            sorted.put(entry.getKey(), entry.getValue());
        }
        return sorted;
    }
}