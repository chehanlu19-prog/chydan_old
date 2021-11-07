export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  menu:false,
  "menuAlign": "center",
  refreshBtn: true,
  showClomnuBtn: false,
  searchSize: 'mini',
  "align": "center",
  "searchMenuSpan": 6,
  addBtn: false,
  editBtn: false,
  delBtn:false,
  "column": [
	  {
      "type": "input",
      "label": "事件编号",
      "prop": "id",
      "span": 12
    },	  {
      "type": "select",
      "label": "事件类型",
      "prop": "type",
      "span": 12,
      dicUrl: '/admin/dict/type/biz_event_type',
      search:true
    },	  {
      "type": "input",
      "label": "事件标题",
      "prop": "title",
      "span": 12,
      search: true
    },	  {
      "type": "input",
      "label": "服务ID",
      "prop": "serviceId",
      search: true,
      "span": 12
    },	  {
      "type": "input",
      "label": "主机地址",
      "prop": "remoteAddr",
      "span": 12
    },	  {
      "type": "input",
      "label": "请求路径",
      "prop": "requestUri",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "请求方法",
      "prop": "method",
      "span": 12,
      hide:true,
    },	  {
      "type": "input",
      "label": "执行参数",
      "prop": "params",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "异常信息",
      "prop": "exception",
      "span": 12
    },	  {
      width: 150,
      label: '创建时间',
      prop: 'crtTime',
      type: 'datetime',
      format: 'yyyy-MM-dd HH:mm',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      search: true,
      searchRange: true,
    },	  {
      "type": "input",
      "label": "更新时间",
      "prop": "updTime",
      "span": 12,
      hide:true
    }  ]
}
