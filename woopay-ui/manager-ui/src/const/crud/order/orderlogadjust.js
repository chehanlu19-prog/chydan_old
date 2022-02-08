export const tableOption = {
  delBtn: false,
  addBtn: false,
  editBtn:false,
  menu:false,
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
      "label": "订单调整编号",
      "prop": "adjustId",
      "span": 12
    },	  {
      "type": "input",
      "label": "所属订单编号",
      "prop": "orderId",
      "span": 12
    },	  {
      "type": "input",
      "label": "调整流水源",
      "prop": "adjustSource",
      "span": 12,
      hide:true,
    },	  {
      "type": "input",
      "label": "调整流水编号",
      "prop": "adjustMktId",
      "span": 12
    },	  {
      "type": "input",
      "label": "调整流水调整值",
      "prop": "adjustMktAmt",
      "span": 12,
      hide:true,
    },	/*  {
      "type": "input",
      "label": "调整流水状态",
      "prop": "adjustMktStatus",
      "span": 12,
    },	*/  {
      "type": "input",
      "label": "调整金额",
      "prop": "adjustAmt",
      "span": 12
    },	  {
      "type": "input",
      "label": "调整状态",
      "prop": "adjustAcctStatus",
      'dicUrl': '/admin/dict/type/adjust_acctStatus',
      "span": 12
    },	  {
      "type": "input",
      "label": "调整方向",
      "prop": "adjustDrctn",
      "span": 12,
      hide:true,
    },	  {
      "type": "input",
      "label": "币种",
      "prop": "currency",
      "span": 12,
      hide:true,
    },	  {
      "type": "input",
      "label": "对账状态",
      "prop": "reconStatus",
      "span": 12,
      hide:true,
    },	  {
      "type": "input",
      "label": "对账日期",
      "prop": "reconDate",
      "span": 12,
      hide:true,
    },	  {
      "type": "input",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12
    },	  {
      "type": "input",
      "label": "最后更新时间",
      "prop": "updatedTime",
      "span": 12,
      hide:true,
    },	 /* {
      "type": "input",
      "label": "删除标记",
      "prop": "deletedFlag",
      "span": 12
    },	 */ {
      "type": "input",
      "label": "备注",
      "prop": "remark",
      "span": 12,
      hide:true,
    },	  {
      "type": "input",
      "label": "备用1",
      "prop": "reserve1",
      "span": 12,
      hide:true,
    },	  {
      "type": "input",
      "label": "备用2",
      "prop": "reserve2",
      "span": 12,
      hide:true,
    },	  {
      "type": "input",
      "label": "备用3",
      "prop": "reserve3",
      "span": 12,
      hide:true,
    },	  {
      "type": "input",
      "label": "备用4",
      "prop": "reserve4",
      "span": 12,
      hide:true,
    }  ]
}
