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
      "label": "借据号",
      "prop": "iouId",
      "span": 12
    },	 {
      "type": "input",
      "label": "支付订单编号",
      "prop": "payOrderNo",
      "span": 12
    },	  {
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
    },	  {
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
    },	/*  {
      "type": "input",
      "label": "商户名称",
      "prop": "merchantName",
      "span": 12,
    },	  */ {
      "type": "input",
      "label": "资方名称",
      "prop": "funderName",
      "span": 12
    },	/*{
      "type": "input",
      "label": "资方编号",
      "prop": "funderId",
      "span": 12
    },	*/   {
      "type": "input",
      "label": "收单通道名称",
      "prop": "galleryName",
      "span": 12
    },	  {
      "type": "input",
      "label": "收单通道编号",
      "prop": "galleryId",
      "span": 12,
       hide:true
    },	  {
      "type": "datetime",
      "label": "借款日期",
      "prop": "borrowDate",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      startPlaceholder: '开始',
      endPlaceholder: '结束',
      search:true,
      searchRange: true
    },	  {
      "type": "input",
      "label": "借款金额",
      "prop": "borrowAmt",
      "span": 12
    },	  {
      "type": "input",
      "label": "逾期总额",
      "prop": "overdueTotalAmt",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "币种",
      "prop": "currency",
      "span": 12,
      hide:true
    },	{
      "type": "input",
      "label": "放款日期",
      "prop": "loanDate",
      "span": 12,
      hide:true
    },		  {
      "type": "select",
      "label": "借据状态",
      "prop": "billStatus",
      "span": 12,
      'dicUrl': '/admin/dict/type/bill_status',
      hide:true
    },	  {
      "type": "select",
      "label": "记账状态",
      "prop": "acctStatus",
      "span": 12,
      'dicUrl': '/admin/dict/type/acct_status',
      hide:true
    },	  {
      "type": "input",
      "label": "还款金额",
      "prop": "repayAmt",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "还款次数",
      "prop": "repayNum",
      "span": 12,
      hide:true
    },
    {
      "type": "input",
      "label": "还款总期数",
      "prop": "repayTotalNum",
      "span": 12,
      hide:true
    },
    {
      "type": "input",
      "label": "用途",
      "prop": "purpose",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "备用字段",
      "prop": "remark",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "计划还款开始时间",
      "prop": "planRepayStartTime",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "计划还款结束时间",
      "prop": "planRepayEndTime",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "实际还款开始时间",
      "prop": "actualRepayStartTime",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "实际还款结束时间",
      "prop": "actualRepayEndTime",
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
    },	/*  {
      "type": "input",
      "label": "删除标记",
      "prop": "deleteFlag",
      "span": 12
    }*/  ]
}
