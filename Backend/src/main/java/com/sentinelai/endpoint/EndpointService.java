package com.sentinelai.endpoint;

import com.sentinelai.monitoring.CheckResult;
import com.sentinelai.monitoring.CheckResultRepository;
import com.sentinelai.project.Project;
import com.sentinelai.project.ProjectService;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EndpointService {
    private final EndpointRepository endpoints;
    private final CheckResultRepository checks;
    private final ProjectService projects;

    public EndpointService(EndpointRepository endpoints, CheckResultRepository checks, ProjectService projects) {
        this.endpoints = endpoints;
        this.checks = checks;
        this.projects = projects;
    }

    public List<MonitoredEndpoint> list(UUID projectId) {
        projects.get(projectId);
        return endpoints.findByProjectIdOrderByName(projectId);
    }

    public MonitoredEndpoint create(UUID projectId, String name, String url, int intervalSeconds) {
        Project project = projects.get(projectId);
        try {
            URI uri = URI.create(url.trim());
            if (!"http".equalsIgnoreCase(uri.getScheme()) && !"https".equalsIgnoreCase(uri.getScheme())) throw new IllegalArgumentException();
            if (uri.getHost() == null) throw new IllegalArgumentException();
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "URL must be a valid HTTP or HTTPS URL");
        }
        if (intervalSeconds < 10 || intervalSeconds > 86400) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check interval must be between 10 and 86400 seconds");
        return endpoints.save(new MonitoredEndpoint(project, name.trim(), url.trim(), intervalSeconds));
    }

    public List<CheckResult> history(UUID endpointId) {
        if (!endpoints.existsById(endpointId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Endpoint not found");
        return checks.findTop100ByEndpointIdOrderByCheckedAtDesc(endpointId);
    }

    @Transactional
    public void recordCheck(UUID endpointId, Integer statusCode, long latencyMs, boolean successful, String errorMessage, Instant now, int intervalSeconds) {
        MonitoredEndpoint endpoint = endpoints.findById(endpointId).orElseThrow();
        endpoint.scheduleNextCheck(now.plusSeconds(intervalSeconds));
        checks.save(new CheckResult(endpoint, statusCode, latencyMs, successful, errorMessage));
    }
}
