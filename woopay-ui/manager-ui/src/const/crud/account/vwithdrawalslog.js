export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  labelWidth:130,
  viewBtn:true,
  searchLabelWidth:100,
  "column": [
	  {
      "type": "input",
      "label": "主键",
      "prop": "withdrawalsId",
      "span": 12,
        hide:true,
        display:false
    },	 {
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
      "label": "请求提现订单号",
      "prop": "reqWithdrawalsId",//
      "span": 12
    },
    {
      "type": "input",
      "label": "返回订单号",
      "prop": "refBackId",
      "span": 12
    },	{
      "type": "input",
      "label": "用户号",
      "prop": "bizUsrId",
      search: "true",
      "span": 12
    },	  {
      "type": "input",
      "label": "电子账簿 ID",
      "prop": "balanceAcctId",
      search: "true",
      "span": 12
    },
    {
      "type": "select",
      "label": "业务类型",
      "prop": "businessType",
      "span": 12,
      "dicUrl": '/admin/dict/type/business_type',
      search: "true"
    },	  {
      "type": "input",
      "label": "提现金额",
      "prop": "amount",
      "span": 12
    },
    {
      "type": "input",
      "label": "手续费",
      "prop": "feeAmount",
      "span": 12
    },
    {
      "type": "input",
      "label": "银行账户信息",
      "prop": "bankAcctInfo",
      "span": 12,
      display: false,
      hide: true
    },
    {
      "type": "select",
      "label": "提现状态",
      "prop": "status",
      "span": 12,
      search: "true",
      "dicUrl": '/admin/dict/type/withdrawals_status'
    },
    {
      "type": "input",
      "label": "查询标识",
      "prop": "queryFlag",
      "span": 12,
      "dicUrl": '/admin/dict/type/query_flag'
    },	  {
      "type": "input",
      "label": "通知标识",
      "prop": "notifyFlag",
      "span": 12,
      "dicUrl": '/admin/dict/type/notify_flag_vw'
    },
    {
      "type": "input",
      "label": "返回数据",
      "prop": "refBackData",
      "span": 12,
      hide: true

    },	  {
      "type": "input",
      "label": "错误码",
      "prop": "errCode",
      "span": 12
    },	  {
      "type": "input",
      "label": "错误信息",
      "prop": "errMessage",
      "span": 12,
      hide: true
    },	  {
      "type": "input",
      "label": "自定义参数",
      "prop": "metadata",
      "span": 12,
      hide: true,
      display: false
    },
    {
      "type": "date",
      "label": "提现日期",
      "prop": "txnDate",
      "span": 12,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyyMMdd'
    },
    {
      width: 150,
      label: '创建时间',
      prop: 'createdTime',
      type: 'date',
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      search: true,
      searchRange: true,
    },	  {
      "type": "datetime",
      "label": "更新时间",
      "prop": "updatedTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      hide: true

    }  ],
  group:[
    {
      icon:'el-icon-info',
      label: '银行账户信息',
      arrow:false,
      prop: 'group1',
      column: [{
        label: '姓名',
        prop: 'name',
        editDisabled: true,
        addDisplay: false
      }, {
        label: '开户银行编码',
        prop: 'bankCode',
        editDisabled: true,
        addDisplay: false
      },
        {
          label: '提现目标银行账号',
          prop: 'bankAcctNo',
          editDisabled: false,
          addDisplay:false
        },
        {
          label: '开户银行联行号',
          prop: 'bankBranchCode',
          editDisabled: true,
          addDisplay: false
        }]
    }
  ]
}
