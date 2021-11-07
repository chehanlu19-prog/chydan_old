export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
	"labelWidth":120 ,
	"searchLabelWidth":120,
	"submitBtn":false,
	"emptyBtn":false,
	"detail":true,
  "column": [
	  {
      "type": "input",
      "label": "主键",
      "prop": "id",
      "span": 12,
        display: false
    },
    {
      "type": "select",
      "label": "业务系统",
      "prop": "bizSysId",
      "span": 12,
      props: {
        label: 'name',
        value: 'bizSysId'
      },
      "search": "true",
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
      "label": "收款方用户号",
      "prop": "bizUsrId",
      "span": 12
    },	  {
      "type": "input",
      "label": "退款主单流水号",
      "prop": "refOrdId",
      "span": 12
    },	  {
      "type": "input",
      "label": "请求退款单号",
      "prop": "reqRefOrdId",
      "span": 12
    },
    // {
    //   "type": "input",
    //   "label": "交易类型",
    //   "prop": "txnType",
    //   "span": 12
    // },
    {
      "type": "number",
      "label": "退款金额",
      "prop": "refAmt",
      "span": 12,
      precision:2,
    },
    {
      "type": "select",
      "label": "交易状态",
      "prop": "txnStatus",
      "span": 12,
      search: "true",
      "dicUrl": '/admin/dict/type/ord_txn_status',
      "rules": [
        {
          required: true,
          message: '请选择交易状态',
        }
      ]
    },
    {
      "type": "input",
      "label": "原支付订单号",
      "prop": "orgPayOrdId",
      "span": 12
    },	  {
      "type": "input",
      "label": "原请求订单号",
      "prop": "orgReqOrdId",
      "span": 12
    },	  {
      "type": "input",
      "label": "返回码",
      "prop": "respCode",
      "span": 12
    },	  {
      "type": "input",
      "label": "返回信息",
      "prop": "respMsg",
      "span": 12
    },
    {
      "type": "select",
      "label": "记账状态",
      "prop": "acctStatus",
      "dicUrl": '/admin/dict/type/ord_acct_status',
      "span": 12,
      hide: true
    },
    {
      "type": "datetime",
      "label": "记账日期",
      "prop": "acctDate",
      "span": 12,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyy-MM-dd',
    },	  {
      "type": "input",
      "label": "记账流水",
      "prop": "acctSeqId",
      "span": 12
    },	  {
      "type": "input",
      "label": "退款来源",
      "prop": "source",
      "span": 12
    },	  {
      "type": "datetime",
      "label": "上游返回日期",
      "prop": "bankDate",
      "span": 12,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyy-MM-dd',
    },	  {
      "type": "input",
      "label": "上游返回流水",
      "prop": "bankSeqId",
      "span": 12
    },
    {
      "type": "select",
      "label": "网关银行",
      "prop": "gateBankId",
      'props': {
        label: 'gateBankName',
        value: 'gateBankId'
      },
      "span": 12,
      dicUrl: "/base/bizsysgatebankinfo/getBankName",
      "rules": [
        {
          required: true,
          message: '请选择网关银行',
        }
      ],
      hide:true
    },
    {
      "type": "select",
      "label": "网关渠道",
      "prop": "gateChnId",
      "span": 12,
      "editDisabled":true,
      "dicUrl": '/admin/dict/type/gate_ghn_id',
      "rules": [
        {
          required: true,
          message: '请选择网关渠道',
        }
      ]
    },
    {
      "type": "datetime",
      "label": "创建日期",
      "prop": "crtDate",
      "span": 12,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyy-MM-dd',
      search: "true",
      display: false
    },	  {
      "type": "datetime",
      "label": "创建时间",
      "prop": "crtTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
    },	  {
      "type": "datetime",
      "label": "修改时间",
      "prop": "updTime",
      "span": 12,
      "hide":true,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
    }  ]
}
