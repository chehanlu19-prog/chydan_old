export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "labelWidth":120,
  menuWidth:100,
  slot:true,
  "column": [
	  {
      "type": "input",
      "label": "主键",
      "prop": "refundRechargeId",
      "span": 12,
        hide:true,
        display:false
    },	  {
      "type": "input",
      "label": "账务流水号",
      "prop": "refundId",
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
      "type": "date",
      "label": "记账日期",
      "prop": "acctDate",
      "span": 12,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyyMMdd',
    },
    {
      "type": "input",
      "label": "用户号",
      "prop": "bizUsrId",
      "span": 12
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
    },
    {
      "type": "input",
      "label": "平台交易流水号",
      "prop": "srcTransId",
      "span": 12
    },
    {
      "type": "input",
      "label": "支付通道订单号",
      "prop": "backSeqId",
      "span": 12
    },
    {
      "type": "input",
      "label": "原渠道返回订单号",
      "prop": "oriRefBackId",
      "span": 12
    },
    {
      "type": "select",
      "label": "记账状态",
      "prop": "status",
      "span": 12,
      "dicUrl": '/admin/dict/type/ord_acct_status'
    },
    {
      "type": "select",
      "label": "重发标识",
      "prop": "retryFlag",
      "span": 12,
      "dicUrl": '/admin/dict/type/retry_flag'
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
      "label": "返回订单号",
      "prop": "refBackId",
      "span": 12
    },	  {
      "type": "textarea",
      "label": "返回数据",
      "prop": "refBackData",
      "span": 12,
      // slot: true,
      // 'formslot':true,
      hide:true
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
      "type": "textarea",
      "label": "自定义参数",
      "prop": "metadata",
      "span": 12,
      hide: true,
      display: false
    },
    {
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
    }   ]
}
