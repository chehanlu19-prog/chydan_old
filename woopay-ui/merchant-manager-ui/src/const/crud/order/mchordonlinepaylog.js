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
  "delBtn":false,
 "page":false,
  detail:true,
  "column": [
	//   {
    //   "type": "input",
    //   "label": "主键",
    //   "prop": "id",
    //   "span": 12,
    //     hide:true,
    //     display:false
    // },
    {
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
    },	  {
      "type": "input",
      "label": "主单流水号",
      "prop": "masterOrdId",
      "span": 12
    }, {
      "type": "input",
      "label": "商户单流水号",
      "prop": "mchOrdId",
      "span": 12
    },	  {
      "type": "input",
      "label": "收款人",
      "prop": "bizUsrId",
      "span": 12
    },
    {"type": "input",
      "label": "商户号",
      "prop": "merchantId",
      "span": 12
    },{
      "type": "number",
      "label": "订单金额",
      "prop": "ordAmt",
      precision:2,
      "span": 12
    },	   {
      "type": "number",
      "label": "手续费",
      "prop": "feeAmt",
      "span": 12,
      precision:2
    },	{
      "type": "datetime",
      "label": "请求日期",
      "prop": "txnDate",
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyyMMdd',
      "span": 12,
    },	  {
      "type": "datetime",
      "label": "请求时间",
      "prop": "txnTime",
      format: 'HH:mm:ss',
      valueFormat: 'HHmmss',
      "span": 12,
    },
    // {
    //   "type": "input",
    //   "label": "超时时间",
    //   "prop": "overTime",
    //   "span": 12,
    //   display: false
    // },
    {
      "type": "datetime",
      "label": "支付截至时间",
      "prop": "payEndTime",
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyyMMddHHmmss',
      "span": 12,
    }, {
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
      "rules": [
        {
          required: true,
          message: '请选择网关银行',
        }
      ],
    },	{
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
    },	  {
      "type": "input",
      "label": "渠道成本",
      "prop": "chnCost",
      "span": 12
    },	  {
      "type": "input",
      "label": "已退款次数",
      "prop": "refCnt",
      "span": 12
    },	 {
      "type": "number",
      "label": "已退款金额",
      "prop": "refAmt",
      precision:2,
      "span": 12,
      formatter: (row,value,label,column) => {
        label = parseFloat(value).toFixed(2);
        return label
      }
    },	 {
      "type": "select",
      "label": "对账状态",
      "prop": "chkStatus",
      "dicUrl": '/admin/dict/type/ord_chk_status',

      "span": 12
    },	 {
      "type": "select",
      "label": "记账状态",
      "prop": "acctStatus",
      "span": 12,
      "dicUrl": '/admin/dict/type/ord_acct_status',
    },	 {
      "type": "datetime",
      "label": "对账日期",
      "prop": "chkDate",
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyyMMdd',
      "span": 12
    },	  {
      "type": "input",
      "label": "结算状态",
      "prop": "settleStatus",
      "span": 12,
      hide: true
    },	  {
      "type": "input",
      "label": "结算日期",
      "prop": "settleDate",
      "span": 12,
      hide: true
    },	  {
      "type": "input",
      "label": "备注",
      "prop": "remark",
      "span": 12
    },	  {
      "type": "input",
      "label": "上游返回日期",
      "prop": "backDate",
      "span": 12,
      hide: true
    },	  {
      "type": "input",
      "label": "上游返回流水",
      "prop": "backSeqId",
      "span": 12,
      hide: true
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
    },	  {
      "type": "input",
      "label": "创建日期",
      "prop": "crtDate",
      "span": 12,
      hide: true
    },	   {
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
