import {getDetails} from '@/api/base/bizsysmchinfo'


var validateid= (rule, value, callback) => {
  getDetails(value).then(response => {
    if (window.boxType === 'edit') callback()
    const result = response.data.data
    if (result !== null) {
      callback(new Error('商户号已经存在'))
    } else {
      callback()
    }
  })
}

export const tableOption = {
  border: true,
  index: true,
  indexLabel: '序号',
  stripe: true,
  menuAlign: 'center',
  searchMenuSpan:6,
  align: 'center',
  "column": [

    //   {
    //   "type": "select",
    //   "label": "业务系统ID",
    //   "prop": "bizSysId",
    //   "span": 12
    // },
    {
      type: 'select',
      label: '业务系统编号',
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
      rules: [
        {
          required: true,
          message: '业务系统编号不能为空'
        }
      ]
    },
    // {
    //   "type": "input",
    //   "label": "业务系统编号",
    //   "prop": "bizSysId",
    //   "span": 12,
    //   rules: [
    //     {
    //       required: true,
    //       message: '业务系统编号不能为空',
    //       trigger: 'blur'
    //     }
    //   ]
    // },
    {
      "type": "input",
      "label": "商户编号",
      "prop": "bizMchId",
      "span": 12,
      search:true,
      editDisabled: true,
      rules: [
        {
          required: true,
          message: '商户编号不能为空',
          trigger: 'blur'
        }
        ,{validator: validateid, trigger: 'blur'}
      ]

    },	  {
      "type": "input",
      "label": "商户名称",
      "prop": "bizMchName",
      "span": 12,
      search: true,
      rules: [
        {
          required: true,
          message: '商户名称不能为空',
          trigger: 'blur'
        }
      ]

    },	 {
      "label": "状态",
      "prop": "status",
      "span": 12,
      "type": 'select',
      "dicUrl": '/admin/dict/type/route_status',
      search: true,
      rules: [
        {
          required: true,
          message: '请选择状态',
          trigger: 'blur'
        }
      ]
    },	  {
      "type": "input",
      "label": "商户扩展属性",
      "prop": "params",
      "span": 12,
      rules: [
        {
          required: true,
          message: '商户扩展属性不能为空'
        }
      ]
    },	  {
      "type": "input",
      "label": "创建时间",
      "prop": "crtTime",
      "span": 12,
      "hide":true,
      "addDisplay": false,
      "editDisabled": true
    },	 {
      "type": "input",
      "label": "修改时间",
      "prop": "updTime",
      "span": 12,
      "hide":true,
      "addDisplay": false,
      "editDisplay": false
    }
  ]
}
