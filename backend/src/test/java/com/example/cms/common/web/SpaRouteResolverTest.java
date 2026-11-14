package com.example.cms.common.web;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SpaRouteResolverTest {

    @Test
    void rootAndStaticPagesExist() {
        assertThat(SpaRouteResolver.resolve("/").kind()).isEqualTo(SpaRouteResolver.Kind.STATIC);
        assertThat(SpaRouteResolver.resolve("/products").kind()).isEqualTo(SpaRouteResolver.Kind.STATIC);
        assertThat(SpaRouteResolver.resolve("/news").kind()).isEqualTo(SpaRouteResolver.Kind.STATIC);
        assertThat(SpaRouteResolver.resolve("/privacy").kind()).isEqualTo(SpaRouteResolver.Kind.STATIC);
    }

    @Test
    void detailRoutesCarrySlug() {
        SpaRouteResolver.Route article = SpaRouteResolver.resolve("/news/hello-world");
        assertThat(article.kind()).isEqualTo(SpaRouteResolver.Kind.ARTICLE);
        assertThat(article.slug()).isEqualTo("hello-world");
        assertThat(article.needsLookup()).isTrue();

        SpaRouteResolver.Route product = SpaRouteResolver.resolve("/products/edge-gateway");
        assertThat(product.kind()).isEqualTo(SpaRouteResolver.Kind.PRODUCT);
        assertThat(product.slug()).isEqualTo("edge-gateway");
    }

    @Test
    void adminIsAlwaysServed() {
        assertThat(SpaRouteResolver.resolve("/admin").kind()).isEqualTo(SpaRouteResolver.Kind.ADMIN);
        assertThat(SpaRouteResolver.resolve("/admin/articles").kind()).isEqualTo(SpaRouteResolver.Kind.ADMIN);
    }

    @Test
    void unknownPathsAreUnknown() {
        assertThat(SpaRouteResolver.resolve("/not-a-page").kind()).isEqualTo(SpaRouteResolver.Kind.UNKNOWN);
        assertThat(SpaRouteResolver.resolve("/news/x/y").slug()).isEqualTo("x/y");
    }

    @Test
    void trailingSlashAndQueryAreNormalized() {
        assertThat(SpaRouteResolver.resolve("/about/").kind()).isEqualTo(SpaRouteResolver.Kind.STATIC);
        assertThat(SpaRouteResolver.resolve("/news?page=2").kind()).isEqualTo(SpaRouteResolver.Kind.STATIC);
        assertThat(SpaRouteResolver.resolve("/news/abc?from=home").slug()).isEqualTo("abc");
    }
}
