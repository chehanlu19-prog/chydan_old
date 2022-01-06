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
      "label": "申请编号",
      "prop": "applyId",
      "span": 12
    },	  {
      "type": "input",
      "label": "申请类型",
      "prop": "applyType",
      "span": 12
    },	  {
      "type": "input",
      "label": "客户编号",
      "prop": "customerId",
      "span": 12
    },	  {
      "type": "input",
      "label": "通道编号",
      "prop": "galleryId",
      "span": 12
    },	  {
      "type": "input",
      "label": "商户编号",
      "prop": "merchantId",
      "span": 12
    },	  {
      "type": "input",
      "label": "协议编号",
      "prop": "sgnId",
      "span": 12
    },	  {
      "type": "input",
      "label": "其他参数（协议参数）",
      "prop": "sgnParam",
      "span": 12
    },
    {
      "type": "input",
      "label": "删除标记",
      "prop": "deletedFlag",
      "span": 12,
      display:false,
      hide:true
    },
    {
      "type": "datetime",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12,
      display: false,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
    },
    {
      "type": "datetime",
      "label": "修改时间",
      "prop": "updatedTime",
      "span": 12,
      display: false,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
    }
    ]
}
