export const tableOption = {
  viewBtn: true,	//查看按钮
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "menuWidth":130,
  labelWidth:"140",
  "column": [
	  {
      "type": "input",
      "label": "订单编号",
      "prop": "orderId",
      "span": 12,
      hide:true
    },	 /* {
      "type": "input",
      "label": "父订单编号",
      "prop": "prntOrderId",
      "span": 12,
    },	 */ {
      "type": "input",
      "label": "外部订单编号",
      "prop": "outOrderId",
      "span": 12,
      search:true,
      searchLabelWidth:100,
    },	  {
      "type": "select",
      "label": "业务渠道",
      "prop": "bizChannel",
      "span": 12,
      'dicUrl': '/admin/dict/type/biz_channel',
      hide:true,
      display:false
    },	 {
      "type": "select",
      "label": "支付场景",
      "prop": "bizScenes",
      "span": 12,
      'dicUrl': '/admin/dict/type/biz_scenes',
      hide:true,
    },	{
      "type": "select",
      "label": "支付类型",
      "prop": "bizType",
      "span": 12,
      'dicUrl': '/admin/dict/type/biz_type',
    },	  {
      "type": "datetime",
      "label": "交易日期",
      "prop": "requestTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      startPlaceholder: '开始',
      endPlaceholder: '结束',
      search:true,
      searchRange: true,
      display:false
    }, /* {
      "type": "input",
      "label": "商户名称",
      "prop": "merchantName",
      "span": 12,
    },	*/	 /* {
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
    },*/		  {
      "type": "input",
      "label": "订单标题",
      "prop": "subject",
      "span": 12
    },  {
      "type": "input",
      "label": "订单总金额",
      "prop": "orderSumAmt",
      "span": 12
    },	   {
      "type": "select",
      "label": "支付状态",
      "prop": "orderStatus",
      "span": 12,
      search:true,
      'dicUrl': '/admin/dict/type/order_status',
    }, {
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
    },	/*  {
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
    },	 {
      "type": "input",
      "label": "订单应付金额",
      "prop": "orderPayAmt",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "分期规则编号",
      "prop": "ruleId",
      "span": 12,
      hide:true
    },	*/  {
      "type": "input",
      "label": "平台手续费",
      "prop": "platFeeAmt",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "渠道手续费",
      "prop": "galleryFeeAmt",
      "span": 12,
      hide:true
    },	  /*{
      "type": "input",
      "label": "商家到账金额",
      "prop": "merchantActualAmt",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "资金方垫资金额",
      "prop": "funderPayAmt",
      "span": 12,
      hide:true
    },	  {
      "type": "select",
      "label": "资金方垫资状态",
      "prop": "funderPayStatus",
      "span": 12,
      'dicUrl': '/admin/dict/type/funderPay_status',
      hide:true
    },	  {
      "type": "input",
      "label": "订单状态备注",
      "prop": "orderStatusDesc",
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
    },	  {
      "type": "input",
      "label": "订单超时时间",
      "prop": "payOrderOvertime",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "还款源订单号",
      "prop": "repayOriOrderId",
      "span": 12,
      hide:true
    },	*//*  {
      "type": "input",
      "label": "借据生成处理状态",
      "prop": "iouCreateStatus",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "落款处理状态",
      "prop": "chargeOffStatus",
      "span": 12,
      hide:true
    },*/	/*  {
      "type": "input",
      "label": "商品描述",
      "prop": "description",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "商户备用字段",
      "prop": "merchantRemark",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "ip及其他设备信息",
      "prop": "devcInfo",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "额度更新状态",
      "prop": "quotaUpdateStatus",
      "span": 12,
      hide:true
    },*/	  {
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
    },
    {
      "type": "input",
      "label": "客户编号",
      "prop": "customerId",
      "span": 12,
      search: true
      // hide:true
    },	  {
      "type": "input",
      "label": "客户名称",
      "prop": "customerName",
      "span": 12,
      hide:true
    },/*  {
      "type": "input",
      "label": "删除标记",
      "prop": "deletedFlag",
      "span": 12
    },	*/ /* {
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
    }  */]
}
