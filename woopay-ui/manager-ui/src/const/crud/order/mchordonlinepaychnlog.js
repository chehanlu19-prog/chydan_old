export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "labelWidth":130 ,
  detail:true,
  "column": [
	  {
      "type": "input",
      "label": "主键",
      "prop": "id",
      "span": 12,
        display:false
    },	  {
      "type": "select",
      "label": "业务系统",
      "prop": "bizSysId",
      "span": 12,
      hide:true,
      props: {
        label: 'name',
        value: 'bizSysId'
      },
      "editDisabled":true,
      "dicUrl": '/base/bizsysinfo/getSysIdName',
      dicMethod: 'get',
      dicFlag: true
    },  {
      "type": "input",
      "label": "商户号",
      "prop": "merchantId",
      "span": 12
    },	  {
      "type": "input",
      "label": "商户单流水号",
      "prop": "mchOrdId",
      "span": 12
    },
    {
      "type": "input",
      "label": "商户支付流水号",
      "prop": "mchPayOrdId",
      "span": 12
    },	  {
      "type": "input",
      "label": "渠道请求支付流水号",
      "prop": "chnReqPayOrdId",
      "span": 12
    },	 {
      "type": "number",
      "label": "订单金额",
      "prop": "ordAmt",
      precision:2,
      "span": 12
    },   {
      "type": "number",
      "label": "商户手续费",
      "prop": "feeAmt",
      "span": 12,
      precision:2
      ,hide:true
    },
    {
      "type": "number",
      "label": "渠道手续费",
      "prop": "channelFeeAmt",
      "span": 12,
      precision:2
      ,hide:true
    },
    {
      "type": "number",
      "label": "平台手续费",
      "prop": "platFeeAmt",
      "span": 12,
      precision:2
      ,hide:true
    },
    {
      "type": "number",
      "label": "商户实际到账金额",
      "prop": "mchActualAmt",
      "span": 12,
      precision:2
    },	 {
      "type": "select",
      "label": "交易状态",
      "prop": "txnStatus",
      "dicUrl": '/admin/dict/type/ord_txn_status',
      "span": 12
    },	  {
      "type": "select",
      "label": "网关银行",
      "prop": "gateBankId",
      'props': {
        label: 'gateBankName',
        value: 'gateBankId'
      },
      "span": 12,
      dicUrl: "/base/bizsysgatebankinfo/getBankName",

    },  {
      "type": "select",
      "label": "支付渠道",
      "prop": "gateChnId",
      "span": 12,
      "editDisabled":true,
      "dicUrl": '/admin/dict/type/gate_ghn_id'
    },	   {
      "type": "input",
      "label": "备注",
      "prop": "remark",
      "span": 12
    },	  {
      "type": "input",
      "label": "返回码",
      "prop": "respCode",
      "span": 12
    },	  {
      "type": "input",
      "label": "返回描述",
      "prop": "respMsg",
      "span": 12
    },
    {
      "type": "date",
      "label": "支付截至时间",
      "prop": "payEndTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyyMMddHHmmss',
    },	 {
      "type": "date",
      "label": "上游返回日期",
      "prop": "bankDate",
      "span": 12,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyyMMdd',
    },	  {
      "type": "input",
      "label": "上游返回流水",
      "prop": "bankSeqId",
      "span": 12
    },  {
      "type": "input",
      "label": "创建日期",
      "prop": "crtDate",
      "span": 12,
      display: false
    },	  {
      "type": "datetime",
      "label": "创建时间",
      "prop": "crtTime",
      format: 'yyyy-MM-dd HH:mm',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      "span": 12
    },	  {
      "type": "datetime",
      "label": "修改时间",
      "prop": "updTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
    }  ]
}
