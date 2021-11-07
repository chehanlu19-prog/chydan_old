export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "detail":true,
  "labelWidth":100 ,
  "searchLabelWidth":100,
  "column": [
	  {
      "type": "input",
      "label": "唯一主键",
      "prop": "id",
      "span": 12,
	  "hide":true,
	  "display": false
    },	  {
      "type": "input",
      "label": "申请id",
      "prop": "applyId",
      "span": 12
    },	   {
      "type": "input",
      "label": "手机号码",
      "prop": "mobileNumber",
      "span": 12
    },	   {
      "type": "input",
      "label": "短信验证码",
      "prop": "smsCode",
      "span": 12
    },	  {
      "type": "input",
      "label": "交易授权码",
      "prop": "password",
      "span": 12
    },
    {
      "type": "textarea",
      "label": "绑定账户信息",
      "prop": "settleAcct",
      "span": 12
    },
    {
      "type": "textarea",
      "label": "证件信息",
      "prop": "idCard",
      "span": 12
    },	{
      "type": "input",
      "label": "自定义参数",
      "prop": "metadata",
      "span": 12,
	  "hide":true,
	  "display": false
    }  ]
}
