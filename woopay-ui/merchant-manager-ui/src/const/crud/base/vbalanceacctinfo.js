export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  labelWidth:180,
  viewBtn:true,
  "searchLabelWidth":160,
  "column": [
    {
      "type": "input",
      "label": "",
      "prop": "subBalanceAcctId",
      "span": 12,
      hide: true,
      display: false
    },	  {
      "type": "input",
      "label": "电子账簿 id",
      "prop": "balanceAcctId",
      "span": 12,
      search: true
    },	  {
      "type": "input",
      "label": "业务用户号",
      "prop": "bizUserId",
      "span": 12
    },	  {
      "type": "input",
      "label": "外部系统号",
      "prop": "refSysId",
      "span": 12,
      hide: true,
      display: false
    },	{
      "type": "input",
      "label": "外部账户电子账簿号",
      "prop": "refBalanceAcctNo",
      "span": 12,
      search: true
    },	  {
      "type": "input",
      "label": "外部账户用户号",
      "prop": "refSysUserId",
      "span": 12,
      search: true
    },	  {
      "type": "input",
      "label": "外部账户系统电子账簿ID",
      "prop": "refBalanceAcctId",
      "span": 12,
      hide: true,
      display: false
    },	   {
      "type": "input",
      "label": "可提现余额",
      "prop": "settledAmount",
      "span": 12,
    },	  {
      "type": "input",
      "label": "在途余额",
      "prop": "pendingAmount",
      "span": 12,
    },	  {
      "type": "input",
      "label": "不可用余额",
      "prop": "expensingAmount",
      "span": 12,
    },	  {
      "type": "select",
      "label": "状态",
      "prop": "status",
      "span": 12,
      "dicUrl": '/admin/dict/type/balance_acc_status',
      rules: [{
        required: true,
        message: '请输入账簿状态',
        trigger: 'blur'
      }],
      search:true
    },	  {
      "type": "input",
      "label": "自定义参数",
      "prop": "metadata",
      "span": 12,
      hide: true,
      display:false
    },	  {
      "type": "daterange",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12
      ,search: true
      ,searchRange: true
      , format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss'
    },	  {
      "type": "datetime",
      "label": "更新时间",
      "prop": "updatedTime",
      "span": 12
      , format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      hide: true
    }  ]
}
