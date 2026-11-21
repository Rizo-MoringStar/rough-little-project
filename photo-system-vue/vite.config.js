import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import AutoImport from 'unplugin-auto-import/vite'//导入bvue中的组件
import Components from 'unplugin-vue-components/vite'//导入ui组件库的组件
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'//导入Element Plus的解析器

export default defineConfig({
  plugins: [
    vue(),                // 处理 .vue 文件
    AutoImport({
      resolvers: [ElementPlusResolver()],
    }),
    Components({
      resolvers: [ ElementPlusResolver({ importStyle: 'sass' })
      ],
    }),
  ],
  // 如有需要，可以在这里配置别名、代理等
  css:{
    preprocessorOptions: {
      scss: {
        additionalData: `@use "@/assets/css/index.scss" as *;`
      }
    }
  },
  resolve: {
    alias: {
      '@': '/src'
    }
  }

})