export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  editBtn:false,
  addBtn:false,
  delBtn:false,
  menu:false,
  "column": [
	  {
      "type": "input",
      "label": "主键",
      "prop": "id",
      "span": 12,
        hide:true,
        display:false
    },	  {
      "type": "select",
      "label": "对账事件",
      "prop": "eventId",
      "span": 12,
      props: {
        label: 'eventName',
        value: 'eventId'
      },
      "search": "true",
      "dicUrl": '/recon/boaevent/getBoaEventName',
      dicMethod: 'get',
      dicFlag: true,
      "rules": [
        {
          required: true,
          message: '请选择对账事件',
        }
      ]
    },  {
      "type": "input",
      "label": "流程编号",
      "prop": "processId",
      "span": 12,
      hide: true
    },	  {
      "type": "date",
      "label": "对账日期",
      "prop": "boaDate",
      "span": 12,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyyMMdd',
      hide: true
    },	  {
      "type": "input",
      "label": "支付差错对账总笔数",
      "prop": "payErrorBoaCnt",
      "span": 12
    },	  {
      "type": "input",
      "label": "支付差错对账总金额",
      "prop": "payErrorBoaAmt",
      "span": 12
    },	  {
      "type": "input",
      "label": "退款差错对账总笔数",
      "prop": "refErrorBoaCnt",
      "span": 12
    },	  {
      "type": "date",
      "label": "退款差错对账总金额",
      "prop": "refErrorBoaAmt",
      "span": 12
    },	  {
      "type": "daterange",
      "label": "统计时间",
      "prop": "statisticsTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      search: "true",
      searchRange:true,
      hide: true
    }  ]
}
