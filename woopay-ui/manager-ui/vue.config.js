/**
 * 配置参考:
 * https://cli.vuejs.org/zh/config/
 */
// const url = 'http://woopay-gateway:8849'
// const url = 'http://106.14.167.185:9110'
// const url = 'http://106.14.72.150:9151'
const url = 'http://47.103.34.255:8002'
// const url2 = 'http://192.168.1.104:9005' // 本地
// const url3 = 'http://192.168.1.104:9002' // 本地账户

const CompressionWebpackPlugin = require('compression-webpack-plugin')
const productionGzipExtensions = ['js', 'css']
module.exports = {

  lintOnSave: true,
  productionSourceMap: false,
  chainWebpack: config => {
    const entry = config.entry('app')
    entry
      .add('babel-polyfill')
      .end()
    entry
      .add('classlist-polyfill')
      .end()
  },
  css: {
    // 忽略 CSS order 顺序警告
    extract: { ignoreOrder: true }
  },
  configureWebpack: (config) => {
    if (process.env.NODE_ENV === 'production') {
      // 仅在生产环境下启用该配置
      return {
        performance: {
          // 打包后最大文件大小限制
          maxAssetSize: 1024000
        },
        plugins: [
          new CompressionWebpackPlugin({
            filename: '[path].gz[query]',
            algorithm: 'gzip',
            test: new RegExp('\\.(' + productionGzipExtensions.join('|') + ')$'),
            threshold: 1024, // 只有大小大于该值的资源会被处理,当前配置为对于超过1k的数据进行处理，不足1k的可能会越压缩越大
            minRatio: 0.99, // 只有压缩率小于这个值的资源才会被处理
            deleteOriginalAssets: true // 删除原文件
          })
        ]
      }
    }
  },
  // 配置转发代理
  devServer: {
    disableHostCheck: true,
    port: 8080,
    proxy: {
      // '/recon': {
      //   target: url2,
      //   ws: true, // 需要websocket 开启
      //   pathRewrite: {
      //     '^/recon': '/'
      //   }
      // },
      // '/account': {
      //   target: url3,
      //   ws: true, // 需要websocket 开启
      //   pathRewrite: {
      //     '^/account': '/'
      //   }
      // },
      '/': {
        target: url,
        ws: true, // 需要websocket 开启
        pathRewrite: {
          '^/': '/'
        }
      }
    }
  }
}
