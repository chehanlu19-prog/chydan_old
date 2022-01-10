export const tableOption = {
  viewBtn: true,	//查看按钮
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "menuWidth":100,
  labelWidth:"140",
  "column": [
	  {
      "type": "input",
      "label": "分账记录编号",
      "prop": "splitId",
      search:true,
      "span": 12
    },	  {
      "type": "input",
      "label": "所属订单编号",
      "prop": "orderId",
      search:true,
      "span": 12
    },	  {
      "type": "input",
      "label": "所属调整订单编号",
      "prop": "adjustId",
      search:true,
      "span": 12
    },	  {
      "type": "select",
      "label": "分账类型",
      "prop": "splitType",
      'dicUrl': '/admin/dict/type/split_type',
      search:true,
      "span": 12
    },	  {
      "type": "input",
      "label": "付款方编号",
      "prop": "pyerNo",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "付款方账号",
      "prop": "pyerId",
      "span": 12
    },	  {
      "type": "input",
      "label": "付款方名称",
      "prop": "pyerName",
      "span": 12
    },	  {
      "type": "input",
      "label": "收款方编号",
      "prop": "pyeeNo",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "收款方账号",
      "prop": "pyeeId",
      "span": 12
    },	  {
      "type": "input",
      "label": "收款方名称",
      "prop": "pyeeName",
      "span": 12
    },	  {
      "type": "input",
      "label": "分账金额",
      "prop": "splitAmt",
      "span": 12
    },	  {
      "type": "select",
      "label": "分账状态",
      "prop": "splitStatus",
      'dicUrl': '/admin/dict/type/split_status',
      search:true,
      "span": 12
    },	  {
      "type": "input",
      "label": "对账状态",
      "prop": "reconStatus",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "对账日期",
      "prop": "reconDate",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "返回码",
      "prop": "respCode",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "返回描述",
      "prop": "respMsg",
      "span": 12,
      hide:true
    },	  {
      "type": "datetime",
      "label": "交易日期",
      "prop": "createdTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      startPlaceholder: '开始',
      endPlaceholder: '结束',
      search:true,
      searchRange: true
    },	  {
      "type": "input",
      "label": "最后更新时间",
      "prop": "updatedTime",
      "span": 12,
      hide:true
    },	/*  {
      "type": "input",
      "label": "删除标记",
      "prop": "deletedFlag",
      "span": 12,
    },	*/  {
      "type": "input",
      "label": "备注",
      "prop": "remark",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "备用1",
      "prop": "reserve1",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "备用2",
      "prop": "reserve2",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "备用3",
      "prop": "reserve3",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "备用4",
      "prop": "reserve4",
      "span": 12,
      hide:true
    }  ]
}
