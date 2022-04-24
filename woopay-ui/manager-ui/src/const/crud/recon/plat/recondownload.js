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
      "label": "平台收入",
      "prop": "platRecvAmt",
      "span": 12
    },{
      "label": "平台支出",
      "prop": "platOutAmt",
      "span": 12
    },{
      "label": "资方垫资金额",
      "prop": "funderPayAmt",
      "span": 12
    },{
      "label": "首付用户实付金额",
      "prop": "onePayAmt",
      "span": 12
    },{
      "label": "尾款用户实付金额",
      "prop": "repayPayAmt",
      "span": 12
    },{
      "label": "退款订单笔数",
      "prop": "refundOrderCnt",
      "span": 12
    },{
      "label": "退款流水笔数",
      "prop": "refundSerialCnt",
      "span": 12
    },{
      "label": "首付退款金额",
      "prop": "oneRefundAmt",
      "span": 12
    },{
      "label": "尾款退款金额",
      "prop": "repayRefundAmt",
      "span": 12
    },{
      "label": "收单手续费退款金额",
      "prop": "acqRefundFee",
      "span": 12
    }/* ,{
      "label": "收单手续费支付金额",
      "prop": "acqPayFee",
      "span": 12
    } */,{
      "label": "中金通道费退款金额",
      "prop": "galleryRefundFee",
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
