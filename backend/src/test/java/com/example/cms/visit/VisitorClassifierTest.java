package com.example.cms.visit.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class VisitorClassifierTest {

    @Test
    void detectsCommonBots() {
        assertThat(VisitorClassifier.isBot("Googlebot/2.1")).isTrue();
        assertThat(VisitorClassifier.isBot("Mozilla/5.0 (compatible; bingbot/2.0)")).isTrue();
        assertThat(VisitorClassifier.isBot("curl/8.0")).isTrue();
        assertThat(VisitorClassifier.isBot("HeadlessChrome/120")).isTrue();
    }

    @Test
    void keepsRealBrowsers() {
        assertThat(VisitorClassifier.isBot("Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 Chrome/120.0 Safari/537.36")).isFalse();
        assertThat(VisitorClassifier.isBot(null)).isFalse();
    }

    @Test
    void dropsOnlyWhenBothUaAndRefererMissing() {
        assertThat(VisitorClassifier.shouldDrop(null, null)).isTrue();
        assertThat(VisitorClassifier.shouldDrop("", "")).isTrue();
        assertThat(VisitorClassifier.shouldDrop("Mozilla/5.0", null)).isFalse();
        assertThat(VisitorClassifier.shouldDrop(null, "https://example.com/x")).isFalse();
    }

    @Test
    void extractsRefererHostOnly() {
        assertThat(VisitorClassifier.refererHost("https://Example.com/path?q=1")).isEqualTo("example.com");
        assertThat(VisitorClassifier.refererHost(null)).isNull();
        assertThat(VisitorClassifier.refererHost("not a url")).isNull();
    }
}
