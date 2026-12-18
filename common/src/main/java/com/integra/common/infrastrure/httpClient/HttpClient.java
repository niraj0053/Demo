package com.integra.common.infrastrure.httpClient;

import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * RestClient
 */
public class HttpClient {

    private final WebClient.Builder webClientBuilder;

    public HttpClient(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    public String fetchResponse(String url) {
        String response = webClientBuilder
            .build()
            .get()
            .uri(url)
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .bodyToMono(String.class)
            .block();

        return response;
    }

    public String generateUrl(String host, String path, String query) {
        return host + path + query;
    }
}
