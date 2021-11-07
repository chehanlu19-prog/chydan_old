export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  viewBtn:true,
  labelWidth:180,
  searchLabelWidth:100,
  "column": [
	  {
      "type": "input",
      "label": "绑定账户ID",
      "prop": "settleAcctId",
      "span": 12,
        hide:true,
        display: false
    },	  {
      "type": "input",
      "label": "业务用户号",
      "prop": "bizUsrId",
      "span": 12,
      search: true
    },	  {
      "type": "select",
      "label": "账户类型",
      "prop": "acctType",
      "span": 12,
      "dicUrl": '/admin/dict/type/acct_type',
      search:true,
      "rules": [{
        required: true,
        message: '请选择银行账户类型',
        trigger: 'change'
      }]
    },	  {
      "type": "input",
      "label": "外部账户系统",
      "prop": "refSysId",
      "span": 12
    },	  {
      "type": "input",
      "label": "用户号(外部)",
      "prop": "refSysUserId",
      "span": 12,
      search: true
    },	  {
      "type": "input",
      "label": "外部账户系统绑定账户ID",
      "prop": "refSettleAcctId",
      "span": 12,
      hide: true,
      display: false
    },	  {
      "type": "select",
      "label": "银行账户类型",
      "prop": "bankAcctType",
      "span": 12,
      "dicUrl": '/admin/dict/type/bank_acct_type',
      search:true,
      "rules": [{
        required: true,
        message: '请选择银行账户类型',
        trigger: 'change'
      }]
    },	  {
      "type": "input",
      "label": "开户银行编码",
      "prop": "bankCode",
      "span": 12
    },	  {
      "type": "input",
      "label": "开户银行省市编码",
      "prop": "bankAddressCode",
      "span": 12
    },	  {
      "type": "input",
      "label": "开户银行联行号",
      "prop": "bankBranchCode",
      "span": 12
    },	  {
      "type": "input",
      "label": "银行账号",
      "prop": "bankAcctNo",
      "span": 12
    },	  {
      "type": "input",
      "label": "户名",
      "prop": "bankAcctName",
      "span": 12
    },	  {
      "type": "input",
      "label": "自定义参数",
      "prop": "metadata",
      "span": 12,
      hide: true,
      display:false
    },	  {
      "type": "select",
      "label": "状态",
      "prop": "status",
      "span": 12,
      "dicUrl": '/admin/dict/type/settle_status',
      search:true,
      "rules": [{
        required: true,
        message: '请选择状态',
        trigger: 'change'
      }]

    },	  {
      "type": "datetime",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12
      , format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyyMMdd HHmmss',
      hide: true
    },	  {
      "type": "datetime",
      "label": "更新时间",
      "prop": "updatedTime",
      "span": 12
      , format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyyMMdd HHmmss',
      hide: true
    }  ]
}
