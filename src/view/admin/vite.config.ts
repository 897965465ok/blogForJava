import {fileURLToPath, URL} from 'node:url'
import {defineConfig} from 'vite'
import vue from '@vitejs/plugin-vue'
import vueJsx from '@vitejs/plugin-vue-jsx'

import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import {ElementPlusResolver} from 'unplugin-vue-components/resolvers'
// https://vitejs.dev/config/
export default defineConfig({
    plugins: [vue(), vueJsx(),
        AutoImport({
            resolvers: [ElementPlusResolver()],
        }),
        Components({
            resolvers: [ElementPlusResolver()],
        }),],
    base: './', // 解决首页白屏问题
    resolve: {
        alias: {
            '@': fileURLToPath(new URL('./src', import.meta.url))
        }
    },
    build: {
        rollupOptions: {
            output: {
                manualChunks: {
                    'element-plus': ['element-plus'],
                    'toast-ui': ['@toast-ui/editor', '@toast-ui/editor-plugin-code-syntax-highlight', 'prismjs'],
                    'vue-vendor': ['vue', 'vue-router', 'pinia', 'vue-i18n'],
                },
            },
        },
    },
    server: {
        port: 3000,
        open: false,
        proxy: {
            '^/v1': {
                target: 'http://localhost:8888',
                changeOrigin: true,
            }
        }
    }

})




