package com.sentinelai.monitoring;

import com.sentinelai.endpoint.MonitoredEndpoint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "check_results")
public class CheckResult {
    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "endpoint_id", nullable = false)
    private MonitoredEndpoint endpoint;

    private Integer statusCode;

    @Column(nullable = false)
    private long latencyMs;

    @Column(nullable = false)
    private boolean successful;

    @Column(length = 1000)
    private String errorMessage;

    @Column(nullable = false, updatable = false)
    private Instant checkedAt = Instant.now();

    protected CheckResult() {}

    public CheckResult(MonitoredEndpoint endpoint, Integer statusCode, long latencyMs, boolean successful, String errorMessage) {
        this.endpoint = endpoint;
        this.statusCode = statusCode;
        this.latencyMs = latencyMs;
        this.successful = successful;
        this.errorMessage = errorMessage;
    }

    public UUID getId() { return id; }
    public UUID getEndpointId() { return endpoint.getId(); }
    public Integer getStatusCode() { return statusCode; }
    public long getLatencyMs() { return latencyMs; }
    public boolean isSuccessful() { return successful; }
    public String getErrorMessage() { return errorMessage; }
    public Instant getCheckedAt() { return checkedAt; }
}
