export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  addBtn:false,
  editBtn:false,
  menu:false,
  "column": [
	  {
      "type": "input",
      "label": "主键",
      "prop": "id",
      "span": 12,
        hide:true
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
      "prop": "merchantId",
      "span": 12,
    },	  {
      "type": "input",
      "label": "提现金额",
      "prop": "withdrawalAmt",
      "span": 12
    },	  {
      "type": "input",
      "label": "提现次数",
      "prop": "withdrawalCnt",
      "span": 12
    },	  {
      "type": "input",
      "label": "提现手续费",
      "prop": "withdrawalFee",
      "span": 12
    },	  {
      "type": "daterange",
      "label": "提现日期",
      "prop": "withdrawalDate",
      "span": 12,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyyMMdd',
      search: true,
      searchRange: true
    },	  {
      "type": "daterange",
      "label": "统计时间",
      "prop": "statisticsTime",
      "span": 12,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyyMMdd',
    }  ]
}
