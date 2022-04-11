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
      "label": "尾款支付总笔数",
      "prop": "repayCnt",
      "span": 12
    },{
      "label": "资方放款总笔数",
      "prop": "payCnt",
      "span": 12
    },{
      "label": "退款订单总笔数",
      "prop": "refundCnt",
      "span": 12
    },{
      "label": "放款总金额",
      "prop": "funderPayAmt",
      "span": 12
    },{
      "label": "还款总金额",
      "prop": "repayAmt",
      "span": 12
    },{
      "label": "商家退款总金额",
      "prop": "mchRefundAmt",
      "span": 12
    },{
      "label": "用户退款总金额",
      "prop": "refundCustAmt",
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
