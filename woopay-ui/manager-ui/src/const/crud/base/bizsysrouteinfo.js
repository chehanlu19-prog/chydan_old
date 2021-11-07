
var validateRouteName= (rule, value, callback) => {
	var reg = /^[a-zA-Z0-9_\u4e00-\u9fa5]+$/;
	var pattern = new RegExp(reg);
	if(pattern.test(value)) {
		callback();
	}else{
		callback(new Error('只能输入汉字、数字、字母和下划线！'))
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
	delBtn:false,
	"column": [{
		"type": "input",
		"label": "主键",
		"prop": "id",
		"span": 12,
		"addDisplay": false,
		"hide": true,
		"editDisplay": false
	}, {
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
	},{
		"type": "input",
		"label": "路由编号",
		"search": "true",
		"prop": "routeId",
		"span": 12,
		"addDisplay": false,
		"editDisabled": true
	}, {
		"type": "input",
		"label": "路由名称",
		"prop": "routeName",
		maxlength:64,
		"span": 12,
		rules: [{
			required: true,
			message: '请输入路由名称',
			trigger: 'blur'
		},{
			validator: validateRouteName,
			trigger: 'blur'}]
	}, {
		"label": "业务类型",
		"prop": "bizType",
		"type": 'select',
		"dicUrl": '/admin/dict/type/biz_type',
		"span": 12,
		rules: [{
			required: true,
			message: '请选择业务类型',
			trigger: 'blur'
		}]
	}, {
		"type": "radio",
		"label": "状态",
		"prop": "status",
		"span": 12,
		"hide": true,
		"addDisplay": false,
		"editDisplay": false,
		"dicUrl": '/admin/dict/type/route_status'
	}, {
		"type": "datetime",
		"label": "创建时间",
		"prop": "crtTime",
		"span": 12,
		"addDisplay": false,
		"editDisabled": true
		, format: 'yyyy-MM-dd HH:mm:ss',
		valueFormat: 'yyyyMMdd HHmmss'
	}, {
		"type": "datetime",
		"label": "修改时间",
		"prop": "updTime",
		"span": 12,
		"addDisplay": false,
		"editDisplay": false
		, format: 'yyyy-MM-dd HH:mm:ss',
		valueFormat: 'yyyyMMdd HHmmss'
	}]
}
