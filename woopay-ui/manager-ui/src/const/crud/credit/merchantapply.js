export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  addBtn:false,
  labelWidth:120,
  searchLabelWidth:100,
  "column": [
	  {
      "type": "input",
      "label": "编号",
      "prop": "merchantApplyId",
      "span": 12,
      hide:true,
      display:false
    },	  {
      "type": "input",
      "label": "进件请求编号",
      "prop": "reqApplyId",
      "span": 12,
      search:true
    },	  {
      "type": "input",
      "label": "商户号",
      "prop": "merchantNo",
      "span": 12,
      search: true,
    },	  {
      "type": "input",
      "label": "商户名称",
      "prop": "merchantName",
      "span": 12
    },	  {
      "type": "input",
      "label": "资金方系统",
      "prop": "funderSysNo",
      "span": 12,
      search: true
    },	  {
      "type": "input",
      "label": "账户系统",
      "prop": "acctSysNo",
      "span": 12,
      search: true
    },	  {
      "type": "input",
      "label": "账户信息",
      "prop": "acctInfo",
      "span": 12
    },	  {
      "type": "input",
      "label": "签约信息",
      "prop": "signInfo",
      "span": 12
    },	  {
      "type": "input",
      "label": "申请状态",
      "prop": "applyStatus",
      "span": 12,
      search: true
    },	  {
      "type": "datetime",
      "label": "申请时间",
      "prop": "applyTime",
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      "span": 12,
      search: true,
      searchRange: true
    },	  {
      "type": "input",
      "label": "创建时间",
      "prop": "crtTime",
      "span": 12
    },	  {
      "type": "input",
      "label": "修改时间",
      "prop": "updTime",
      "span": 12,
      hide: true
    }  ]
}
