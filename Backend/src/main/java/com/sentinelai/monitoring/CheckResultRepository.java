package com.sentinelai.monitoring;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CheckResultRepository extends JpaRepository<CheckResult, UUID> {
    List<CheckResult> findTop100ByEndpointIdOrderByCheckedAtDesc(UUID endpointId);
}
