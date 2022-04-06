export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "menuWidth":140,
  labelWidth:"140",
  addBtn:false,
  editBtn:false,
  delBtn:false,
  "column": [
	  {
      "label": "账单选择",
      "prop": "fileType",
      "span": 12,
      search:true,
      searchslot:true,
      hide:true
    },{
      "label": "查询时间",
      "prop": "billDateArr",
      "span": 14,
      "type": "datetime",
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyy-MM-dd',
      search:true,
      searchslot:true,
      searchRange: true,
      hide:true
    },{
      "label": "时间",
      "prop": "billDate",
      "span": 12
    },{
      "label": "交易总笔数",
      "prop": "payCnt",
      "span": 12
    },{
      "label": "交易总金额",
      "prop": "payAmt",
      "span": 12
    },{
      "label": "商家退款总笔数",
      "prop": "refundCnt",
      "span": 12
    },{
      "label": "商家退款总金额",
      "prop": "refundAmt",
      "span": 12
    },{
      "label": "商家优惠总笔数",
      "prop": "mktCnt",
      "span": 12
    },{
      "label": "商家优惠总金额",
      "prop": "mktAmt",
      "span": 12
    },{
      "label": "商家实收总金额",
      "prop": "actualAmt",
      "span": 12
    },{
      "label": "",
      "prop": "organId",
      "type": "input",
      "span": 12,
      search:true,
      hide:true
    }]
}
