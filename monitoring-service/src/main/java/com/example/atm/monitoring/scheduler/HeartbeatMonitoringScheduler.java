package com.example.atm.monitoring.scheduler;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.atm.monitoring.entity.AtmHealth;
import com.example.atm.monitoring.entity.MonitoringEvent;
import com.example.atm.monitoring.repository.AtmHealthRepository;
import com.example.atm.monitoring.repository.MonitoringEventRepository;

@Component
public class HeartbeatMonitoringScheduler {

    private final AtmHealthRepository atmHealthRepository;
    private final MonitoringEventRepository monitoringEventRepository;

    @Value("${monitoring.heartbeat.timeout-minutes:5}")
    private long heartbeatTimeoutMinutes;

    public HeartbeatMonitoringScheduler(
            AtmHealthRepository atmHealthRepository,
            MonitoringEventRepository monitoringEventRepository) {

        this.atmHealthRepository = atmHealthRepository;
        this.monitoringEventRepository = monitoringEventRepository;
    }

    // Automatically check heartbeats every 60 seconds
    @Scheduled(
        fixedDelayString =
            "${monitoring.heartbeat.check-interval-ms:60000}"
    )
    @Transactional
    public void checkMissedHeartbeats() {

        LocalDateTime now = LocalDateTime.now();

        List<AtmHealth> atmHealthRecords =
                atmHealthRepository.findAll();

        for (AtmHealth atm : atmHealthRecords) {

            LocalDateTime lastHeartbeat = atm.getLastHeartbeat();

            // Skip records without heartbeat data
            if (lastHeartbeat == null) {
                continue;
            }

            long minutesSinceHeartbeat =
                    Duration.between(lastHeartbeat, now).toMinutes();

            // Detect heartbeat timeout
            if (minutesSinceHeartbeat >= heartbeatTimeoutMinutes) {

                // Prevent duplicate events
                if (!"OFFLINE".equalsIgnoreCase(
                        atm.getConnectivityStatus())) {

                    // Update connectivity status
                    atm.setConnectivityStatus("OFFLINE");
                    atm.setLastUpdated(now);

                    atmHealthRepository.save(atm);

                    // Create monitoring event
                    MonitoringEvent event = new MonitoringEvent();

                    event.setAtmId(atm.getAtmId());
                    event.setEventType("HEARTBEAT_MISSED");
                    event.setDescription(
                            "ATM heartbeat timeout exceeded");
                    event.setEventTime(now);

                    monitoringEventRepository.save(event);

                    System.out.println(
                            "Heartbeat missed for ATM: "
                            + atm.getAtmId());
                }
            }
        }
    }
}