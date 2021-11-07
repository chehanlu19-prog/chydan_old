export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  viewBtn:true,
  menu:true,
  "column": [
	  {
      "type": "input",
      "label": "主键",
      "prop": "userId",
      "span": 12,
        hide:true
    },	  {
      "type": "input",
      "label": "用户号",
      search:true,
      "prop": "bizUsrId",
      "span": 12
    },	  {
      "type": "input",
      "label": "用户名称",
      search:true,
      "prop": "refUsrName",
      "span": 12
    },	  {
      "type": "select",
      "label": "用户类型",
      "prop": "usrType",
      "span": 12,
      search:true,
      "dicUrl": '/admin/dict/type/user_type',
      "rules": [{
        required: true,
        message: '请选择用户类型',
        trigger: 'change'
      }]
    },
    {
      "type": "select",
      "label": "状态",
      "prop": "status",
      "span": 12,
      "dicUrl": '/admin/dict/type/biz_usr_status',
      search:true,
      "rules": [{
        required: true,
        message: '请选择状态',
        trigger: 'change'
      }]
    },	  {
      "type": "select",
      "label": "进件标识",
      "prop": "applyFlag",
      "span": 12,
      search:true,
      "dicUrl": '/admin/dict/type/apply_flag',
      "rules": [{
        required: true,
        message: '请选择进件标识',
        trigger: 'change'
      }]

    },
    {
      "type": "input",
      "label": "自定义参数",
      "prop": "metadata",
      "span": 12,
      hide: true
    },
    {
      "type": "datetime",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12
      , format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyyMMdd HHmmss'
    },	  {
      "type": "datetime",
      "label": "更新时间",
      "prop": "updatedTime",
      "span": 12
      ,  format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyyMMdd HHmmss'
    }  ]
}
