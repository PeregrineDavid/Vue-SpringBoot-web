package com.example.cms.common.web;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.cms.article.entity.Article;
import com.example.cms.article.mapper.ArticleMapper;
import com.example.cms.product.entity.Product;
import com.example.cms.product.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 站点级 SEO 文件（手册 §10.3 P1：动态 sitemap）。
 * 内容在数据库里，所以 sitemap 只能动态生成；Nginx 把 /sitemap.xml、/robots.txt 反代到这里。
 */
@RestController
@RequestMapping("/api/v1/public")
public class SiteMetaController {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final ArticleMapper articleMapper;
    private final ProductMapper productMapper;
    private final String baseUrl;

    public SiteMetaController(ArticleMapper articleMapper, ProductMapper productMapper,
                              @Value("${cms.site.base-url:http://127.0.0.1:8080}") String baseUrl) {
        this.articleMapper = articleMapper;
        this.productMapper = productMapper;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    @GetMapping(value = "/sitemap.xml", produces = "application/xml;charset=UTF-8")
    public String sitemap() {
        StringBuilder xml = new StringBuilder(1024);
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        for (String path : List.of("/", "/products", "/news", "/about", "/contact", "/privacy")) {
            appendUrl(xml, path, null, "monthly", "0.8");
        }
        for (Article article : articleMapper.selectList(Wrappers.<Article>lambdaQuery()
                .select(Article::getSlug, Article::getUpdatedAt)
                .eq(Article::getStatus, "published"))) {
            appendUrl(xml, "/news/" + article.getSlug(), article.getUpdatedAt(), "weekly", "0.6");
        }
        for (Product product : productMapper.selectList(Wrappers.<Product>lambdaQuery()
                .select(Product::getSlug, Product::getUpdatedAt)
                .eq(Product::getStatus, "published"))) {
            appendUrl(xml, "/products/" + product.getSlug(), product.getUpdatedAt(), "weekly", "0.7");
        }
        xml.append("</urlset>\n");
        return xml.toString();
    }

    @GetMapping(value = "/robots.txt", produces = "text/plain;charset=UTF-8")
    public String robots() {
        return "User-agent: *\n"
                + "Allow: /\n"
                + "Disallow: /admin\n"
                + "Disallow: /admin/\n"
                + "\n"
                + "Sitemap: " + baseUrl + "/sitemap.xml\n";
    }

    private void appendUrl(StringBuilder xml, String path, LocalDateTime lastmod, String changefreq, String priority) {
        xml.append("  <url><loc>").append(baseUrl).append(path).append("</loc>");
        if (lastmod != null) {
            xml.append("<lastmod>").append(lastmod.atOffset(ZoneOffset.UTC).toLocalDate().format(DATE)).append("</lastmod>");
        }
        xml.append("<changefreq>").append(changefreq).append("</changefreq>");
        xml.append("<priority>").append(priority).append("</priority></url>\n");
    }
}
