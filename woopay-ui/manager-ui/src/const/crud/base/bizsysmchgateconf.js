var rateVaild = (rule, value, callback) => {
    var reg = /^\w+$/;
    var pattern = new RegExp(reg);
    if (pattern.test(value)) {
        if(value.length>128){
            callback(new Error("长度不能超过128位！"));
        }else {
            callback();
        }
    } else {
        callback(new Error("只能输入数字、字母和下划线！"));
    }
};
export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "labelWidth": 100,
  "searchLabelWidth": 100,
  "column": [
    {
      "type": "input",
      "label": "",
      "prop": "id",
      "span": 12,
      "hide": true,
      "addDisplay": false,
      "editDisplay": false,
    },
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
      "editDisabled": true,
      "dicUrl": '/base/bizsysinfo/getSysIdName',
      "rules": [
        {
          required: true,
          message: '请选择业务系统',
        }
      ]
      , cascaderItem: ['gateBankId', 'routeId', 'accountRouteId'],
      dicFormatter: (res) => {
        return res.data;//返回字典的层级结构
      },
    },
    {
      "type": "select",
      "label": "业务类型",
      "prop": "bizType",
      "span": 12,
      "dicUrl": '/admin/dict/type/biz_type',
      "rules": [
        {
          required: true,
          message: '请选择业务类型',
        }
      ],
      "hide": false,
    },
      {
          "type": "select",
          "label": "应用类型",
          "prop": "appType",
          "span": 12,
          "dicUrl": '/admin/dict/type/apply_type',
          "rules": [
              {
                  required: true,
                  message: '请选择应用类型',
              }
          ]
      },
    {
      "type": "select",
      "label": "网关银行",
      "prop": "gateBankId",
      'props': {
        label: 'gateBankName',
        value: 'gateBankId'
      },
      cascaderIndex: 0,
      "editDisabled": true,
      "span": 12,
      "search": "true",
      dicUrl: "/base/bizsysgatebankinfo/getBankNameBySys?bizSysId={{bizSysId}}",
      "rules": [
        {
          required: true,
          message: '请选择网关银行',
        }
      ]
    },
    {
      "type": "select",
      "label": "路由编号",
      "prop": "routeId",
      'props': {
        label: 'routeName',
        value: 'routeId'
      },
      "span": 12,
      "search": "true",
      cascaderIndex: 1,
      dicUrl: "/base/bizsysrouteinfo/getRouteNameBySys?bizSysId={{bizSysId}}",
      "rules": [
        {
          required: true,
          message: '请选择路由编号',
        }
      ]
    },
    {
      "type": "select",
      "label": "账户路由",
      "prop": "accountRouteId",
      'props': {
        label: 'accountRouteName',
        value: 'accountRouteId'
      },
      cascaderIndex: 2,
      "span": 12,
      "search": "true",
      dicUrl: "/base/vaccountrouteinfo/getAccountRouteName?bizSysId={{bizSysId}}",
      "rules": [
        {
          required: true,
          message: '请选择账户路由',
        }
      ]

    },

    {
      "type": "input",
      "label": "业务费率",
      "prop": "rate",
      "span": 12,
      "rules": [
        {
          required: true,
          message: '请输入业务费率',
        }, {validator: rateVaild}
      ]
    },
      {
          "type": "radio",
          "label": "状态",
          "prop": "status",
          "span": 12,
          "search": "true",
          "dicUrl": '/admin/dict/type/biz_sys_status',
          "addDisplay": false,
      },
    {
      "type": "datetime",
      "label": "创建时间",
      "prop": "crtTime",
      "span": 12,
      "addDisplay": false,
      "editDisplay": false
      , format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyyMMdd HHmmss'
    },
    {
      "type": "datetime",
      "label": "修改时间",
      "prop": "updTime",
      "span": 12,
      "addDisplay": false,
      "editDisplay": false,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyyMMdd HHmmss'
    }]
}
