import { createRequire } from 'node:module'
import { defineConfig } from 'vite'

const require = createRequire(import.meta.url)
const vue = require('@vitejs/plugin-vue')

export default defineConfig({
  plugins: [vue.default ? vue.default() : vue()],
  server: {
    port: 5175,
  },
})
