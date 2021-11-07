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
  "column": [
	  {
      "type": "input",
      "label": "主键",
      "prop": "id",
      "span": 12,
        hide:true,
        display:false
    },	   {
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
    },   {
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
    },  {
      "type": "date",
      "label": "账单日期",
      "prop": "boaDate",
      "span": 12,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyyMMdd'
    },	  {
      "type": "input",
      "label": "详情",
      "prop": "param",
      "span": 12,
      hide:true
    },	  {
      "type": "select",
      "label": "状态",
      "prop": "state",
      "span": 12,
      search:true,
      "dicUrl": '/admin/dict/type/boa_task_status',
      "rules": [{
        required: true,
        message: '请选择状态',
        trigger: 'change'
      }]
    },	  {
      "type": "input",
      "label": "用户名",
      "prop": "userName",
      "span": 12,
      hide:true
    },	  {
      "type": "date",
      "label": "创建时间",
      "prop": "createTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss'
    },	  {
      "type": "date",
      "label": "更新时间",
      "prop": "updateTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss'
    }  ]
}
