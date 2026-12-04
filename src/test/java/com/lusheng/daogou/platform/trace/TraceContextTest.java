package com.lusheng.daogou.platform.trace;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TraceContextTest {

    @Test
    void reusesValidTraceId() {
        String valid = "req_20261204_abcdef123456";
        assertThat(TraceContext.isValidTraceId(valid)).isTrue();
        assertThat(TraceContext.resolveOrGenerate(valid)).isEqualTo(valid);
    }

    @Test
    void replacesBlankTooShortTooLongOrUnsafeTraceId() {
        assertThat(TraceContext.resolveOrGenerate(null)).startsWith("trc_");
        assertThat(TraceContext.resolveOrGenerate("")).startsWith("trc_");
        assertThat(TraceContext.resolveOrGenerate("short")).startsWith("trc_");
        assertThat(TraceContext.resolveOrGenerate("a".repeat(65))).startsWith("trc_");
        assertThat(TraceContext.resolveOrGenerate("bad trace\r\ninjection")).startsWith("trc_");
    }
}
