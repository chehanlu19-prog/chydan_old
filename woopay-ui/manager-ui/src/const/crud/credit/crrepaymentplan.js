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
      "label": "编号",
      "prop": "repayPlanId",
      "span": 12
    },	  {
      "type": "input",
      "label": "借据号",
      "prop": "iouId",
      "span": 12,
      search:true,
    },	  {
      "type": "input",
      "label": "当前期数",
      "prop": "currentDay",
      "span": 12
    },  {
      "type": "input",
      "label": "客户编号",
      "prop": "customerId",
      "span": 12
    },	  {
      "type": "input",
      "label": "客户名称",
      "prop": "customerName",
      search:true,
      "span": 12
    },	 {
      "type": "select",
      "label": "商户名称",
      "prop": "merchantId",
      "span": 12,
      "dicUrl": '/core/coreorganinfo/selectDic?type=M',
      'props': {
        label: 'name',
        value: 'organId'
      },
      search:true,
    },  {
      "type": "input",
      "label": "计划还款金额",
      "prop": "planRepayAmt",
      "span": 12
    }, {
      "type": "datetime",
      "label": "计划还款日期",
      "prop": "planRepayDate",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      startPlaceholder: '开始',
      endPlaceholder: '结束',
      search:true,
      searchRange: true
    }, 		 {
      "type": "input",
      "label": "逾期天数",
      "prop": "overdueDay",
      "span": 12
    },	  {
      "type": "input",
      "label": "逾期金额",
      "prop": "overdueAmt",
      "span": 12
    },	 {
      "type": "select",
      "label": "还款状态",
      "prop": "repayStatus",
      "span": 12,
      search:true,
      'dicUrl': '/admin/dict/type/repay_status',
    },	 {
      "type": "input",
      "label": "实际还款日期",
      "prop": "actualRepayDate",
      "span": 12
    },	  {
      "type": "input",
      "label": "实际还款金额",
      "prop": "actualRepayAmt",
      "span": 12
    },	   {
      "type": "input",
      "label": "支付订单编号",
      "prop": "payOrderId",
      "span": 12,
       hide:true
    },	  {
      "type": "input",
      "label": "还款订单编号",
      "prop": "repayOrderId",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "退款订单编号",
      "prop": "refundOrderId",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "资方编号",
      "prop": "funderId",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "通道编号",
      "prop": "galleryId",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "币种",
      "prop": "currency",
      "span": 12,
      hide:true
    },	 {
      "type": "input",
      "label": "还款提醒开始时间",
      "prop": "repayRemingStartTime",
      "span": 12,
      hide:true
    },	   {
      "type": "input",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "修改时间",
      "prop": "updatedTime",
      "span": 12,
      hide:true
    }  ]
}
