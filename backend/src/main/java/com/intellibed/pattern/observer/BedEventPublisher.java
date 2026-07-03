package com.intellibed.pattern.observer;

import com.intellibed.dto.BedDto;
import com.intellibed.dto.DashboardStatsDto;
import com.intellibed.entity.Bed;
import com.intellibed.mapper.BedMapper;
import com.intellibed.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Observer Pattern - Publishes real-time events via WebSocket.
 */
@Component
@RequiredArgsConstructor
public class BedEventPublisher {

    private final SimpMessagingTemplate messagingTemplate;
    private final BedMapper bedMapper;
    private final DashboardService dashboardService;

    public void publishBedUpdate(Bed bed) {
        BedDto dto = bedMapper.toDto(bed);
        Map<String, Object> event = new HashMap<>();
        event.put("type", "BED_UPDATE");
        event.put("data", dto);
        event.put("timestamp", LocalDateTime.now().toString());
        messagingTemplate.convertAndSend("/topic/beds", event);
    }

    public void publishDashboardUpdate() {
        DashboardStatsDto stats = dashboardService.getDashboardStats();
        Map<String, Object> event = new HashMap<>();
        event.put("type", "DASHBOARD_UPDATE");
        event.put("data", stats);
        event.put("timestamp", LocalDateTime.now().toString());
        messagingTemplate.convertAndSend("/topic/dashboard", event);
    }

    public void publishNotification(String title, String message) {
        Map<String, Object> event = new HashMap<>();
        event.put("type", "NOTIFICATION");
        event.put("title", title);
        event.put("message", message);
        event.put("timestamp", LocalDateTime.now().toString());
        messagingTemplate.convertAndSend("/topic/notifications", event);
    }

    public void publishActivity(String activity) {
        Map<String, Object> event = new HashMap<>();
        event.put("type", "ACTIVITY");
        event.put("message", activity);
        event.put("timestamp", LocalDateTime.now().toString());
        messagingTemplate.convertAndSend("/topic/activity", event);
    }
}
