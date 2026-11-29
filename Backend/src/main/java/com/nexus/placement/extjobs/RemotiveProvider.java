package com.nexus.placement.extjobs;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Remotive public API: free, no key, no card. Their terms ask for at most about 4 requests per day,
 * a visible mention of Remotive as the source and a link back to the original listing URL. The sync
 * service enforces the request spacing and the UI shows the attribution and the original link.
 * https://remotive.com/api-documentation
 */
@Component
public class RemotiveProvider implements ExternalJobProvider {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String URL = "https://remotive.com/api/remote-jobs?category=software-dev";

    @Override public String name() { return "remotive"; }
    @Override public String displayName() { return "Remotive"; }
    @Override public boolean isEnabled() { return true; }

    @Override
    public List<ExternalJob> fetch() throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(URL))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json")
                .GET().build();
        HttpResponse<String> res = HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) throw new IllegalStateException("Remotive returned HTTP " + res.statusCode());
        return parse(MAPPER.readTree(res.body()));
    }

    /** Separate from fetch() so it can be unit-tested with sample JSON. */
    static List<ExternalJob> parse(JsonNode root) {
        List<ExternalJob> out = new ArrayList<>();
        for (JsonNode j : root.path("jobs")) {
            String id = j.path("id").asText("");
            String title = TextUtil.clip(j.path("title").asText(""), 255);
            String url = j.path("url").asText("");
            if (id.isBlank() || title == null || title.isBlank() || !TextUtil.isHttpUrl(url)) continue;
            LocalDateTime published = null;
            try {
                published = LocalDateTime.parse(j.path("publication_date").asText(""));
            } catch (Exception ignored) { }
            String tags = "";
            JsonNode t = j.path("tags");
            if (t.isArray()) {
                List<String> list = new ArrayList<>();
                t.forEach(x -> list.add(x.asText()));
                tags = String.join(", ", list);
            }
            String salary = j.path("salary").asText("");
            out.add(new ExternalJob(
                    "remotive", id, title,
                    TextUtil.clip(j.path("company_name").asText(null), 255),
                    TextUtil.clip(j.path("candidate_required_location").asText("Remote"), 255),
                    TextUtil.clip(j.path("job_type").asText(null), 100),
                    TextUtil.clip(j.path("category").asText(null), 150),
                    TextUtil.clip(tags, 1000),
                    salary.isBlank() ? null : TextUtil.clip(salary, 255),
                    TextUtil.htmlToText(j.path("description").asText(""), 20000),
                    url, published));
        }
        return out;
    }
}
