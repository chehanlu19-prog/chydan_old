const dicDataObj = {
  orderType:[{
    label: '支付',
    value: '00'
  }, {
    label: '退款',
    value: '01'
  }, {
    label: '充值',
    value: '02'
  }, {
    label: '提现',
    value: '03'
  }, {
    label: '分账',
    value: '04'
  }, {
    label: '放款',
    value: '05'
  }, {
    label: '还款',
    value: '06'
  }],
  missType:[{
    label: '我方多',
    value: '00'
  }, {
    label: '他方多',
    value: '01'
  }, {
    label: '不一致',
    value: '02'
  }],
  handlerStatus:[{
    label: '待处理',
    value: '00'
  }, {
    label: '处理中',
    value: '01'
  }, {
    label: '处理成功',
    value: '02'
  }, {
    label: '处理失败',
    value: '03'
  }, {
    label: '无需处理',
    value: '04'
  }]
}
export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "menuWidth":140,
  labelWidth:"140",
  addBtn:false,
  editBtn:false,
  delBtn:false,
  "column": [
    {
      "label": "订单号",
      "prop": "orderId",
      "type": "input",
      "span": 12,
      search:true
    },
    {
      "label": "订单类别",
      "prop": "orderType",
      "type": "select",
      "span": 12,
      dicData: dicDataObj.orderType,
      search:true
    },
    {
      "label": "流程编号",
      "prop": "processId",
      "type": "input",
      "span": 12,
      search:true,
      hide:true
    },{
      "label": "对账日期",
      "prop": "reconDateArr",
      "span": 14,
      "type": "datetime",
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyy-MM-dd',
      search:true,
      searchRange: true,
      hide:true
    },{
      "label": "异常编号",
      "prop": "galleryDtlErrId",
      "type": "input",
      "span": 12,
      search:true
    },
    {
      "label": "机构编号",
      "prop": "merchantId",
      "span": 12
    },
    {
      "label": "机构名称",
      "prop": "merchantName",
      "span": 12
    },
    {
      "label": "对账日期",
      "prop": "reconDate",
      "span": 12
    },
    {
      "label": "差错类型",
      "prop": "missType",
      "span": 12,
      dicData: dicDataObj.missType
    },{
      "label": "处理状态",
      "prop": "handlerStatus",
      "span": 12,
      "type": "select",
      dicData: dicDataObj.handlerStatus,
      search:true
    },{
      "label": "处理结果",
      "prop": "handlerStatus2",
      "span": 12,
      dicData: dicDataObj.handlerStatus
    },{
      "label": "机构编号",
      "prop": "organId",
      "type": "input",
      "span": 12,
      search:true,
      hide:true
    }]
}
