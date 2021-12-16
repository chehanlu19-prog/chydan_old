import {checkName} from "@/api/core/corepaymethinfo";

var validateName = (rule, value, callback) => {
  if (window.boxType === 'edit') callback()
  let name = /^[\u4E00-\u9FA5A-Za-z0-9_]+$/
  if (value && (!(name).test(value))) {
    callback(new Error('请输入中文、英文、数字包括下划线'))
  } else {
    if(value.length>32){
      callback(new Error("长度不能超过32位！"));
    }else {
      var data={payMethName:value}
      checkName(data).then(response =>{
        // if (window.boxType === 'edit') callback()
        const result = response.data.data
        if (result) {
          callback(new Error('该名称已经存在！'))
        } else {
          callback()
        }
      })
    }
  }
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
      "label": "支付方式",
      "prop": "payMethId",
      "span": 12,
      addDisplay:true,
      "rules": [
        {
          required: true,
          message: '请输入支付方式',
        }
      ],
      editDisabled:true
    },
    {
      "type": "input",
      "label": "支付方式名称",
      "prop": "payMethName",
      "span": 12,
      "rules": [
        {
          required: true,
          message: '请输入支付方式名称',
        },
        {
          validator: validateName,
          trigger: 'blur'}
      ]
    },
    {
      "type": "select",
      "label": "状态",
      "prop": "status",
      "span": 12,
      "dicUrl": '/admin/dict/type/pay_meth_status',
      search:true,
      rules: [
        {
          required: true,
          message: '请选择状态',
        }
      ]
    },
    {
      "type": "input",
      "label": "删除标记",
      "prop": "deletedFlag",
      "span": 12,
      display:false,
      hide:true
    },
    {
      "type": "datetime",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12,
      display: false,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
    },
    {
      "type": "datetime",
      "label": "修改时间",
      "prop": "updatedTime",
      "span": 12,
      display: false,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
    }
    ]
}
