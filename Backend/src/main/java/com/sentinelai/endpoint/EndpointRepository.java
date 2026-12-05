package com.sentinelai.endpoint;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EndpointRepository extends JpaRepository<MonitoredEndpoint, UUID> {
    List<MonitoredEndpoint> findByProjectIdOrderByName(UUID projectId);
    List<MonitoredEndpoint> findTop50ByEnabledTrueAndNextCheckAtLessThanEqualOrderByNextCheckAt(Instant now);
}
