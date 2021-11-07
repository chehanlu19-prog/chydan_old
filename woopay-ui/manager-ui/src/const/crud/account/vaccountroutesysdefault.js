export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
    addBtn:false,
  "column": [
    {
      "type": "select",
      "label": "业务系统",
      "prop": "bizSysId",
      "span": 12,
      'props': {
        label: 'name',
        value: 'bizSysId'
      },
      "search": "true",
      "editDisabled":true,
      "dicUrl": '/base/bizsysinfo/getSysIdName',
      "rules": [
        {
          required: true,
          message: '请选择业务系统',
        }
      ]
      ,cascaderItem: ['accountRouteId'],
      dicFormatter:(res)=>{
        return res.data;//返回字典的层级结构
      },
    },
    {
        "type": "select",
        "label": "账户路由",
        "prop": "accountRouteId",
        'props': {
            label: 'accountRouteName',
            value: 'accountRouteId'
        },
        "span": 12,
        "search": "true",
        dicUrl: "/base/vaccountrouteinfo/getAccountRouteName?bizSysId={{key}}",
        "rules": [
            {
                required: true,
                message: '请选择账户路由',
            }
        ]

    },
    {
      "type": "input",
      "label": "自定义参数",
      "prop": "metadata",
      "span": 12,
      hide:true,
      display:false
    },	  {
      "type": "datetime",
      "label": "创建时间",
      "prop": "crtTime",
      "span": 12,
      "addDisplay": false ,
      "editDisplay": false,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
    },	  {
      "type": "datetime",
      "label": "更新时间",
      "prop": "updTime",
      "span": 12,
      "addDisplay": false ,
      "editDisplay": false,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
    }
    ]
}
