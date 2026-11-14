package com.example.cms.common.query;

import com.example.cms.common.BusinessException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SortWhitelistTest {

    @Test
    void mapsAllowedFieldToColumn() {
        assertThat(SortWhitelist.toOrderBy("createdAt,desc", "id,desc")).isEqualTo("created_at DESC");
        assertThat(SortWhitelist.toOrderBy("title,ASC", "id,desc")).isEqualTo("title ASC");
    }

    @Test
    void usesDefaultWhenMissing() {
        assertThat(SortWhitelist.toOrderBy(null, "publishedAt,desc")).isEqualTo("published_at DESC");
        assertThat(SortWhitelist.toOrderBy("  ", "id,desc")).isEqualTo("id DESC");
    }

    @Test
    void rejectsInjectionAttempt() {
        assertThatThrownBy(() -> SortWhitelist.toOrderBy(";drop table article,asc", "id,desc"))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> SortWhitelist.toOrderBy("title,desc;drop table article", "id,desc"))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void rejectsUnknownFieldAndDirection() {
        assertThatThrownBy(() -> SortWhitelist.toOrderBy("passwordHash,desc", "id,desc"))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> SortWhitelist.toOrderBy("title,sideways", "id,desc"))
                .isInstanceOf(BusinessException.class);
    }
}
