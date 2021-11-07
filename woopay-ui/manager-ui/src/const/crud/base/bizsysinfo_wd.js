import {getObjBySystemId} from '@/api/base/bizsysinfo'

var validateBizSysId = (rule, value, callback) => {
  getObjBySystemId(value).then(response => {
    if (window.boxType === 'edit') callback()
    const result = response.data.data
    if (result !== null) {
      callback(new Error('业务系统编号已经存在！'))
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
  "column": [
	  // {
	  //   "type": "input",
	  //   "label": "主键",
	  //   "prop": "id",
	  //   "span": 12,
	  // "addDisplay": false,
	  // "hide": true,
	  // "editDisplay": false
	  // },	  
	  	  {
      "type": "input",
      "label": "系统编号",
      "prop": "bizSysId",
      "span": 12,
	  "editDisabled": true,
      rules: [{
        required: true,
        message: '请输入系统编号',
        trigger: 'blur'
      },{validator: validateBizSysId, trigger: 'blur'}]
      
    },	  {
      "type": "input",
      "label": "系统名称",
      "prop": "name",
      "span": 12,
	  rules: [{
	    required: true,
	    message: '请输入系统名称',
	    trigger: 'blur'
	  }],
    },	  {
      "type": "select",
	  "dicUrl": '/admin/dict/type/biz_sys_type',
      "label": "系统类型",
      "prop": "type",
      "span": 12,
	  rules: [{
	    required: true,
	    message: '请选择业务系统类型',
	    trigger: 'change'
	  }]
    },	  {
      "type": "input",
      "label": "排序",
      "prop": "sort",
      "span": 12
    },	  {
      "type": "input",
      "label": "创建时间",
      "prop": "crtTime",
      "span": 12,
	  "editDisplay": false,
	  "addDisplay": false
    },	  {
      "type": "input",
      "label": "修改时间",
      "prop": "updTime",
      "span": 12,
	  "addDisplay": false,
	  "editDisplay": false
    },	 
	{
		"type": "select",
		"dicUrl": '/admin/dict/type/biz_sys_status',
		"label": "状态",
		"prop": "status",
		"addDisplay": false,
		"span": 12,
		rules: [{
		required: true,
		message: '请选择业务系统状态',
		trigger: 'change'
	}]
	}]
    // },	  {
    //   "type": "input",
    //   "label": "父节点ID",
    //   "prop": "parentId",
    //   "span": 12
    // },	  {
    //   "type": "input",
    //   "label": "",
    //   "prop": "tenantId",
    //   "span": 12
    // }  ]
}
