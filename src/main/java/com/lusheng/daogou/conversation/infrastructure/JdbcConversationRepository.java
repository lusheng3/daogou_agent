package com.lusheng.daogou.conversation.infrastructure;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lusheng.daogou.conversation.domain.AgentRun;
import com.lusheng.daogou.conversation.domain.AgentRunStatus;
import com.lusheng.daogou.conversation.domain.AgentSegment;
import com.lusheng.daogou.conversation.domain.AgentTraceEvent;
import com.lusheng.daogou.conversation.domain.ChatMessage;
import com.lusheng.daogou.conversation.domain.ChatSession;
import com.lusheng.daogou.conversation.domain.DisplayItem;
import com.lusheng.daogou.conversation.domain.ProductDisplay;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 会话、有序展示商品卡（display）与全链路 Trace 的 JDBC 仓储。
 */
@Repository
public class JdbcConversationRepository {

    private static final TypeReference<List<AgentSegment>> SEGMENTS_TYPE = new TypeReference<>() {
    };

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public JdbcConversationRepository(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    public ChatSession insertSession(String sessionId, String accountId, String title) {
        Instant now = Instant.now();
        jdbcTemplate.update(
                "INSERT INTO chat_sessions (session_id, account_id, title, summary, created_at, updated_at) VALUES (?, ?, ?, '', ?, ?)",
                sessionId, accountId, title, Timestamp.from(now), Timestamp.from(now)
        );
        return new ChatSession(sessionId, accountId, title, "", now, now);
    }

    public Optional<ChatSession> findSessionById(String sessionId) {
        List<ChatSession> rows = jdbcTemplate.query(
                "SELECT session_id, account_id, title, summary, created_at, updated_at FROM chat_sessions WHERE session_id = ?",
                this::mapSession,
                sessionId
        );
        return rows.stream().findFirst();
    }

    public List<ChatSession> findSessionsByAccount(String accountId, int limit) {
        return jdbcTemplate.query(
                "SELECT session_id, account_id, title, summary, created_at, updated_at FROM chat_sessions WHERE account_id = ? ORDER BY updated_at DESC LIMIT ?",
                this::mapSession,
                accountId,
                limit
        );
    }

    public void updateSessionSummaryAndTitle(String sessionId, String title, String summary) {
        jdbcTemplate.update(
                "UPDATE chat_sessions SET title = COALESCE(?, title), summary = COALESCE(?, summary), updated_at = ? WHERE session_id = ?",
                title, summary, Timestamp.from(Instant.now()), sessionId
        );
    }

    public int nextTurnIndex(String sessionId) {
        Integer maxTurn = jdbcTemplate.queryForObject(
                "SELECT COALESCE(MAX(turn_index), 0) FROM chat_messages WHERE session_id = ? AND role = 'USER'",
                Integer.class,
                sessionId
        );
        return (maxTurn == null ? 0 : maxTurn) + 1;
    }

    public Optional<ChatMessage> findUserMessageByClientMessageId(String sessionId, String clientMessageId) {
        if (clientMessageId == null || clientMessageId.isBlank()) {
            return Optional.empty();
        }
        List<ChatMessage> rows = jdbcTemplate.query(
                "SELECT * FROM chat_messages WHERE session_id = ? AND client_message_id = ?",
                this::mapMessage,
                sessionId,
                clientMessageId
        );
        return rows.stream().findFirst();
    }

    public ChatMessage insertMessage(
            String sessionId,
            String accountId,
            String clientMessageId,
            String role,
            int turnIndex,
            String content,
            List<AgentSegment> segments,
            Instant createdAt
    ) {
        Instant ts = createdAt == null ? Instant.now() : createdAt;
        String segmentsJson = writeSegments(segments);
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO chat_messages (session_id, account_id, client_message_id, role, turn_index, content, segments_json, created_at) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, sessionId);
            ps.setString(2, accountId);
            ps.setString(3, (clientMessageId == null || clientMessageId.isBlank()) ? null : clientMessageId);
            ps.setString(4, role);
            ps.setInt(5, turnIndex);
            ps.setString(6, content == null ? "" : content);
            ps.setString(7, segmentsJson);
            ps.setTimestamp(8, Timestamp.from(ts));
            return ps;
        }, keyHolder);

        Number key = extractGeneratedKey(keyHolder, "message_id");
        long messageId = key == null ? 0L : key.longValue();
        jdbcTemplate.update(
                "UPDATE chat_sessions SET updated_at = ? WHERE session_id = ?",
                Timestamp.from(ts),
                sessionId
        );
        return new ChatMessage(
                messageId,
                sessionId,
                accountId,
                clientMessageId,
                role,
                turnIndex,
                content == null ? "" : content,
                segments == null ? List.of() : List.copyOf(segments),
                ts
        );
    }

    public List<ChatMessage> findMessagesBySession(String sessionId) {
        return jdbcTemplate.query(
                "SELECT * FROM chat_messages WHERE session_id = ? ORDER BY message_id ASC",
                this::mapMessage,
                sessionId
        );
    }

    public Optional<ChatMessage> findMessageById(long messageId) {
        List<ChatMessage> rows = jdbcTemplate.query(
                "SELECT * FROM chat_messages WHERE message_id = ?",
                this::mapMessage,
                messageId
        );
        return rows.stream().findFirst();
    }

    public ProductDisplay insertDisplay(
            String displayId,
            String sessionId,
            String accountId,
            long assistantMessageId,
            String runId,
            int turnIndex,
            List<DisplayItem> items,
            Instant createdAt
    ) {
        Instant ts = createdAt == null ? Instant.now() : createdAt;
        jdbcTemplate.update(
                "INSERT INTO product_displays (display_id, session_id, account_id, assistant_message_id, run_id, turn_index, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)",
                displayId, sessionId, accountId, assistantMessageId, runId, turnIndex, Timestamp.from(ts)
        );
        List<DisplayItem> savedItems = new ArrayList<>();
        if (items != null) {
            for (int i = 0; i < items.size(); i++) {
                DisplayItem item = items.get(i);
                int pos = item.position() > 0 ? item.position() : (i + 1);
                KeyHolder kh = new GeneratedKeyHolder();
                jdbcTemplate.update(con -> {
                    PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO product_display_items (display_id, position, product_id, recommended_sku_id, title_snapshot, price_snapshot, recommend_reason) " +
                                    "VALUES (?, ?, ?, ?, ?, ?, ?)",
                            Statement.RETURN_GENERATED_KEYS
                    );
                    ps.setString(1, displayId);
                    ps.setInt(2, pos);
                    ps.setLong(3, item.productId());
                    ps.setString(4, item.recommendedSkuId());
                    ps.setString(5, item.titleSnapshot());
                    ps.setBigDecimal(6, item.priceSnapshot());
                    ps.setString(7, item.recommendReason() == null ? "" : item.recommendReason());
                    return ps;
                }, kh);
                Number itemKey = extractGeneratedKey(kh, "id");
                long id = itemKey == null ? 0L : itemKey.longValue();
                savedItems.add(new DisplayItem(
                        id,
                        displayId,
                        pos,
                        item.productId(),
                        item.recommendedSkuId(),
                        item.titleSnapshot(),
                        item.priceSnapshot(),
                        item.recommendReason() == null ? "" : item.recommendReason()
                ));
            }
        }
        return new ProductDisplay(displayId, sessionId, accountId, assistantMessageId, runId, turnIndex, List.copyOf(savedItems), ts);
    }

    public Optional<ProductDisplay> findDisplayById(String displayId) {
        List<ProductDisplayHeader> headers = jdbcTemplate.query(
                "SELECT * FROM product_displays WHERE display_id = ?",
                this::mapDisplayHeader,
                displayId
        );
        if (headers.isEmpty()) {
            return Optional.empty();
        }
        return attachDisplayItems(headers).stream().findFirst();
    }

    public List<ProductDisplay> findDisplaysBySession(String sessionId) {
        List<ProductDisplayHeader> headers = jdbcTemplate.query(
                "SELECT * FROM product_displays WHERE session_id = ? ORDER BY turn_index ASC, created_at ASC",
                this::mapDisplayHeader,
                sessionId
        );
        return attachDisplayItems(headers);
    }

    public AgentRun insertRun(String runId, String traceId, String sessionId, String accountId, long userMessageId, String rawQuery) {
        Instant now = Instant.now();
        jdbcTemplate.update(
                "INSERT INTO agent_runs (run_id, trace_id, session_id, account_id, user_message_id, status, raw_query, created_at) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                runId, traceId, sessionId, accountId, userMessageId, AgentRunStatus.RUNNING.name(), rawQuery, Timestamp.from(now)
        );
        return new AgentRun(
                runId, traceId, sessionId, accountId, userMessageId, null,
                AgentRunStatus.RUNNING, rawQuery, null, null, null, null, null,
                0, 0, 0, 0, BigDecimal.ZERO, 0L, now, null
        );
    }

    public void updateRunRouting(String runId, String rewrittenQuery, String domain, String action, String sceneOption) {
        jdbcTemplate.update(
                "UPDATE agent_runs SET rewritten_query = COALESCE(?, rewritten_query), domain = COALESCE(?, domain), " +
                        "action = COALESCE(?, action), scene_option = COALESCE(?, scene_option) WHERE run_id = ?",
                rewrittenQuery, domain, action, sceneOption, runId
        );
    }

    public void completeRun(
            String runId,
            AgentRunStatus status,
            Long assistantMessageId,
            String finalResponse,
            int modelCalls,
            int productSearches,
            int totalInputTokens,
            int totalOutputTokens,
            BigDecimal estimatedCostUsd,
            long latencyMs
    ) {
        jdbcTemplate.update(
                "UPDATE agent_runs SET status = ?, assistant_message_id = ?, final_response = ?, model_calls = ?, " +
                        "product_searches = ?, total_input_tokens = ?, total_output_tokens = ?, estimated_cost_usd = ?, " +
                        "latency_ms = ?, completed_at = ? WHERE run_id = ?",
                status.name(),
                assistantMessageId,
                finalResponse,
                modelCalls,
                productSearches,
                totalInputTokens,
                totalOutputTokens,
                estimatedCostUsd == null ? BigDecimal.ZERO : estimatedCostUsd,
                latencyMs,
                Timestamp.from(Instant.now()),
                runId
        );
    }

    public boolean markRunCanceled(String runId) {
        int updated = jdbcTemplate.update(
                "UPDATE agent_runs SET status = 'CANCELED', completed_at = ? WHERE run_id = ? AND status = 'RUNNING'",
                Timestamp.from(Instant.now()),
                runId
        );
        return updated > 0;
    }

    public boolean isRunCanceled(String runId) {
        List<String> statuses = jdbcTemplate.queryForList(
                "SELECT status FROM agent_runs WHERE run_id = ?",
                String.class,
                runId
        );
        return !statuses.isEmpty() && AgentRunStatus.CANCELED.name().equalsIgnoreCase(statuses.getFirst());
    }

    public Optional<AgentRun> findRunById(String runId) {
        List<AgentRun> runs = jdbcTemplate.query(
                "SELECT * FROM agent_runs WHERE run_id = ?",
                this::mapRun,
                runId
        );
        return runs.stream().findFirst();
    }

    public Optional<AgentRun> findRunByUserMessageId(long userMessageId) {
        List<AgentRun> runs = jdbcTemplate.query(
                "SELECT * FROM agent_runs WHERE user_message_id = ? ORDER BY created_at DESC LIMIT 1",
                this::mapRun,
                userMessageId
        );
        return runs.stream().findFirst();
    }

    public List<AgentRun> findRecentRuns(int limit) {
        return jdbcTemplate.query(
                "SELECT * FROM agent_runs ORDER BY created_at DESC LIMIT ?",
                this::mapRun,
                limit
        );
    }

    public AgentTraceEvent insertTraceEvent(
            String runId,
            String traceId,
            String nodeName,
            int stepOrder,
            String modelName,
            String status,
            String inputJson,
            String outputJson,
            int inputTokens,
            int outputTokens,
            long latencyMs,
            String errorMessage
    ) {
        Instant now = Instant.now();
        KeyHolder kh = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO agent_trace_events (run_id, trace_id, node_name, step_order, model_name, status, " +
                            "input_json, output_json, input_tokens, output_tokens, latency_ms, error_message, created_at) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, runId);
            ps.setString(2, traceId);
            ps.setString(3, nodeName);
            ps.setInt(4, stepOrder);
            ps.setString(5, modelName);
            ps.setString(6, status);
            ps.setString(7, inputJson == null ? "{}" : inputJson);
            ps.setString(8, outputJson == null ? "{}" : outputJson);
            ps.setInt(9, inputTokens);
            ps.setInt(10, outputTokens);
            ps.setLong(11, latencyMs);
            ps.setString(12, errorMessage);
            ps.setTimestamp(13, Timestamp.from(now));
            return ps;
        }, kh);
        Number eventKey = extractGeneratedKey(kh, "event_id");
        long id = eventKey == null ? 0L : eventKey.longValue();
        return new AgentTraceEvent(
                id, runId, traceId, nodeName, stepOrder, modelName, status,
                inputJson == null ? "{}" : inputJson,
                outputJson == null ? "{}" : outputJson,
                inputTokens, outputTokens, latencyMs, errorMessage, now
        );
    }

    public List<AgentTraceEvent> findTraceEventsByRunId(String runId) {
        return jdbcTemplate.query(
                "SELECT * FROM agent_trace_events WHERE run_id = ? ORDER BY step_order ASC, event_id ASC",
                this::mapTraceEvent,
                runId
        );
    }

    private List<ProductDisplay> attachDisplayItems(List<ProductDisplayHeader> headers) {
        if (headers.isEmpty()) {
            return List.of();
        }
        List<String> displayIds = headers.stream().map(ProductDisplayHeader::displayId).toList();
        String placeholders = displayIds.stream().map(id -> "?").collect(Collectors.joining(","));
        List<DisplayItem> allItems = jdbcTemplate.query(
                "SELECT id, display_id, position, product_id, recommended_sku_id, title_snapshot, price_snapshot, recommend_reason " +
                        "FROM product_display_items WHERE display_id IN (" + placeholders + ") ORDER BY position ASC",
                (rs, rowNum) -> new DisplayItem(
                        rs.getLong("id"),
                        rs.getString("display_id"),
                        rs.getInt("position"),
                        rs.getLong("product_id"),
                        rs.getString("recommended_sku_id"),
                        rs.getString("title_snapshot"),
                        rs.getBigDecimal("price_snapshot"),
                        rs.getString("recommend_reason")
                ),
                displayIds.toArray()
        );

        Map<String, List<DisplayItem>> grouped = new LinkedHashMap<>();
        for (DisplayItem item : allItems) {
            grouped.computeIfAbsent(item.displayId(), k -> new ArrayList<>()).add(item);
        }

        return headers.stream()
                .map(h -> new ProductDisplay(
                        h.displayId(),
                        h.sessionId(),
                        h.accountId(),
                        h.assistantMessageId(),
                        h.runId(),
                        h.turnIndex(),
                        List.copyOf(grouped.getOrDefault(h.displayId(), List.of())),
                        h.createdAt()
                ))
                .toList();
    }

    private ChatSession mapSession(ResultSet rs, int rowNum) throws SQLException {
        return new ChatSession(
                rs.getString("session_id"),
                rs.getString("account_id"),
                rs.getString("title"),
                rs.getString("summary"),
                rs.getTimestamp("created_at").toInstant(),
                rs.getTimestamp("updated_at").toInstant()
        );
    }

    private ChatMessage mapMessage(ResultSet rs, int rowNum) throws SQLException {
        return new ChatMessage(
                rs.getLong("message_id"),
                rs.getString("session_id"),
                rs.getString("account_id"),
                rs.getString("client_message_id"),
                rs.getString("role"),
                rs.getInt("turn_index"),
                rs.getString("content"),
                readSegments(rs.getString("segments_json")),
                rs.getTimestamp("created_at").toInstant()
        );
    }

    private ProductDisplayHeader mapDisplayHeader(ResultSet rs, int rowNum) throws SQLException {
        return new ProductDisplayHeader(
                rs.getString("display_id"),
                rs.getString("session_id"),
                rs.getString("account_id"),
                rs.getLong("assistant_message_id"),
                rs.getString("run_id"),
                rs.getInt("turn_index"),
                rs.getTimestamp("created_at").toInstant()
        );
    }

    private AgentRun mapRun(ResultSet rs, int rowNum) throws SQLException {
        Long assistantMsgId = rs.getObject("assistant_message_id") == null ? null : rs.getLong("assistant_message_id");
        Timestamp completedTs = rs.getTimestamp("completed_at");
        return new AgentRun(
                rs.getString("run_id"),
                rs.getString("trace_id"),
                rs.getString("session_id"),
                rs.getString("account_id"),
                rs.getLong("user_message_id"),
                assistantMsgId,
                AgentRunStatus.valueOf(rs.getString("status")),
                rs.getString("raw_query"),
                rs.getString("rewritten_query"),
                rs.getString("domain"),
                rs.getString("action"),
                rs.getString("scene_option"),
                rs.getString("final_response"),
                rs.getInt("model_calls"),
                rs.getInt("product_searches"),
                rs.getInt("total_input_tokens"),
                rs.getInt("total_output_tokens"),
                rs.getBigDecimal("estimated_cost_usd"),
                rs.getLong("latency_ms"),
                rs.getTimestamp("created_at").toInstant(),
                completedTs == null ? null : completedTs.toInstant()
        );
    }

    private AgentTraceEvent mapTraceEvent(ResultSet rs, int rowNum) throws SQLException {
        return new AgentTraceEvent(
                rs.getLong("event_id"),
                rs.getString("run_id"),
                rs.getString("trace_id"),
                rs.getString("node_name"),
                rs.getInt("step_order"),
                rs.getString("model_name"),
                rs.getString("status"),
                rs.getString("input_json"),
                rs.getString("output_json"),
                rs.getInt("input_tokens"),
                rs.getInt("output_tokens"),
                rs.getLong("latency_ms"),
                rs.getString("error_message"),
                rs.getTimestamp("created_at").toInstant()
        );
    }

    private Number extractGeneratedKey(KeyHolder keyHolder, String columnName) {
        Map<String, Object> keys = keyHolder.getKeys();
        if (keys != null && !keys.isEmpty()) {
            for (Map.Entry<String, Object> entry : keys.entrySet()) {
                if (entry.getKey().equalsIgnoreCase(columnName) && entry.getValue() instanceof Number n) {
                    return n;
                }
            }
            for (Object val : keys.values()) {
                if (val instanceof Number n) {
                    return n;
                }
            }
        }
        return keyHolder.getKey();
    }

    private String writeSegments(List<AgentSegment> segments) {
        if (segments == null || segments.isEmpty()) {
            return "[]";
        }
        try {
            return objectMapper.writeValueAsString(segments);
        } catch (Exception e) {
            return "[]";
        }
    }

    private List<AgentSegment> readSegments(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return List.copyOf(objectMapper.readValue(json, SEGMENTS_TYPE));
        } catch (Exception e) {
            return List.of();
        }
    }

    private record ProductDisplayHeader(
            String displayId,
            String sessionId,
            String accountId,
            long assistantMessageId,
            String runId,
            int turnIndex,
            Instant createdAt
    ) {
    }
}
