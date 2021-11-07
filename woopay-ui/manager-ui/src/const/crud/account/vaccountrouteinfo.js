import {getObj} from '@/api/account/vaccountrouteinfo'
var validateAccountRouteId = (rule, value, callback) => {
	var reg = /^\w+$/;
	var pattern = new RegExp(reg);
	if(pattern.test(value)) {
		getObj(value).then(response =>{
			if (window.boxType === 'edit') callback()
			const result = response.data.data
			if (result !== null) {
			  callback(new Error('该编号已经存在！'))
			} else {
			  callback()
			}
		})
	}else{
		callback(new Error('只能输入数字、字母和下划线！'))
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
  labelWidth:120,
  searchLabelWidth:100,
  "column": [
	  {
      "type": "input",
      "label": "账户路由编号",
      "prop": "accountRouteId",
        search: "true",
        maxlength: 32,
      "span": 12,
		"editDisabled": true,
		rules: [{
		  required: true,
		  message: '请输入账户路由编号',
		  trigger: 'blur'
		},{
		validator: validateAccountRouteId,
		trigger: 'blur'}]
    },	  {
      "type": "input",
      "label": "账户路由名称",
      search: "true",
      "maxlength": 128,
      "prop": "accountRouteName",
      "span": 12
    },
    {
      "type": "select",
      "label": "业务系统",
      "prop": "bizSysId",
      "span": 12,
      props: {
        label: 'name',
        value: 'bizSysId'
      },
      "search": "true",
      // cascaderItem: ['accountSysId'],
      "editDisabled":true,
      "dicUrl": '/base/bizsysinfo/getSysIdName',
      dicFormatter:(res)=>{
        return res.data;//返回字典的层级结构
      },
      dicMethod: 'get',
      dicFlag: true,
      "rules": [
        {
          required: true,
          message: '请选择业务系统',
        }
      ]
    },
    {
      "type": "select",
      "label": "账户系统",
      "prop": "accountSysId",
      "span": 12,
      props: {
        label: 'accountSysName',
        value: 'accountSysId'
      },
      "search": "true",
      "editDisabled":true,
      "dicUrl": '/base/vaccountsysteminfo/accountSysSelect/getAccountSystemName?accountSysId=',
      dicMethod: 'get',
      dicFlag: true,
      "rules": [
        {
          required: true,
          message: '请选择业务系统',
        }
      ]
    },
    {
      "type": "number",
      "label": "优先级",
      "prop": "priority",
      "span": 12,
	  "controls": true,
	  "minRows": 1,
	  "maxRows": 10,
      value: '1',
      rules: [{
        required: true,
        message: '请输入优先级',
        trigger: 'blur'
      }],
    },   {
      "type": "input",
      "label": "服务名",
      "prop": "service",
      "span": 12,
      maxlength: 256,
    },	  {
      "type": 'radio',
      "label": "状态",
      "prop": "status",
      "span": 12,
      "search": "true",
      "addDisplay": false,
      "editDisplay":true,
      "dicUrl": '/admin/dict/type/biz_sys_status',
    },
    {
      "type": "input",
      "label": "自定义参数",
      "prop": "metadata",
      "addDisplay": false ,
      "editDisplay": false,
      hide:true,
      "span": 12
    },	  {
      "type": "datetime",
      "label": "创建时间",
      "prop": "crtTime",
      "span": 12,
      "addDisplay": false ,
      "editDisplay": false
      , format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyyMMdd HHmmss'
    },	  {
      "type": "datetime",
      "label": "更新时间",
      "prop": "updTime",
      "span": 12,
      "addDisplay": false ,
      "editDisplay": false
      , format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyyMMdd HHmmss'
    }  ]
}
