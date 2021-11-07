var validateAccountRouteId = (rule, value, callback) => {
	var reg = /^\w+$/;
	var pattern = new RegExp(reg);
	if (pattern.test(value)) {
		if(value.length>32){
			callback(new Error("长度不能超过32位！"));
		}else {
			callback();
		}
	} else {
		callback(new Error("只能输入数字、字母和下划线！"));
	}
};

var validate = (rule, value, callback) => {

		if(value.length>32){
			callback(new Error("长度不能超过32位！"));
		}else {
			callback();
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
  'delBtn':false,
  'submitBtn':false,
  "emptyBtn":true,
  'saveBtn':true,
  'cancelBtn':true,
  'dialogMenuPosition':'right',
  "labelWidth":120 ,
	detail:false,
  "searchLabelWidth":100,
	slot:true,
  "column": [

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
	  "editDisabled":true,
	  "dicUrl": '/base/bizsysinfo/getSysIdName',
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
      "label": "支付渠道",
      "prop": "gateChnId",
      "span": 12,
	  "search": "true",
	  "editDisabled":true,
	  "dicUrl": '/admin/dict/type/gate_ghn_id',
	  "rules": [
	    {
	      required: true,
	      message: '请选择支付渠道',
	    }
	  ]
    },	  
	{
      "type": "input",
      "label": "支付渠道名称",
      "prop": "gateChnName",
      "span": 12
    },	  
	{
      "type": "input",
      "label": "商户号",
      "prop": "mchId",
      "span": 12,
		"rules": [{
			required: true,
			message:"请填写appid"
		},
			{
				validator: validateAccountRouteId,trigger: 'blur'
			}]
	
    },	  
	{
      "type": "input",
      "label": "AppId",
      "prop": "appId",
      "span": 12,
	 "rules": [{
 		required: true,
 		message:"请填写appid"
 		},
 		{
		validator: validateAccountRouteId,trigger: 'blur'
		}]
	},
	{
      "type": "input",
      "label": "手续费率",
      "prop": "costRate",
      "span": 12,
	  "rules": [
	    {
	      required: true,
	      message: '请输入手续费率',
	    },
		  {
			  validator: validate,trigger: 'blur'
		  }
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
		format: 'yyyy-MM-dd HH:mm:ss',
		valueFormat: 'yyyy-MM-dd HH:mm:ss',
	  display: false
    },	  
	{
      "type": "datetime",
      "label": "修改时间",
      "prop": "updTime",
      "span": 12,
		format: 'yyyy-MM-dd HH:mm:ss',
		valueFormat: 'yyyy-MM-dd HH:mm:ss',
		display: false
    }
	,{
	  'type': 'ueditor',
	  'component': 'avue-ueditor',
	  "label": "参数域",
	  'prop': 'params',
	  'formslot':true,
	  'labelslot':true,
	  'errorslot':true,
		'slot': true,
		"span": 24,
	  "hide": true,
	  'display': true,
	   'options': {
	          action: '',
	          oss: '',
	          props: {},
	          ali: {},
	          qiniu: {}
	        }
	  //       ,
	  // "rules": [
	  //   {
	  //     required: true,
	  //     message: '请输入参数域',
	  //   }
	  // ]
	}
	]
}
