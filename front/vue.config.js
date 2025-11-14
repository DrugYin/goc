const { defineConfig } = require('@vue/cli-service')

module.exports = defineConfig({
  transpileDependencies: true,
  chainWebpack: config => {
    config.plugin('html').tap(args => {
      args[0].title = process.env.VUE_APP_TITLE || 'GoC';
      return args;
    });
    
    // 配置路径别名
    config.resolve.alias
      .set('@', require('path').resolve(__dirname, 'src'))
  },
  devServer: {
    port: 8080,
    hot: true,
    open: true, // 自动打开浏览器
    proxy: {
      '/api': {
        target: process.env.VUE_APP_API_BASE_URL || 'http://localhost:8088',
        changeOrigin: true,
        pathRewrite: {
          '^/api': ''  // 移除/api前缀，转发到后端根路径
        }
      }
    }
  },
  // 生产环境配置
  configureWebpack: {
    // 生产环境去除console
    optimization: {
      minimize: process.env.NODE_ENV === 'production'
    },
    // 开发环境source-map
    devtool: process.env.NODE_ENV === 'production' ? false : 'source-map'
  }
})
