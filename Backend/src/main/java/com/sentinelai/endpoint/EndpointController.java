package com.sentinelai.endpoint;

import com.sentinelai.monitoring.CheckResult;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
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
public class EndpointController {
    private final EndpointService service;

    public EndpointController(EndpointService service) { this.service = service; }

    @GetMapping("/projects/{projectId}/endpoints")
    public List<EndpointView> list(@PathVariable UUID projectId) {
        return service.list(projectId).stream().map(EndpointView::from).toList();
    }

    @PostMapping("/projects/{projectId}/endpoints")
    @ResponseStatus(HttpStatus.CREATED)
    public EndpointView create(@PathVariable UUID projectId, @Valid @RequestBody CreateEndpoint request) {
        return EndpointView.from(service.create(projectId, request.name(), request.url(), request.intervalSeconds()));
    }

    @GetMapping("/endpoints/{endpointId}/checks")
    public List<CheckView> history(@PathVariable UUID endpointId, @RequestParam(defaultValue = "100") int limit) {
        int boundedLimit = Math.max(1, Math.min(limit, 100));
        return service.history(endpointId).stream().limit(boundedLimit).map(CheckView::from).toList();
    }

    public record CreateEndpoint(@NotBlank @Size(max = 120) String name, @NotBlank @Size(max = 2048) String url,
                                 @Min(10) int intervalSeconds) {}
    public record EndpointView(UUID id, UUID projectId, String name, String url, int intervalSeconds, boolean enabled, Instant nextCheckAt) {
        static EndpointView from(MonitoredEndpoint endpoint) {
            return new EndpointView(endpoint.getId(), endpoint.getProject().getId(), endpoint.getName(), endpoint.getUrl(), endpoint.getIntervalSeconds(), endpoint.isEnabled(), endpoint.getNextCheckAt());
        }
    }
    public record CheckView(UUID id, UUID endpointId, Integer statusCode, long latencyMs, boolean successful, String errorMessage, Instant checkedAt) {
        static CheckView from(CheckResult check) {
            return new CheckView(check.getId(), check.getEndpointId(), check.getStatusCode(), check.getLatencyMs(), check.isSuccessful(), check.getErrorMessage(), check.getCheckedAt());
        }
    }
}
