export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "labelWidth":120,
  "searchMenuSpan": 6,
  menuWidth:100,
  "column": [
	  {
      "type": "input",
      "label": "账务流水号",
      "prop": "refundId",
      "span": 12
    },	  {
      "type": "input",
      "label": "请求退款流水号",
      "prop": "reqRefundId",
      "span": 12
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
      "label": "用户号",
      "prop": "bizUsrId",
      search: true,
      "span": 12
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
    },
    {
      "type": "number",
      "label": "退款金额",
      "prop": "amount",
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
      "type": "input",
      "label": "支付通道订单号",
      "prop": "backSeqId",
      "span": 12
    },
    {
      "type": "select",
      "label": "记账状态",
      "prop": "status",
      "span": 12,
      search:true,
      "dicUrl": '/admin/dict/type/ord_acct_status'
    },
    {

      "type": "input",
      "label": "流程节点",
      "prop": "processNode",
      "span": 12,
      hide:true
    },	  {
      "type": "select",
      "label": "轮询标识",
      "prop": "queryFlag",
      "span": 12,
      "dicUrl": '/admin/dict/type/acct_query_flag'
    },
    {
      "type": "select",
      "label": "通知标识",
      "prop": "notifyFlag",
      "span": 12,
      "dicUrl": '/admin/dict/type/notify_flag'
    },
    {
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
      "type": "textarea",
      "label": "自定义参数",
      "prop": "metadata",
      "span": 12,
      hide: true,
      display:false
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
    }    ]
}
