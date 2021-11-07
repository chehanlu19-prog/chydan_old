import {getObjBySystemId} from '@/api/base/bizsysinfo'
// var validateBizSysId = (rule, value, callback) => {
//   getObjBySystemId(value).then(response => {
//     if (window.boxType === 'edit') callback()
//     const result = response.data.data
//     if (result !== null) {
//       callback(new Error('系统编号已经存在！'))
//     } /* else if( ){
// 		callback(new Error('请输入数字！'))
// 	} */else {
//       callback()
//     }
//   })
// }
var validateBizSysId = (rule, value, callback) => {
	var reg = /^\w+$/;
	var pattern = new RegExp(reg);
	if(pattern.test(value)) {
		getObjBySystemId(value).then(response =>{
			if (window.boxType === 'edit') callback()
			const result = response.data.data
			if (result !== null) {
				if(result.status=='D'){
					callback(new Error('该业务系统编号已存在历史信息中！'))
				}else {
					callback(new Error('该业务系统编号已经存在！'))
				}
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
  // 'viewBtn':true,
	delBtn:false,
  "labelWidth":100 ,
  "searchLabelWidth":100, 
  "column": [
	  {
      "type": "input",
      "label": "",
      "prop": "id",
      "span": 12,
	  "hide":true,
	  "addDisplay": false,
	  "editDisplay": false,
	  
    },	  
	{
      "type": "input",
      "label": "业务系统",
      "prop": "bizSysId",
      "span": 12,
	  "maxlength": 32,
	  "search": "true",
	  "editDisabled": true,
		rules: [{
		  required: true,
		  message: '请输入业务系统编号',
		  trigger: 'blur'
		},{
		validator: validateBizSysId, 
		trigger: 'blur'}]
	
	  
    },	  
	{
      "type": "input",
      "label": "系统名称",
      "prop": "name",
      "span": 12,
	  "search": "true",
	  "maxlength": 64,
	  //'searchFilterable':true,可搜索
	  rules: [{
	    required: true,
	    message: '请输入业务系统名称',
	    trigger: 'blur'
	  }]
	  	
    },	  
	{
      "type": "select",
      "label": "系统类型",
      "prop": "type",
      "span": 12,
	 // "hide":true,
	 "search": "true",
	  "addDisplay": true,
	  "editDisplay":true,
	  "dicUrl": '/admin/dict/type/biz_sys_type',
	  "rules": [{
	    required: true,
	    message: '请选择业务系统类型',
	    trigger: 'change'
	  }]
	  
    },	 
	
	{
		"label": "创建时间",
		"prop": "crtTime",
		"span": 12,
		'type':'datetime',
		'searchSpan':12,
		'searchRange':true,
		'search':false,	
		"addDisplay": false,
		"editDisplay":false
		, format: 'yyyy-MM-dd HH:mm:ss',
		valueFormat: 'yyyyMMdd HHmmss'
    },	  
	{
      "label": "修改时间",
      "prop": "updTime",
      "span": 12,
	  'type':'datetime',
	  'searchSpan':12,
	  'searchRange':true,
	  'search':false,
	  "addDisplay": false,
	  "editDisplay":false
		, format: 'yyyy-MM-dd HH:mm:ss',
		valueFormat: 'yyyyMMdd HHmmss'
    },	 
	{
		"type": 'radio',
		"label": "状态",
		"prop": "status",
		"span": 12,
		//"search": "true",
		"addDisplay": false,
		"editDisplay":true,
		"dicUrl": '/admin/dict/type/biz_sys_status',	
    },	 
	//页面上不显示
	{
	  "type": "input",
	  "label": "排序",
	  "prop": "sort",
	  "span": 12,
	  "hide":true,
	  "addDisplay": false ,
	  "editDisplay": false,
	}, 	
	{
      "type": "input",
      "label": "父节点ID",
      "prop": "parentId",
      "span": 12,
	  "hide":true,
	  "addDisplay": false ,
	  "editDisplay": false,
	  
    },	  
	{
      "type": "input",
      "label": "租户ID",
      "prop": "tenantId",
      "span": 12,
	  "hide":true,
	  "addDisplay": false ,
	  "editDisplay": false,
	  
    } ]
}
