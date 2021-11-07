export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "labelWidth":140 ,
  "searchLabelWidth":100,
  "detail":false,
  "column": [
	    {
      "type": "input",
      "label": "申请编号",
      "prop": "applyId",
      "span": 12,
	  "search": "true",
    },

     {
        "type": "input",
            "label": "请求申请编号",
            "prop": "reqApplyId",
            "span": 12,
         search: "true"
    },
          {
        "type": "input",
            "label": "返回申请编号",
            "prop": "resApplyId",
            "span": 12,
              search: "true"
    },
    {
        "type": "select",
            "label": "用户类型",
            "prop": "userType",
            "span": 12,
            "search": "true",
            "dicUrl": '/admin/dict/type/user_type',
    },
    {
        "type": "select",
            "label": "业务系统",
            "prop": "bizSysId",
            "span": 12,
            "props": {
            label: 'name',
                value: 'bizSysId'
        },
        "search": "true",
            "editDisabled":true,
            "dicUrl": '/base/bizsysinfo/getSysIdName',
            "dicMethod": 'get',
            "dicFlag": true,
            "rules": [
            {
                required: true,
                message: '请选择业务系统',
            }
        ]
    },
    {
        "type": "input",
            "label": "业务用户号",
            "prop": "bizUserId",
            "span": 12
    },
    {
        "type": "select",
            "label": "申请结果",
            "prop": "applyResult",
            "span": 12,
            "search": "true",
            "dicUrl": '/admin/dict/type/apply_result',

    },
    {
        "type": "select",
            "label": "通知状态",
            "prop": "notifyStatus",
            "span": 12,
            "search": "true",
            "dicUrl": '/admin/dict/type/notify_status',
    },
    {
        "type": "input",
            "label": "自定义参数",
            "prop": "metadata",
            "hide":true,
            "span": 12
    },
    {
        "type": "daterange",
            "label": "创建时间",
            "prop": "createdTime",
            "span": 12,
            "format": 'yyyy-MM-dd HH:mm:ss',
            "valueFormat": 'yyyy-MM-dd HH:mm:ss',
        search: "true",
        searchRange: true
    },
    {
        "type": "datetime",
            "label": "修改时间",
            "prop": "updatedTime",
            "span": 12,

            format: 'yyyy-MM-dd HH:mm:ss',
            valueFormat: 'yyyy-MM-dd HH:mm:ss',
        hide: true
    }]
}
