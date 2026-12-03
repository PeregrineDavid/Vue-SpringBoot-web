import { fileURLToPath, URL } from 'node:url'
import { defineConfig, type Plugin } from 'vite'
import vue from '@vitejs/plugin-vue'

// 本地开发时把 /api 转发到本地 Spring Boot（手册 §11.3：用 server.proxy 模拟生产同源反代）
/**
 * 开发环境也要有真 404：把导航请求交给后端判定。
 * 只有后端返回 404 时才拦截，200 一律交给 Vite（保留 HMR 与源映射）。
 */
function spaFallbackProbe(): Plugin {
  return {
    name: 'cms-spa-fallback-probe',
    apply: 'serve',
    configureServer(server) {
      server.middlewares.use((req, res, next) => {
        const url = req.url ?? '/'
        const accept = req.headers.accept ?? ''
        const isNavigation = req.method === 'GET' && accept.includes('text/html')
        const isAsset = url.startsWith('/@') || url.startsWith('/src/') || url.includes('.')
        if (!isNavigation || isAsset || url.startsWith('/api')) return next()

        fetch('http://127.0.0.1:8080/api/v1/public/spa' + url)
          .then(async (probe) => {
            if (probe.status !== 404) return next()
            res.statusCode = 404
            res.setHeader('Content-Type', 'text/html; charset=utf-8')
            res.end(await probe.text())
          })
          .catch(() => next())
      })
    }
  }
}

export default defineConfig({
  plugins: [vue(), spaFallbackProbe()],
  resolve: {
    alias: { '@': fileURLToPath(new URL('./src', import.meta.url)) }
  },
  server: {
    port: 5173,
    proxy: {
      '/api': { target: 'http://127.0.0.1:8080', changeOrigin: false },
      // 站点级 SEO 文件由后端动态生成（内容在库里）
      // 注意要重写路径：后端控制器在 /api/v1/public/ 下
      '/sitemap.xml': {
        target: 'http://127.0.0.1:8080',
        changeOrigin: false,
        rewrite: () => '/api/v1/public/sitemap.xml'
      },
      '/robots.txt': {
        target: 'http://127.0.0.1:8080',
        changeOrigin: false,
        rewrite: () => '/api/v1/public/robots.txt'
      }
    }
  },
  // 预览生产构建时也要把 /api 代理出去，否则首页取不到数据
  preview: {
    port: 5173,
    proxy: {
      '/api': { target: 'http://127.0.0.1:8080', changeOrigin: false },
      // 站点级 SEO 文件由后端动态生成（内容在库里）
      // 注意要重写路径：后端控制器在 /api/v1/public/ 下
      '/sitemap.xml': {
        target: 'http://127.0.0.1:8080',
        changeOrigin: false,
        rewrite: () => '/api/v1/public/sitemap.xml'
      },
      '/robots.txt': {
        target: 'http://127.0.0.1:8080',
        changeOrigin: false,
        rewrite: () => '/api/v1/public/robots.txt'
      }
    }
  },
  build: {
    outDir: 'dist',
    sourcemap: false
  }
})