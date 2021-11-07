export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "column": [
	  {
      "type": "input",
      "label": "文件唯一标识号",
      "prop": "id",
      "span": 12
    },	  {
      "type": "input",
      "label": "文件名称",
      "prop": "fileName",
      "span": 12
    },	  {
      "type": "input",
      "label": "文件类型：01-身份证国徽面 02-身份证人像面 03-营业执照",
      "prop": "fileType",
      "span": 12
    },	  {
      "type": "input",
      "label": "文件存储路径",
      "prop": "filePath",
      "span": 12
    },	  {
      "type": "input",
      "label": "文件大小",
      "prop": "fileSize",
      "span": 12
    },	  {
      "type": "input",
      "label": "自定义参数",
      "prop": "attach",
      "span": 12
    },	  {
      "type": "input",
      "label": "创建时间",
      "prop": "crtTime",
      "span": 12
    }  ]
}
