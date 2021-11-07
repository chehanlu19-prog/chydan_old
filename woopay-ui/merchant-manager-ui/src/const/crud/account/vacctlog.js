export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "labelWidth":120 ,
  menuWidth:100,
  "column": [
	  {
      "type": "input",
      "label": "账务流水号",
      "prop": "acctId",
      "span": 12
    },	  {
      "type": "input",
      "label": "请求记账订单号",
      "prop": "reqAcctId",
      "span": 12
    },	  {
      "type": "select",
      "label": "业务系统",
      "prop": "bizSysId",
      "span": 12,
      props: {
        label: 'name',
        value: 'bizSysId'
      },
      "search": "true",
      "dicUrl": '/base/bizsysinfo/getSysIdName',
      dicMethod: 'get',
      dicFlag: true,
      "rules": [
        {
          required: true,
          message: '请选择业务系统',
        }
      ]
    },  {
      "type": "input",
      "label": "商户号",
      "prop": "bizUsrId",
      "span": 12,
      search: true
    },
    {
      "type": "date",
      "label": "记账日期",
      "prop": "acctDate",
      "span": 12,
      search: true,
      searchRange:true,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyyMMdd',
    },
    {
      "type": "select",
      "label": "记账类型",
      "prop": "acctType",
      "span": 12,
      "dicUrl": '/admin/dict/type/acct_ttype',
      search: "true"
    },	  {
      "type": "number",
      "label": "总金额",
      "prop": "totalAmount",
      "span": 12,
      precision:2,
      formatter: (row,value,label,column) => {
        label = parseFloat(value).toFixed(2);
        return label
      }
    },	  {
      "type": "number",
      "label": "手续费总额",
      "prop": "feeAmount",
      "span": 12,
      precision:2,
      formatter: (row,value,label,column) => {
        label = parseFloat(value).toFixed(2);
        return label
      }
    },	  {
      "type": "input",
      "label": "实收金额",
      "prop": "actualAmount",
      "span": 12,
      precision:2,
      formatter: (row,value,label,column) => {
        label = parseFloat(value).toFixed(2);
        return label
      }
    },	  {
      "type": "input",
      "label": "平台交易流水号",
      "prop": "srcTransId",
      "span": 12
    },	  {
      "type": "date",
      "label": "平台交易日期",
      "prop": "srcTransDate",
      "span": 12,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyyMMdd',
    },	  {
      "type": "input",
      "label": "支付通道流水号",
      "prop": "chnBackId",
      "span": 12
    },	  {
      "type": "datetime",
      "label": "支付成功时间",
      "prop": "chnBackTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyyMMddHHmmss',

    },	 {
      "type": "select",
      "label": "支付类型",
      "prop": "gateBankId",
      'props': {
        label: 'gateBankName',
        value: 'gateBankId'
      },
      "editDisabled":true,
      "span": 12,
      "search": "true",
      dicUrl: "/base/bizsysgatebankinfo/getBankName",
      "rules": [
        {
          required: true,
          message: '请选择支付类型',
        }
      ]
    }, {
      "type": "select",
      "label": "支付渠道",
      "prop": "gateChnId",
      "span": 12,
      "search": "false",
      "editDisabled":true,
      "dicUrl": '/admin/dict/type/gate_ghn_id',
      "rules": [
        {
          required: true,
          message: '请选择支付渠道',
        }
      ]
    },	 {
      "type": "select",
      "label": "账户路由",
      "prop": "acctRouteId",
      'props': {
        label: 'accountRouteName',
        value: 'accountRouteId'
      },
      "span": 12,
      "search": "true",
      dicUrl: "/base/vaccountrouteinfo/getAccountRouteName?bizSysId=",
      "rules": [
        {
          required: true,
          message: '请选择账户路由',
        }
      ]

    },  {
      "type": "select",
      "label": "记账状态",
      "prop": "status",
      "span": 12,
      "dicUrl": '/admin/dict/type/ord_acct_status'
    },	  {
      "type": "input",
      "label": "流程节点",
      "prop": "processNode",
      "span": 12,
      hide: true
    },	  {
      "type": "select",
      "label": "轮询标识",
      "prop": "queryFlag",
      "span": 12,
      "dicUrl": '/admin/dict/type/acct_query_flag'
    },	  {
      "type": "select",
      "label": "通知标识",
      "prop": "notifyFlag",
      "span": 12,
      "dicUrl": '/admin/dict/type/notify_flag'
    },	  {
      "type": "input",
      "label": "自定义参数",
      "prop": "metadata",
      "span": 12,
      hide: true
    },	  {
      "type": "datetime",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
    },	  {
      "type": "datetime",
      "label": "更新时间",
      "prop": "updatedTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      hide: true,
      display:false
    }  ]
}
