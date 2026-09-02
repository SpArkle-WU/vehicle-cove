package cn.wolfcode.business.websocket;

import cn.wolfcode.business.domain.BusParkingSpot;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 车位状态实时推送WebSocket
 * 前端通过 ws://host:port/ws/parking 连接，接收车位状态变更推送
 */
@Component
@ServerEndpoint("/ws/parking")
public class ParkingWebSocketServer {

    private static final Logger log = LoggerFactory.getLogger(ParkingWebSocketServer.class);

    private static final Map<String, Session> SESSION_MAP = new ConcurrentHashMap<>();
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @OnOpen
    public void onOpen(Session session) {
        String clientId = session.getId();
        SESSION_MAP.put(clientId, session);
        log.info("WebSocket客户端连接: {}, 当前在线数: {}", clientId, SESSION_MAP.size());
    }

    @OnClose
    public void onClose(Session session) {
        String clientId = session.getId();
        SESSION_MAP.remove(clientId);
        log.info("WebSocket客户端断开: {}, 当前在线数: {}", clientId, SESSION_MAP.size());
    }

    @OnError
    public void onError(Session session, Throwable error) {
        String clientId = session.getId();
        SESSION_MAP.remove(clientId);
        log.error("WebSocket客户端异常: {}", clientId, error);
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        log.info("收到WebSocket消息: {}", message);
    }

    /**
     * 向所有客户端推送车位状态变更
     */
    public static void sendSpotStatusChange(BusParkingSpot spot) {
        if (SESSION_MAP.isEmpty()) {
            return;
        }
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("spotId", spot.getId());
            data.put("spotCode", spot.getSpotCode() != null ? spot.getSpotCode() : "");
            data.put("status", spot.getStatus() != null ? spot.getStatus() : "");
            data.put("plateNo", spot.getPlateNo() != null ? spot.getPlateNo() : "");
            data.put("garageId", spot.getGarageId());
            data.put("areaId", spot.getAreaId());
            broadcastPayload("spotStatusChange", data);
        } catch (Exception e) {
            log.error("推送车位状态变更失败", e);
        }
    }

    /**
     * 向所有客户端推送传感器告警
     */
    public static void sendSensorAlarm(Map<String, Object> alarmData) {
        if (SESSION_MAP.isEmpty()) {
            return;
        }
        try {
            broadcastPayload("sensorAlarm", alarmData);
        } catch (Exception e) {
            log.error("推送传感器告警失败", e);
        }
    }

    /**
     * 向所有客户端推送余位变更
     */
    public static void sendAvailableCountChange(Long garageId, Map<String, Object> countData) {
        if (SESSION_MAP.isEmpty()) {
            return;
        }
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("garageId", garageId);
            data.put("counts", countData);
            broadcastPayload("availableCountChange", data);
        } catch (Exception e) {
            log.error("推送余位变更失败", e);
        }
    }

    private static void broadcastPayload(String type, Object data) throws IOException {
        Map<String, Object> message = new HashMap<>();
        message.put("type", type);
        message.put("data", data);
        message.put("timestamp", System.currentTimeMillis());
        broadcast(OBJECT_MAPPER.writeValueAsString(message));
    }

    private static void broadcast(String message) {
        SESSION_MAP.forEach((id, session) -> {
            try {
                if (session.isOpen()) {
                    session.getBasicRemote().sendText(message);
                }
            } catch (IOException e) {
                log.error("发送消息失败: {}", id, e);
            }
        });
    }

    public static int getOnlineCount() {
        return SESSION_MAP.size();
    }
}
