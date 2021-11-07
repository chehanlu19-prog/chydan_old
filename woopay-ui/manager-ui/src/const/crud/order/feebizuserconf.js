export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "labelWidth":120 ,
  "column": [
	  {
      "type": "input",
      "label": "主键id",
      "prop": "id",
      "span": 12,
        hide:true,
        "addDisplay": false,
        "editDisplay": false,
        display: false

    },	  {
      "type": "input",
      "label": "业务用户号",
      "prop": "bizUsrId",
      "span": 12,
      disabled:true,
      rules: [
        {
          required: true,
          message: '请输入用户号',
          trigger: 'blur'
        }
      ]
    },
    {
      type: 'select',
      label: '业务系统',
      span: 12,
      display: true,
      parent: true,
      props: {
        label: 'name',
        value: 'bizSysId'
      },
      prop:"bizSysId",
      dicMethod: 'get',
      dicFlag: true,
      dicUrl: '/base/bizsysinfo/getSysIdName',
      editDisabled:true,
      rules: [
        {
          required: true,
          message: '业务系统编号不能为空'
        }
      ]
    },{
      "type": "select",
      "label": "手续费类型",
      "prop": "type",
      "span": 12,
      editDisabled:true,
      value:"A",
      "dicUrl": '/admin/dict/type/fee_usr_type',
      rules: [
        {
          required: true,
          message: '请选择手续费类型',
          trigger: 'blur'
        }
      ]
    },
    {
      "type": "select",
      "label": "费项",
      "prop": "feeType",
      "span": 12,
      editDisabled:true,
      value:"00",
      "dicUrl": '/admin/dict/type/feetype_conf',
      rules: [
        {
          required: true,
          message: '请选择费项',
          trigger: 'blur'
        }
      ]
    },{
      "type": "input",
      "label": "计费公式",
      "prop": "formula",
      "span": 12,
      rules: [
        {
          required: true,
          message: '请输入计费公式',
          trigger: 'blur'
        }
      ]
    },	 {
      "type": "input",
      "label": "费率",
      "prop": "rate",
      "span": 12,
      rules: [
        {
          required: true,
          message: '请输入费率',
          trigger: 'blur'
        }
      ]
    },	   {
      "type": "input",
      "label": "自定义参数",
      "prop": "metadata",
      "span": 12,
      display: false,
      hide: true
    },	 {
      "type": "radio",
      "label": "状态",
      "prop": "status",
      "span": 12,
      "dicUrl": '/admin/dict/type/route_status',
      rules: [
        {
          required: true,
          message: '请选择状态',
          trigger: 'blur'
        }
      ]
    },	 {
      "type": "datetime",
      "label": "创建时间",
      "prop": "crtTime",
      "span": 12
      , format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyyMMdd HHmmss',
      editDisplay: false,
      addDisplay: false,
      display: false
    },	  {
      "type": "datetime",
      "label": "更新时间",
      "prop": "updTime",
      "span": 12
      , format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyyMMdd HHmmss',
      editDisplay: false,
      addDisplay: false,
      display: false
    }  ]
}
