export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  viewBtn:true,
  editBtn:false,
  delBtn:false,
  addBtn:false,
  labelWidth:142,
  searchLabelWidth:100,
  "column": [
	  {
      "type": "input",
      "label": "主键",
      "prop": "id",
      "span": 12,
        hide:true,
        display: false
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
      "editDisabled":true,
      "dicUrl": '/base/bizsysinfo/getSysIdName',
      dicMethod: 'get',
      dicFlag: true,
      "rules": [
        {
          required: true,
          message: '请选择业务系统',
        }
      ]
    },   {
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
    },
    {
      "type": "input",
      "label": "流程编号",
      "prop": "processId",
      "span": 12,
      hide: true
    },	  {
      "type": "date",
      "label": "账单日期",
      "prop": "boaDate",
      "span": 12,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyyMMdd',
      search: "true",
      searchRange:true
    },	  {
      "type": "input",
      "label": "支付对账总金额",
      "prop": "payTotalAmount",
      "span": 12
    },	  {
      "type": "input",
      "label": "支付对账总笔数",
      "prop": "payTotalCount",
      "span": 12
    },	   {
      "type": "input",
      "label": "退款对账总金额",
      "prop": "refundTotalAmount",
      "span": 12
    },	  {
      "type": "input",
      "label": "退款对账总笔数",
      "prop": "refundTotalCount",
      "span": 12
    },	   {
      "type": "input",
      "label": "",
      "prop": "metadata",
      "span": 12,
      hide: true
    },	  {
      "type": "input",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12,
      hide: true,
      display:false
    },	  {
      "type": "input",
      "label": "更新时间",
      "prop": "updatedTime",
      "span": 12,
      hide: true,
      display:false
    }  ]
}
