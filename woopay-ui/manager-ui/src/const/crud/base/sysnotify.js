
export const tableOption = {
  border: true,
  index: true,
  indexLabel: '序号',
  stripe: true,
  menuAlign: 'center',
  searchMenuSpan:6,
  align: 'center',
  labelWidth:140,
  viewBtn:true,
  delBtn:true,
  searchLabelWidth:100,
  "column": [
	  {
      "type": "input",
      "label": "主键",
      "prop": "id",
      "span": 12,
        hide:true,
        display:false
    },	 {
      type: 'select',
      label: '业务系统',
      span: 12,
      display: true,
      parent: true,
      props: {
        label: 'name',
        value: 'bizSysId'
      },
      "editDisabled": true,
      prop:"bizSysId",
      dicMethod: 'get',
      dicFlag: true,
      search:true,
      dicUrl: '/base/bizsysinfo/getSysIdName',
      rules: [
        {
          required: true,
          message: '请选择业务类型'
        }
      ]
    },
    {
      "type": "select",
      "label": "通知类型",
      "prop": "notifyType",
      dicUrl: '/admin/dict/type/PAY_RESULT',
      "span": 12,
      editDisabled: true
    },
    {
      "type": "input",
      "label": "通知地址",
      "prop": "notifyUrl",
      "span": 12,
      rules: [
        {
          required: true,
          message: '请填写通知地址'
        }
      ]
    },
    {
      "type": "select",
      "label": "通知请求类型",
      "prop": "requestType",
      dicUrl: '/admin/dict/type/notify_requestType',
      "span": 12,
      rules: [
        {
          required: true,
          message: '请选择通知请求类型'
        }
      ]
    },	  {
      "type": "datetime",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12,
      "addDisplay": false ,
      "editDisplay": false
      , format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss'
    },	  {
      "type": "datetime",
      "label": "更新时间",
      "prop": "updatedTime",
      "span": 12,
      "addDisplay": false ,
      "editDisplay": false,
    format: 'yyyy-MM-dd HH:mm:ss',
    valueFormat: 'yyyy-MM-dd HH:mm:ss'
    }  ]
}
