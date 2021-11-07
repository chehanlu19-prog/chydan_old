export const tableOption = {
  "border": false,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "labelWidth":100 ,
  "maxHeight":"auto",
  "refreshBtn": false,
  "columnBtn": false,
  "searchBtn": false,
  delBtn:false,
  menu:false,
  page:false,
  "column": [
	  {
      "type": "input",
      "label": "主键",
      "prop": "id",
      "span": 12,
        hide:true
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
      dicFlag: true,
      "rules": [
        {
          required: true,
          message: '请选择业务系统',
        }
      ]
    },
    {
      "type": "input",
      "label": "商户请求订单号",
      "prop": "mchOrdId",
      "span": 12
    },
    {
      "type": "input",
      "label": "付款方用户号",
      "prop": "bizUsrId",
      "span": 12,
      hide:true
    },
    {"type": "input",
      "label": "商户号",
      "prop": "merchantId",
      "span": 12
    },
    {
      "type": "input",
      "label": "主单支付流水号",
      "prop": "masterOrdId",
      "span": 12
    },
    {
      "type": "input",
      "label": "主单请求订单号",
      "prop": "masterReqOrdId",
      "span": 12
    },
    {
      "type": "number",
      "label": "订单金额",
      "prop": "ordAmt",
      precision:2,
      "span": 12
    },
    {
      "type": "number",
      "label": "手续费",
      "prop": "feeAmt",
      "span": 12,
      precision:2
      ,hide:true
    },
    {
      "type": "number",
      "label": "通道手续费",
      "prop": "channelFeeAmt",
      precision:2,
      "span": 12,
      hide: true
    },	  {
      "type": "number",
      "label": "平台手续费",
      "prop": "platFeeAmt",
      precision:2,
      "span": 12,
      hide: true
    },	  {
      "type": "number",
      "label": "商户实际到账金额",
      "prop": "mchActualAmt",
      precision:2,
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "请求日期",
      "prop": "reqDate",
      "span": 12
      ,hide:true
    },	  {
      "type": "input",
      "label": "请求时间",
      "prop": "reqTime",
      "span": 12
      ,hide:true
    },	   {
      "type": "input",
      "label": "支付截至时间",
      "prop": "payEndTime",
      "span": 12
      ,hide:true
    },	 {
      "type": "select",
      "label": "交易状态",
      "prop": "txnStatus",
      "span": 12,
      "dicUrl": '/admin/dict/type/ord_txn_status',
      "rules": [
        {
          required: true,
          message: '请选择交易状态',
        }
      ]
    },	{
      "type": "select",
      "label": "网关银行",
      "prop": "gateBankId",
      'props': {
        label: 'gateBankName',
        value: 'gateBankId'
      },
      "editDisabled":true,
      "span": 12,
      dicUrl: "/base/bizsysgatebankinfo/getBankName",
      "rules": [
        {
          required: true,
          message: '请选择网关银行',
        }
      ]
    },		{
      "type": "select",
      "label": "支付渠道",
      "prop": "gateChnId",
      "span": 12,
      "editDisabled":true,
      "dicUrl": '/admin/dict/type/gate_ghn_id',
      "rules": [
        {
          required: true,
          message: '请选择支付渠道',
        }
      ]
    },	    {
      "type": "number",
      "label": "渠道成本",
      "prop": "chnCost",
      precision:2,
      "span": 12
      ,hide:true
    },	  {
      "type": "input",
      "label": "已退款次数",
      "prop": "refCnt",
      "span": 12

    },	  {
      "type": "number",
      "label": "已退款金额",
      "prop": "refAmt",
      precision:2,
      "span": 12,
      formatter: (row,value,label,column) => {
        label = parseFloat(value).toFixed(2);
        return label
      }
    },	  {
      "type": "input",
      "label": "付款账户",
      "prop": "settlePayAcct",
      "span": 12
    },	  {
      "type": "input",
      "label": "收款账户",
      "prop": "settleRecvAcct",
      "span": 12
    },	   {
      "type": "input",
      "label": "结算状态",
      "prop": "settleStatus",
      "span": 12
      ,hide:true
    },	  {
      "type": "input",
      "label": "结算日期",
      "prop": "settleDate",
      "span": 12
      ,hide:true
    },	  {
      "type": "input",
      "label": "记账状态",
      "prop": "acctStatus",
      "span": 12
      ,hide:true
    },	  {
      "type": "input",
      "label": "记账日期",
      "prop": "acctDate",
      "span": 12
      ,hide:true
    },	  {
      "type": "input",
      "label": "对账状态",
      "prop": "chkStatus",
      "span": 12
      ,hide:true
    },	  {
      "type": "input",
      "label": "对账日期",
      "prop": "chkDate",
      "span": 12
      ,hide:true
    },	  {
      "type": "input",
      "label": "备注",
      "prop": "remark",
      "span": 12
      ,hide:true
    },	  {
      "type": "input",
      "label": "返回码",
      "prop": "respCode",
      "span": 12
      ,hide:true
    },	  {
      "type": "input",
      "label": "返回描述",
      "prop": "respMsg",
      "span": 12
      ,hide:true
    },	 {
      "type": "input",
      "label": "是否已发送通知",
      "prop": "isNotify",
      "span": 12,
      hide: true
    }  ,
    {
      "type": "input",
      "label": "创建日期",
      "prop": "crtDate",
      "span": 12
      ,hide:true
    },	  {
      "type": "datetime",
      "label": "创建时间",
      "prop": "crtTime",
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      "span": 12
    },	  {
      "type": "input",
      "label": "修改时间",
      "prop": "updTime",
      "span": 12
      ,hide:true
    }  ]
}
