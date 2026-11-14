package com.example.cms.common.web;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.cms.article.entity.Article;
import com.example.cms.article.mapper.ArticleMapper;
import com.example.cms.product.entity.Product;
import com.example.cms.product.mapper.ProductMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * SPA 兜底（Nginx 的 @spa 会转发到这里）：
 * - 已知路由（首页、列表页、合法 slug 的详情页、/admin）返回 index.html，状态 200
 * - 其它路径返回 404 页面，状态码是**真的 404**
 *
 * 位置：Nginx 只对"没有命中静态文件"的请求转发，避免给静态资源增加一跳。
 */
@RestController
@RequestMapping("/api/v1/public/spa")
public class SpaFallbackController {

    private static final Logger log = LoggerFactory.getLogger(SpaFallbackController.class);
    private static final String PREFIX = "/api/v1/public/spa";

    private final ArticleMapper articleMapper;
    private final ProductMapper productMapper;
    private final Path indexFile;

    public SpaFallbackController(ArticleMapper articleMapper, ProductMapper productMapper,
                                 @Value("${cms.spa.index-file:../frontend/dist/index.html}") String indexFile) {
        this.articleMapper = articleMapper;
        this.productMapper = productMapper;
        this.indexFile = Path.of(indexFile).toAbsolutePath().normalize();
    }

    @GetMapping("/**")
    public ResponseEntity<String> fallback(HttpServletRequest request) {
        String path = request.getRequestURI().substring(PREFIX.length());
        SpaRouteResolver.Route route = SpaRouteResolver.resolve(path);

        boolean exists = switch (route.kind()) {
            case STATIC, ADMIN -> true;
            case ARTICLE -> hasPublishedArticle(route.slug());
            case PRODUCT -> hasPublishedProduct(route.slug());
            case UNKNOWN -> false;
        };

        String html = exists ? readIndex() : notFoundPage();
        if (html == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body("SPA 入口文件缺失，请检查 cms.spa.index-file");
        }
        return ResponseEntity.status(exists ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .contentType(new MediaType(MediaType.TEXT_HTML, StandardCharsets.UTF_8))
                .body(html);
    }

    private boolean hasPublishedArticle(String slug) {
        if (slug == null || slug.isBlank() || slug.contains("/")) {
            return false;
        }
        Long count = articleMapper.selectCount(Wrappers.<Article>lambdaQuery()
                .eq(Article::getSlug, slug).eq(Article::getStatus, "published"));
        return count != null && count > 0;
    }

    private boolean hasPublishedProduct(String slug) {
        if (slug == null || slug.isBlank() || slug.contains("/")) {
            return false;
        }
        Long count = productMapper.selectCount(Wrappers.<Product>lambdaQuery()
                .eq(Product::getSlug, slug).eq(Product::getStatus, "published"));
        return count != null && count > 0;
    }

    private String readIndex() {
        try {
            if (!Files.isReadable(indexFile)) {
                log.error("SPA 入口文件不存在：{}", indexFile);
                return null;
            }
            return Files.readString(indexFile, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            log.error("读取 SPA 入口文件失败：{}", indexFile, ex);
            return null;
        }
    }

    private String notFoundPage() {
        return "<!DOCTYPE html><html lang=\"zh-CN\"><head><meta charset=\"utf-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
                + "<title>页面不存在</title>"
                + "<style>body{margin:0;min-height:100vh;display:flex;align-items:center;justify-content:center;"
                + "font-family:-apple-system,'PingFang SC','Microsoft YaHei',sans-serif;background:#f6f8fa;color:#1f2329}"
                + ".card{max-width:420px;padding:32px;background:#fff;border:1px solid #e5e7eb;border-radius:12px;text-align:center}"
                + "h1{font-size:22px;margin:0 0 12px}p{color:#5b6572;margin:0 0 20px}"
                + "a{display:inline-block;padding:10px 20px;border-radius:8px;background:#1f6feb;color:#fff;text-decoration:none}"
                + "</style></head><body><main class=\"card\"><h1>404 · 页面不存在</h1>"
                + "<p>链接可能已失效，或者内容已下线。</p><a href=\"/\">返回首页</a></main></body></html>";
    }
}
