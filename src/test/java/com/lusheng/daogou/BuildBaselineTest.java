package com.lusheng.daogou;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BuildBaselineTest {

    @Test
    void runsOnJava21OrHigher() {
        assertThat(Runtime.version().feature()).isGreaterThanOrEqualTo(21);
    }
}
