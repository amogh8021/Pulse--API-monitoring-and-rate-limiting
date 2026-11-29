package com.example.apimonitor.execution;

import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ApiCheckClient {

    private final RestClient client;

    public ApiCheckClient(RestClient.Builder builder) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
        JdkClientHttpRequestFactory requests = new JdkClientHttpRequestFactory(httpClient);
        requests.setReadTimeout(Duration.ofSeconds(5));
        client = builder.requestFactory(requests).build();
    }

    public CheckResponse check(URI target, String bearerToken) {
        var request = client.get().uri(target);
        if (bearerToken != null) {
            request.headers(headers -> headers.setBearerAuth(bearerToken));
        }
        return request.exchange((sent, response) -> new CheckResponse(response.getStatusCode().value(),
                response.getHeaders().getFirst("Content-Type")));
    }

    public record CheckResponse(int statusCode, String contentType) {}
}
