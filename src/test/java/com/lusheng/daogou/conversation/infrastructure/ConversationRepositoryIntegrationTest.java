package com.lusheng.daogou.conversation.infrastructure;

import com.lusheng.daogou.conversation.domain.AgentRun;
import com.lusheng.daogou.conversation.domain.AgentRunStatus;
import com.lusheng.daogou.conversation.domain.AgentSegment;
import com.lusheng.daogou.conversation.domain.AgentTraceEvent;
import com.lusheng.daogou.conversation.domain.ChatMessage;
import com.lusheng.daogou.conversation.domain.DisplayItem;
import com.lusheng.daogou.conversation.domain.ProductDisplay;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class ConversationRepositoryIntegrationTest {

    @Autowired
    private JdbcConversationRepository repository;

    @Test
    void persistsSessionMessagesOrderedProductDisplaysAndTraceEvents() {
        repository.insertSession("sess_test_01", "user_01", "跑鞋选购咨询");

        ChatMessage userMsg = repository.insertMessage(
                "sess_test_01", "user_01", "cmsg_001", "USER", 1, "跑鞋推荐", List.of(), Instant.now()
        );
        AgentRun run = repository.insertRun("run_001", "trc_test_0001", "sess_test_01", "user_01", userMsg.messageId(), "跑鞋推荐");

        List<AgentSegment> segments = List.of(
                AgentSegment.text("为您推荐两双耐克跑鞋："),
                AgentSegment.block("product_card", Map.of("productId", 888L, "position", 1)),
                AgentSegment.block("product_card", Map.of("productId", 999L, "position", 2))
        );
        ChatMessage assistantMsg = repository.insertMessage(
                "sess_test_01", "user_01", null, "ASSISTANT", 1, "为您推荐两双耐克跑鞋：", segments, Instant.now()
        );

        ProductDisplay savedDisplay = repository.insertDisplay(
                "disp_001",
                "sess_test_01",
                "user_01",
                assistantMsg.messageId(),
                run.runId(),
                1,
                List.of(
                        new DisplayItem(0, "disp_001", 1, 888L, "SKU_888_BLK_42", "耐克 Pegasus 41", new BigDecimal("699.00"), "日常慢跑经典"),
                        new DisplayItem(0, "disp_001", 2, 999L, "SKU_999_BLK_42", "耐克 Structure 25 宽楦", new BigDecimal("749.00"), "2E宽楦不挤脚")
                ),
                Instant.now()
        );

        repository.insertTraceEvent(
                "run_001", "trc_test_0001", "query_rewrite", 1, "qwen3.5-flash", "OK",
                "{\"query\":\"跑鞋推荐\"}", "{\"rewritten_query\":\"男子日常慢跑鞋推荐\"}", 120, 35, 180L, null
        );
        repository.completeRun(
                "run_001", AgentRunStatus.COMPLETED, assistantMsg.messageId(),
                "为您推荐两双耐克跑鞋：", 2, 1, 1800, 320, new BigDecimal("0.002400"), 950L
        );

        ProductDisplay loadedDisplay = repository.findDisplayById(savedDisplay.displayId()).orElseThrow();
        assertThat(loadedDisplay.items()).hasSize(2);
        assertThat(loadedDisplay.items().get(0).position()).isEqualTo(1);
        assertThat(loadedDisplay.items().get(0).productId()).isEqualTo(888L);
        assertThat(loadedDisplay.items().get(1).position()).isEqualTo(2);
        assertThat(loadedDisplay.items().get(1).productId()).isEqualTo(999L);

        List<ChatMessage> messages = repository.findMessagesBySession("sess_test_01");
        assertThat(messages).hasSize(2);
        assertThat(messages.get(1).segments()).hasSize(3);

        List<AgentTraceEvent> events = repository.findTraceEventsByRunId("run_001");
        assertThat(events).hasSize(1);
        assertThat(events.getFirst().nodeName()).isEqualTo("query_rewrite");
    }
}
