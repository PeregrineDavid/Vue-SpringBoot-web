package com.example.cms.common;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import static org.assertj.core.api.Assertions.assertThat;

class ResultTest {

    @Test
    void okCarriesRequestIdFromMdc() {
        MDC.put(RequestIdFilter.MDC_KEY, "abc123");
        try {
            Result<String> result = Result.ok("hi");
            assertThat(result.code()).isZero();
            assertThat(result.data()).isEqualTo("hi");
            assertThat(result.requestId()).isEqualTo("abc123");
        } finally {
            MDC.remove(RequestIdFilter.MDC_KEY);
        }
    }

    @Test
    void failUsesErrorCode() {
        Result<Void> result = Result.fail(ErrorCode.NOT_FOUND);
        assertThat(result.code()).isEqualTo(404);
        assertThat(result.message()).isEqualTo(ErrorCode.NOT_FOUND.message());
        assertThat(result.data()).isNull();
    }
}
