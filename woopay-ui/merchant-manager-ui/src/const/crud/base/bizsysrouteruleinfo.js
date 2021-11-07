var validateMinAmt= (rule, value, callback) => {
	var reg =/^([-+]?\d{0,12})(\.\d{2})?$/;
	var pattern = new RegExp(reg);
	if (pattern.test(value)) {
		// if(value.length>32){
			// callback(new Error("长度不能超过32位！"));
		// }else {
			callback();
		// }
	} else {
		callback(new Error("请填入正确的金额,整数不超过12位保留两位小数！"));
	}
}
// var validateMaxAmt= (rule, value, callback) => {
// 	var reg =/^([-+]?\d{0,12})(\.\d{2})?$/;
// 	var pattern = new RegExp(reg);
// 	if (pattern.test(value)) {
// 		if(value<this.form.minAmt){
// 			callback(new Error("金额上限不能低于金额下限"))
// 		}else {
// 			callback()
// 		}
// 	} else {
// 		callback(new Error("请填入正确的金额,整数不超过12位保留两位小数！"));
// 	}
// }
export const tableOption = {
	"border": true,
	"index": true,
	"indexLabel": "序号",
	"stripe": true,
	"menuAlign": "center",
	"align": "center",
	"searchMenuSpan": 6,
	slot:true,
	editBtn:false,
	 "labelWidth":120 ,
	"column": [{
			"type": "input",
			"label": "主键",
			"prop": "id",
			"span": 12,
			"addDisplay": false,
			"hide": true,
			"editDisplay": false
		}, {
			"type": "input",
			"label": "路由编号",
			"prop": "routeId",
			"span": 12,
			"editDisplay": false,
			"addDisplay": false,

		}, {
			"type": "input",
			"label": "路由名称",
			"prop": "routeName",
			"span": 12,
    "editDisplay": false,
    "addDisplay": false
  }, {
    "type": "input",
    "label": "路由规则编号",
    "prop": "routeRuleId",
    "span": 12,
    "editDisplay": false,
    "addDisplay": false,
  }, {
    "type": "select",
    "label": "网关银行",
    "span": 12,
    // "dicUrl": '/base/bizsysrouteruleinfo/queryGateBankName',

    "prop": "gateBankId",
    rules: [{
      required: true,
      message: '请选择网关银行',
      trigger: 'blur'
    }],
  },
    {
      "type": "number",
      "label": "优先级",
      "prop": "priority",
      "minRows": 1,
      "maxRows": 10,
      value: 1,
      "controls": true,
      "span": 12,
      rules: [{
				required: true,
				message: '请输入优先级',
				trigger: 'blur'
			}],
		}, {
			"type": "timerange",
			"label": "时间范围",
			"prop": "timeScope",
			"span": 12,
			"startPlaceholder": '时间开始范围自定义',
			"endPlaceholder": '时间结束范围自定义',
			rules: [{
				required: true,
				message: '请选择时间范围',
				trigger: 'blur'
			}],
			valueFormat: 'HHmmss',

		}, {
			"type": "input",
			"label": "金额下限",
			"prop": "minAmt",
			"span": 12,
			value:'0.00',
			rules: [{
				required: true,
				message: '请输入金额下限',
				trigger: 'blur'
			},{validator:validateMinAmt}],
		}, {
			"type": "input",
			"label": "金额上限",
			"prop": "maxAmt",
			"span": 12,
			rules: [{
				required: true,
				message: '请输入金额上限',
				trigger: 'blur'
			}],
		}, {
			"type": "input",
			"label": "执行概率",
			"prop": "probability",
			"span": 12,
			rules: [{
				required: true,
				message: '请输入执行概率',
				trigger: 'blur'
			}],
			"hide": true,
			"editDisplay": false,
			"addDisplay": false
		},
		{
			"type": "select",
			"label": "支付渠道",
			"prop": "gateChnId",
			"span": 12,
			// "dicUrl": '/base/bizsysrouteruleinfo/queryGateChdId',
			// dicMethod:'get',
			// dicQuery:{bizSysId:''},
			rules: [{
				required: true,
				message: '请选择支付渠道',
				trigger: 'blur'
			}],
		}, {
			"type": "radio",
			"label": "状态",
			"prop": "status",
			"span": 12,
			"addDisplay": false,
			"dicUrl": '/admin/dict/type/route_status',

		},
		{
			"type": "input",
			"label": "",
			"prop": "crtTime",
			"span": 12,
			"hide": true,
			"editDisplay": false,
			"addDisplay": false
		}, {
			"type": "input",
			"label": "",
			"prop": "updTime",
			"span": 12,
			"hide": true,
			"editDisplay": false,
			"addDisplay": false
		}
	]

}
