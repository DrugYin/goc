const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true,
  chainWebpack: config => {
    config.plugin('html').tap(args => {
      args[0].title = '我的网页标题';
      return args;
    });
  },
  devServer: {
    port: 8080,
    hot: true, // 确保 HMR 启用
    proxy: {
      '/api': {
        target: 'http://127.0.0.1:8088/',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '')
      }
    }
  }
})
