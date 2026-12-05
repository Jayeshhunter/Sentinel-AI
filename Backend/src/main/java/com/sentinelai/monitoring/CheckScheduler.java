package com.sentinelai.monitoring;

import com.sentinelai.endpoint.EndpointRepository;
import com.sentinelai.endpoint.EndpointService;
import com.sentinelai.endpoint.MonitoredEndpoint;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CheckScheduler {
    private static final Logger log = LoggerFactory.getLogger(CheckScheduler.class);
    private final EndpointRepository endpoints;
    private final EndpointService endpointService;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    public CheckScheduler(EndpointRepository endpoints, EndpointService endpointService) {
        this.endpoints = endpoints;
        this.endpointService = endpointService;
    }

    @Scheduled(fixedDelay = 1000)
    public void runDueChecks() {
        for (MonitoredEndpoint endpoint : endpoints.findTop50ByEnabledTrueAndNextCheckAtLessThanEqualOrderByNextCheckAt(Instant.now())) {
            check(endpoint);
        }
    }

    private void check(MonitoredEndpoint endpoint) {
        long startedAt = System.nanoTime();
        Integer statusCode = null;
        String errorMessage = null;
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint.getUrl()))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();
            statusCode = httpClient.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
        } catch (Exception exception) {
            errorMessage = exception.getMessage();
            if (errorMessage == null || errorMessage.isBlank()) errorMessage = exception.getClass().getSimpleName();
            if (errorMessage.length() > 1000) errorMessage = errorMessage.substring(0, 1000);
        }
        long latencyMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);
        boolean successful = statusCode != null && statusCode >= 200 && statusCode < 400;
        try {
            endpointService.recordCheck(endpoint.getId(), statusCode, latencyMs, successful, errorMessage,
                    Instant.now(), endpoint.getIntervalSeconds());
        } catch (Exception exception) {
            log.warn("Could not persist check result for endpoint {}", endpoint.getId(), exception);
        }
    }
}
