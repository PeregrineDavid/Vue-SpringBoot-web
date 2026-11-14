package com.example.cms.common;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MaskingTest {

    @Test
    void masksPhoneKeepingPrefixAndSuffix() {
        assertThat(Masking.phone("13800008888")).isEqualTo("138****8888");
    }

    @Test
    void handlesBlankAndShortPhone() {
        assertThat(Masking.phone(null)).isNull();
        assertThat(Masking.phone("  ")).isNull();
        assertThat(Masking.phone("12345")).isEqualTo("***");
    }

    @Test
    void masksEmailLocalPart() {
        assertThat(Masking.email("alice@example.com")).isEqualTo("a***@example.com");
        assertThat(Masking.email(null)).isNull();
        assertThat(Masking.email("invalid")).isEqualTo("***");
    }
}
