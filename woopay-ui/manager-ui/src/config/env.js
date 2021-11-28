// 配置编译环境和线上环境之间的切换

const env = process.env
const baseUrl = ''
// 图表库为avue和pig2套地址http://at.alicdn.com/t/font_2601617_x3dikengjwj.css
////at.alicdn.com/t/font_2601617_l6y1k0yastg.css
const iconfontVersion = ['667895_v7uduh4zui', '1638883_g2ywtlub7ef','2601617_l6y1k0yastg']
const iconfontUrl = '//at.alicdn.com/t/font_$key.css'
//at.alicdn.com/t/font_2601617_5yjj5e336ll.css
const codeUrl = `${window.location.origin}/code`
const actUrl = `${window.location.origin}/act/modeler.html?modelId=`
if (env.NODE_ENV === 'development') {

} else if (env.NODE_ENV === 'production') {

} else if (env.NODE_ENV === 'test') {

}
export {
  baseUrl,
  actUrl,
  iconfontUrl,
  iconfontVersion,
  codeUrl,
  env
}
