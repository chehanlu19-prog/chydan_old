export const tableOption = {
  lazy:true,
  rowKey:'refundId',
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
      "label": "退款订单号",
      "prop": "refundId",
      "span": 12,
      search:true,
      width:200,
    },	  {
      "type": "input",
      "label": "父订单编号",
      "prop": "prntRefundId",
      "span": 12,
      hide:false,
      width:130,
    },	  {
      "type": "input",
      "label": "外部退款订单号",
      "prop": "outRefundId",
      "span": 12,
      search:true,
      width:130,
    },	   {
      "type": "input",
      "label": "退款源订单号",
      "prop": "refundOriOrderId",
      "span": 12,
      width:130,
    },	 {
      "type": "datetime",
      "label": "交易日期",
      "prop": "reqTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      startPlaceholder: '开始',
      endPlaceholder: '结束',
      search:true,
      searchRange: true
    },	  {
      "type": "input",
      "label": "操作者",
      "prop": "operatorName",
      "span": 12
    },	{
      "type": "input",
      "label": "门店编号",
      "prop": "storeId",
      "span": 12,
      search:true
    },	  {
      "type": "input",
      "label": "门店名称",
      "prop": "storeName",
      "span": 12,
      search:true
    },  {
      "type": "input",
      "label": "操作来源",
      "prop": "source",
      "span": 12,
      'dicUrl': '/admin/dict/type/refund_source',
      hide:true
    },	  {
      "type": "input",
      "label": "订单总金额",
      "prop": "orderSumAmt",
      "span": 12
    },	  {
      "type": "input",
      "label": "订单应退金额",
      "prop": "orderShRefundAmt",
      "span": 12
    },	  {
      "type": "select",
      "label": "退款状态",
      "prop": "refundStatus",
      "span": 12,
      search:true,
      'dicUrl': '/admin/dict/type/refund_status',
    }, /* {
      "type": "input",
      "label": "商户编号",
      "prop": "merchantId",
      "span": 12,
      hide:true
    },*/	{
      "type": "select",
      "label": "商户名称",
      "prop": "merchantId",
      "span": 12,
      "dicUrl": '/core/coreorganinfo/selectDic?type=M',
      'props': {
        label: 'name',
        value: 'organId'
      },
      hide:true
    },	  {
      "type": "input",
      "label": "客户编号",
      "prop": "customerId",
      "span": 12,
      // hide:true
      search: true
    },	  {
      "type": "input",
      "label": "客户名称",
      "prop": "customerName",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "资金方编号",
      "prop": "funderId",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "资金方名称",
      "prop": "funderName",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "支付通道编号",
      "prop": "galleryId",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "币种",
      "prop": "currency",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "通道手续费",
      "prop": "galleryFeeAmt",
      "span": 12,
      hide:true
    },		  {
      "type": "input",
      "label": "订单状态备注",
      "prop": "refundStatusDesc",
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
    },	 /* {
      "type": "input",
      "label": "落账处理状态",
      "prop": "chargeOffStatus",
      "span": 12,
      hide:true
    },	*/  {
      "type": "input",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "最后更新时间",
      "prop": "updatedTime",
      "span": 12,
      hide:true
    },	 /* {
      "type": "input",
      "label": "删除标记",
      "prop": "deletedFlag",
      "span": 12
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
