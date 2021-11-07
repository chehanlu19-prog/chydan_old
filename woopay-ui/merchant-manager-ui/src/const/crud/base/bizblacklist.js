import {checkBizUser} from "@/api/base/bizblacklist";

var validateBizUser=(rule, value, callback) =>{
  if (window.boxType === 'edit') callback()
  checkBizUser(Object.assign({
    bizUserId:value
  })).then(response => {
    const result = response.data.data
    if (!result) {
      callback(new Error('该业务用户编号不存在！'))
    } else {
      callback()
    }
  })
}

export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "labelWidth":120 ,
  "searchLabelWidth":100,
  "column": [
	  {
      "type": "input",
      "label": "主键",
      "prop": "id",
      "span": 12,
        hide:true,
        display:false,
    },	{
      "type": "input",
      "label": "业务用户编号",
      "prop": "bizUserId",
      "span": 12,
      search: true,
      "editDisabled": true,
      rules: [
        {
          required: true,
          message: '业务用户编号不能为空',
          trigger: "blur"
        },{validator: validateBizUser,
          trigger: 'blur'}
      ]
    },	 {
      type: 'select',
      label: '业务系统',
      span: 12,
      display: true,
      parent: true,
      "editDisabled": true,
      props: {
        label: 'name',
        value: 'bizSysId'
      },
      prop:"bizSysId",
      dicMethod: 'get',
      dicFlag: true,
      search:true,
      dicUrl: '/payment/bizsysinfo/getSysIdName',
      rules: [
        {
          required: true,
          message: '请选择业务系统',
          trigger: 'blur'
        }
      ]
    },    {
      "type": "radio",
      "label": "状态",
      "prop": "status",
      "span": 12,
      props: {
        label: 'label',
        value: 'value'
      },
      rules: [
        {
          required: true,
          message: '请选择状态'
        }
      ],
      value: '1',
      "addDisplay": false,
      "dicUrl": '/admin/dict/type/biz_sys_status',
},
    {
      "type": "input",
      "label": "操作员",
      "prop": "createdUserId",
      "span": 12,
      "addDisplay": false,
      "editDisplay":false,
      'props': {
        label: 'label',
        value: 'value'
      },
      dicUrl: "/admin/user/userInfo/getSelect",
    },	  {
      "type": "datetime",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12,
      "addDisplay": false,
      "editDisplay":false
    , format: 'yyyy-MM-dd HH:mm:ss',
    valueFormat: 'yyyyMMdd HHmmss'
    },	  {
      "type": "datetime",
      "label": "更新时间",
      "prop": "updatedTime",
      "span": 12,
      "addDisplay": false,
      "editDisplay":false ,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyyMMdd HHmmss'
    }  ]
}
