package com.integra.customermgmt.infrastructure.services;

import com.integra.customermgmt.domain.model.ProgramManagerId;
import com.integra.customermgmt.domain.model.ProgramManagerService;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * RestProgramManagerService
 */
public class RestProgramManagerService implements ProgramManagerService {

    private WebClient.Builder webClientBuilder;

    public RestProgramManagerService(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    @Override
    public Boolean isActive(ProgramManagerId id) {
        String url =
            "http://programmngr-service:8080/programManager/{id}/isActive";
        url = url.replace("{id}", id.id());

        String response = webClientBuilder
            .build()
            .get()
            .uri(url)
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .onStatus(
                httpStatus ->
                    httpStatus.value() == HttpStatus.NOT_FOUND.value(),
                error ->
                    Mono.error(
                        new NoSuchElementException(
                            "The program manager not found"
                        )
                    )
            )
            .bodyToMono(String.class)
            .block();

        Boolean isActive = Boolean.valueOf(response);
        return isActive;
    }
}
