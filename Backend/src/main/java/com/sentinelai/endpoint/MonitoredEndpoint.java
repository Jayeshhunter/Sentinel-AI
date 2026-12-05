package com.sentinelai.endpoint;

import com.sentinelai.project.Project;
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
@Table(name = "monitored_endpoints")
public class MonitoredEndpoint {
    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 2048)
    private String url;

    @Column(nullable = false)
    private int intervalSeconds;

    @Column(nullable = false)
    private boolean enabled = true;

    private Instant nextCheckAt;

    protected MonitoredEndpoint() {}

    public MonitoredEndpoint(Project project, String name, String url, int intervalSeconds) {
        this.project = project;
        this.name = name;
        this.url = url;
        this.intervalSeconds = intervalSeconds;
        this.nextCheckAt = Instant.now();
    }

    public void scheduleNextCheck(Instant instant) { this.nextCheckAt = instant; }
    public UUID getId() { return id; }
    public Project getProject() { return project; }
    public String getName() { return name; }
    public String getUrl() { return url; }
    public int getIntervalSeconds() { return intervalSeconds; }
    public boolean isEnabled() { return enabled; }
    public Instant getNextCheckAt() { return nextCheckAt; }
}
