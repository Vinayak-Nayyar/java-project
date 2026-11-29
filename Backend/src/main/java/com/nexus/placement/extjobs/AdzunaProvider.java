package com.nexus.placement.extjobs;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Adzuna job search for India. Free tier, but it needs a free app id and key from
 * https://developer.adzuna.com (no card). Disabled until ADZUNA_APP_ID and ADZUNA_APP_KEY
 * are set as environment variables. Keys are never stored in code.
 */
@Component
public class AdzunaProvider implements ExternalJobProvider {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String[] QUERIES = {"software developer", "data analyst", "machine learning", "java developer", "intern"};

    @Override public String name() { return "adzuna"; }
    @Override public String displayName() { return "Adzuna"; }

    @Override
    public boolean isEnabled() {
        String id = System.getenv("ADZUNA_APP_ID");
        String key = System.getenv("ADZUNA_APP_KEY");
        return id != null && !id.isBlank() && key != null && !key.isBlank();
    }

    @Override
    public List<ExternalJob> fetch() throws Exception {
        String id = System.getenv("ADZUNA_APP_ID").trim();
        String key = System.getenv("ADZUNA_APP_KEY").trim();
        List<ExternalJob> all = new ArrayList<>();
        for (String q : QUERIES) {
            String url = "https://api.adzuna.com/v1/api/jobs/in/search/1?app_id=" + URLEncoder.encode(id, StandardCharsets.UTF_8)
                    + "&app_key=" + URLEncoder.encode(key, StandardCharsets.UTF_8)
                    + "&results_per_page=30&sort_by=date&what=" + URLEncoder.encode(q, StandardCharsets.UTF_8);
            HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(30))
                    .header("Accept", "application/json").GET().build();
            HttpResponse<String> res = HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) throw new IllegalStateException("Adzuna returned HTTP " + res.statusCode());
            all.addAll(parse(MAPPER.readTree(res.body())));
        }
        return all;
    }

    static List<ExternalJob> parse(JsonNode root) {
        List<ExternalJob> out = new ArrayList<>();
        for (JsonNode j : root.path("results")) {
            String id = j.path("id").asText("");
            String title = TextUtil.clip(j.path("title").asText(""), 255);
            String url = j.path("redirect_url").asText("");
            if (id.isBlank() || title == null || title.isBlank() || !TextUtil.isHttpUrl(url)) continue;
            LocalDateTime published = null;
            try {
                published = OffsetDateTime.parse(j.path("created").asText("")).toLocalDateTime();
            } catch (Exception ignored) { }
            String salary = null;
            if (j.hasNonNull("salary_min") && j.hasNonNull("salary_max")) {
                salary = "INR " + Math.round(j.path("salary_min").asDouble()) + " - " + Math.round(j.path("salary_max").asDouble()) + " per year";
            }
            out.add(new ExternalJob("adzuna", id, TextUtil.clip(title.replaceAll("<[^>]+>", ""), 255),
                    TextUtil.clip(j.path("company").path("display_name").asText(null), 255),
                    TextUtil.clip(j.path("location").path("display_name").asText(null), 255),
                    TextUtil.clip(j.path("contract_time").asText(j.path("contract_type").asText(null)), 100),
                    TextUtil.clip(j.path("category").path("label").asText(null), 150),
                    null, salary,
                    TextUtil.htmlToText(j.path("description").asText(""), 20000), url, published));
        }
        return out;
    }
}
