-- Conversation, ordered product display cards, agent run lifecycle, and node-level trace events
CREATE TABLE chat_sessions (
    session_id VARCHAR(64) NOT NULL PRIMARY KEY,
    account_id VARCHAR(64) NOT NULL,
    title VARCHAR(200) NOT NULL,
    summary VARCHAR(500) NOT NULL DEFAULT '',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_sessions_account_updated ON chat_sessions (account_id, updated_at);

CREATE TABLE chat_messages (
    message_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(64) NOT NULL,
    account_id VARCHAR(64) NOT NULL,
    client_message_id VARCHAR(64) NULL,
    role VARCHAR(32) NOT NULL,
    turn_index INT NOT NULL,
    content TEXT NOT NULL,
    segments_json TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_messages_session FOREIGN KEY (session_id) REFERENCES chat_sessions (session_id),
    CONSTRAINT uk_session_client_msg UNIQUE (session_id, client_message_id)
);

CREATE INDEX idx_messages_session_turn ON chat_messages (session_id, turn_index, message_id);
CREATE INDEX idx_messages_session_created ON chat_messages (session_id, created_at);

CREATE TABLE product_displays (
    display_id VARCHAR(64) NOT NULL PRIMARY KEY,
    session_id VARCHAR(64) NOT NULL,
    account_id VARCHAR(64) NOT NULL,
    assistant_message_id BIGINT NOT NULL,
    run_id VARCHAR(64) NOT NULL,
    turn_index INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_displays_session FOREIGN KEY (session_id) REFERENCES chat_sessions (session_id),
    CONSTRAINT fk_displays_message FOREIGN KEY (assistant_message_id) REFERENCES chat_messages (message_id)
);

CREATE INDEX idx_displays_session_turn ON product_displays (session_id, turn_index, created_at);

CREATE TABLE product_display_items (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    display_id VARCHAR(64) NOT NULL,
    position INT NOT NULL,
    product_id BIGINT NOT NULL,
    recommended_sku_id VARCHAR(64) NULL,
    title_snapshot VARCHAR(200) NOT NULL,
    price_snapshot DECIMAL(10, 2) NOT NULL,
    recommend_reason VARCHAR(500) NOT NULL DEFAULT '',
    CONSTRAINT fk_display_items_display FOREIGN KEY (display_id) REFERENCES product_displays (display_id),
    CONSTRAINT uk_display_position UNIQUE (display_id, position)
);

CREATE TABLE agent_runs (
    run_id VARCHAR(64) NOT NULL PRIMARY KEY,
    trace_id VARCHAR(64) NOT NULL,
    session_id VARCHAR(64) NOT NULL,
    account_id VARCHAR(64) NOT NULL,
    user_message_id BIGINT NOT NULL,
    assistant_message_id BIGINT NULL,
    status VARCHAR(32) NOT NULL,
    raw_query TEXT NOT NULL,
    rewritten_query TEXT NULL,
    domain VARCHAR(64) NULL,
    action VARCHAR(64) NULL,
    scene_option VARCHAR(64) NULL,
    final_response TEXT NULL,
    model_calls INT NOT NULL DEFAULT 0,
    product_searches INT NOT NULL DEFAULT 0,
    total_input_tokens INT NOT NULL DEFAULT 0,
    total_output_tokens INT NOT NULL DEFAULT 0,
    estimated_cost_usd DECIMAL(10, 6) NOT NULL DEFAULT 0.000000,
    latency_ms BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    CONSTRAINT fk_runs_session FOREIGN KEY (session_id) REFERENCES chat_sessions (session_id),
    CONSTRAINT fk_runs_user_msg FOREIGN KEY (user_message_id) REFERENCES chat_messages (message_id)
);

CREATE INDEX idx_runs_session_created ON agent_runs (session_id, created_at);
CREATE INDEX idx_runs_trace ON agent_runs (trace_id);

CREATE TABLE agent_trace_events (
    event_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    run_id VARCHAR(64) NOT NULL,
    trace_id VARCHAR(64) NOT NULL,
    node_name VARCHAR(64) NOT NULL,
    step_order INT NOT NULL,
    model_name VARCHAR(64) NULL,
    status VARCHAR(32) NOT NULL,
    input_json TEXT NOT NULL,
    output_json TEXT NOT NULL,
    input_tokens INT NOT NULL DEFAULT 0,
    output_tokens INT NOT NULL DEFAULT 0,
    latency_ms BIGINT NOT NULL DEFAULT 0,
    error_message VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_trace_run FOREIGN KEY (run_id) REFERENCES agent_runs (run_id)
);

CREATE INDEX idx_trace_run_step ON agent_trace_events (run_id, step_order, event_id);
