const processNodeDicData = [{
  label: '数据同步',
  value: '01'
}, {
  label: '通道对账',
  value: '02'
}, {
  label: '订单对账',
  value: '03'
}, {
  label: '账务统计',
  value: '04'
}, {
  label: '机构对账单生成',
  value: '05'
}, {
  label: '商户资金结算',
  value: '06'
}]

const processStatusDicData = [{
  label: '执行中',
  value: '01'
}, {
  label: '执行成功',
  value: '02'
}, {
  label: '执行失败',
  value: '03'
}, {
  label: '存在异常',
  value: '04'
}]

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
  menu:false,
  "column": [
	  {
      "label": "节点进度",
      "prop": "processNode",
      "type": "select",
      "span": 12,
      dicData: processNodeDicData,
      search:true,
      hide:true
    },{
      "label": "执行状态",
      "prop": "processStatus",
      "type": "select",
      "span": 12,
      dicData: processStatusDicData,
      search:true,
      hide:true
    },{
      "label": "执行日期",
      "prop": "reconDateArr",
      "span": 14,
      "type": "datetime",
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyy-MM-dd',
      search:true,
      searchRange: true,
      hide:true
    },{
      "label": "流程ID",
      "prop": "processId",
      "span": 12
    },{
      "label": "账单日期",
      "prop": "billDate",
      "span": 12
    },{
      "label": "执行日期",
      "prop": "reconDate",
      "span": 12
    },{
      "label": "执行开始时间",
      "prop": "startTime",
      "span": 12
    },{
      "label": "执行结束时间",
      "prop": "endTime",
      "span": 12
    },{
      "label": "当前流程节点",
      "prop": "processNode2",
      dicData: processNodeDicData,
      "span": 12
    },{
      "label": "执行结果",
      "prop": "processStatus2",
      dicData: processStatusDicData,
      "span": 12
    },{
      "label": "节点异常描述",
      "prop": "errorMsg",
      "span": 12
    }]
}
