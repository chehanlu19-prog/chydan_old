export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "refreshBtn": false,
  "columnBtn": false,
  "labelWidth":150 ,
  addBtn:false,
  editBtn:false,
  delBtn:false,
  detail:false,
  viewBtn:true,
  menuWidth:100,
  "column": [
	  {
      "type": "input",
      "label": "主键",
      "prop": "id",
      "span": 12,
        hide:true,
        display: false
    },	  {
      "type": "input",
      "label": "担保支付流水号",
      "prop": "acctConsumeId",
      "span": 12
    },	  {
      "type": "input",
      "label": "账务流水号",
      "prop": "acctId",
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
      "dicUrl": '/base/bizsysinfo/getSysIdName',
      dicMethod: 'get',
      dicFlag: true,
    },   {
      "type": "input",
      "label": "用户号",
      "prop": "bizUsrId",
      "span": 12
    },	  {
      "type": "number",
      "label": "交易金额",
      "prop": "amount",
      "span": 12,
      precision:2,
      formatter: (row,value,label,column) => {
        label = parseFloat(value).toFixed(2);
        return label
      }
    },	  {
      "type": "number",
      "label": "实收金额",
      "prop": "actualAmount",
      "span": 12,
      precision:2,
      formatter: (row,value,label,column) => {
        label = parseFloat(value).toFixed(2);
        return label
      }
    },	  {
      "type": "number",
      "label": "商户手续费金额",
      "prop": "feeAmount",
      "span": 12,
      precision:2,
      formatter: (row,value,label,column) => {
        label = parseFloat(value).toFixed(2);
        return label
      }
    },	  {
      "type": "input",
      "label": "付款电子账簿ID",
      "prop": "payBalanceAcctId",
      "span": 12,
      hide: true
    },	  {
      "type": "input",
      "label": "收款电子账簿ID",
      "prop": "recvBalanceAcctId",
      "span": 12,
      hide: true
    },	  {
      "type": "input",
      "label": "外部付款电子账簿 ID",
      "prop": "refPayBalanceAcctId",
      "span": 12,
      hide: true
    },	  {
      "type": "input",
      "label": "外部收款电子账簿 ID",
      "prop": "refRecvBalanceAcctId",
      "span": 12,
      hide: true
    },	   {
      "type": "select",
      "label": "支付类型",
      "prop": "gateBankId",
      'props': {
        label: 'gateBankName',
        value: 'gateBankId'
      },
      "editDisabled":true,
      "span": 12,
      dicUrl: "/base/bizsysgatebankinfo/getBankName",
    },
    {
      "type": "select",
      "label": "支付渠道",
      "prop": "gateChnId",
      "span": 12,
      "editDisabled":true,
      "dicUrl": '/admin/dict/type/gate_ghn_id',
    },
    {
      "type": "select",
      "label": "账户路由",
      "prop": "acctRouteId",
      'props': {
        label: 'accountRouteName',
        value: 'accountRouteId'
      },
      "span": 12,
      dicUrl: "/base/vaccountrouteinfo/getAccountRouteName?bizSysId=",
    },   {
      "type": "date",
      "label": "平台交易日期",
      "prop": "srcTransDate",
      "span": 12,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyyMMdd',
    },	  {
      "type": "input",
      "label": "平台交易流水号",
      "prop": "srcTransId",
      "span": 12
    },	  {
      "type": "input",
      "label": "支付通道订单号",
      "prop": "backSeqId",
      "span": 12
    },	  {
      "type": "datetime",
      "label": "支付成功时间",
      "prop": "backSeqTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyyMMddHHmmss',
    },	 {
      "type": "select",
      "label": "记账状态",
      "prop": "status",
      "span": 12,
      "dicUrl": '/admin/dict/type/ord_acct_status'
    },   {
      "type": "textarea",
      "label": "返回数据",
      "prop": "refBackData",
      "span": 12,
      hide: true,
      display: false
    },	  {
      "type": "input",
      "label": "返回订单号",
      "prop": "refBackId",
      "span": 12
    },	  {
      "type": "input",
      "label": "错误码",
      "prop": "errCode",
      "span": 12,
      hide: true
    },	  {
      "type": "textarea",
      "label": "错误信息",
      "prop": "errMessage",
      "span": 12,
      hide: true
    },	  {
      "type": "input",
      "label": "扩展字段",
      "prop": "extra",
      "span": 12,
      hide: true,
      display: false
    },	  {
      "type": "input",
      "label": "自定义参数",
      "prop": "metadata",
      "span": 12,
      hide: true,
      display: false
    },	  {
      "type": "datetime",
      "label": "记账日期",
      "prop": "acctDate",
      "span": 12,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyyMMdd',
    },	  {
      "type": "datetime",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
    },	  {
      "type": "input",
      "label": "更新时间",
      "prop": "updatedTime",
      "span": 12,hide: true,display: false
    } ]
}
