package com.example.cms.common;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SlugUtilsTest {

    @Test
    void generatesSlugFromLatinTitle() {
        String slug = SlugUtils.fromTitle("Hello World 2026");
        assertThat(slug).startsWith("hello-world-2026-");
        assertThat(SlugUtils.isValid(slug)).isTrue();
    }

    @Test
    void fallsBackForChineseTitle() {
        String slug = SlugUtils.fromTitle("企业官网介绍");
        assertThat(slug).startsWith("item-");
        assertThat(SlugUtils.isValid(slug)).isTrue();
    }

    @Test
    void validatesSlugFormat() {
        assertThat(SlugUtils.isValid("about-us")).isTrue();
        assertThat(SlugUtils.isValid("About Us")).isFalse();
        assertThat(SlugUtils.isValid("about_us")).isFalse();
        assertThat(SlugUtils.isValid("")).isFalse();
    }
}
