import { defineConfig, type Plugin } from 'vite'
import react from '@vitejs/plugin-react'
import path from 'path'

/** Evita pantalla en blanco si abres http://localhost:5173/ sin /spa */
function spaRootRedirect(): Plugin {
  return {
    name: 'spa-root-redirect',
    configureServer(server) {
      server.middlewares.use((req, res, next) => {
        const url = req.url?.split('?')[0] ?? ''
        if (url === '/' || url === '') {
          res.writeHead(302, { Location: '/spa/login' })
          res.end()
          return
        }
        next()
      })
    },
  }
}

export default defineConfig({
  base: '/spa/',
  plugins: [react(), spaRootRedirect()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
    },
  },
  server: {
    port: 5173,
    open: '/spa/login',
    proxy: {
      '/api': {
        target: 'http://localhost:8095',
        changeOrigin: true,
      },
      '/ws': {
        target: 'http://localhost:8095',
        ws: true,
        changeOrigin: true,
      },
    },
  },
  build: {
    outDir: '../src/main/resources/static',
    emptyOutDir: true,
  },
})
