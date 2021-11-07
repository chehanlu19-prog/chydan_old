export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  labelWidth:142,
  addBtn:false,
  editBtn:false,
  slot:true,
  "column": [
	  {
      "type": "input",
      "label": "主键ID",
      "prop": "id",
      "span": 12,
        hide: true,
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
    },    {
      "type": "select",
      "label": "对账事件",
      "prop": "eventId",
      "span": 12,
      props: {
        label: 'eventName',
        value: 'eventId'
      },
      "dicUrl": '/recon/boaevent/getBoaEventName',
      dicMethod: 'get',
      dicFlag: true,
      "rules": [
        {
          required: true,
          message: '请选择对账事件',
        }
      ]
    },	  {
      "type": "input",
      "label": "流程编号",
      "prop": "processId",
      "span": 12,
    },	  {
      "type": "input",
      "label": "订单编号",
      "prop": "orderId",
      "span": 12
    },	  {
      "type": "select",
      "label": "订单类型",
      "prop": "orderType",
	  "dicUrl": '/admin/dict/type/boa_order_status',
      "span": 12
    },	  {
      "type": "input",
      "label": "订单金额",
      "prop": "orderAmount",
      "span": 12
    },	  {
      "type": "select",
      "label": "订单状态",
      "prop": "orderStatus",
      "dicUrl": '/admin/dict/type/ord_txn_status',
      "span": 12
    },	  {
      "type": "date",
      "label": "对账日期",
      "prop": "boaDate",
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyyMMdd',
      "span": 12
    },	  {
      "type": "select",
      "label": "对账状态",//（0-初始状态 1-对账成功 2-资金不符 3-状态不一 4-单边账单 ）
      "prop": "boaStatus",
      "span": 12,
	  "dicUrl": '/admin/dict/type/boa_status',
	  "rules": [
	    {
	      required: true,
	      message: '请选择对账状态',
	    }
	  ]
    },	  {
      "type": "input",
      'formslot':true,
      'labelslot':true,
      'errorslot':true,
      'slot': true,
      "label": "对账数据明细",
      "prop": "platOrderData",
      "span": 12,
      hide:true
    },	  {
      'type': 'input',
      'formslot':true,
      'labelslot':true,
      'errorslot':true,
      'slot': true,
      "label": "外部账单数据明细",
      "prop": "outOrderData",
      "span": 12,
      hide: true
    },	  {
      "type": "input",
      "label": "自定义参数",
      "prop": "metadata",
      "span": 12,
      hide:true,
      display:false
    },	  {
      "type": "date",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss'
    },	  {
      "type": "date",
      "label": "更新时间",
      "prop": "updatedTime",
      "span": 12,
      hide: true,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss'
    }  ]
}
