const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true,
  devServer: {
    port: 8081, // 指定开发服务器端口为8081
    proxy: {
      '/api': {
        target: 'http://localhost:8080', // 后端服务运行的地址
        changeOrigin: true,
        pathRewrite: {
          '^/api': '' // 移除/api前缀
        }
      }
    }
  }
})
