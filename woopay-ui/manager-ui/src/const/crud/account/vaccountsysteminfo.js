// var validateAccSysName= (rule, value, callback) => {
//   var reg = /^[a-zA-Z0-9_\u4e00-\u9fa5]+$/;
//   var pattern = new RegExp(reg);
//   if(pattern.test(value)) {
//     if(value.length>128){
//       callback(new Error("长度不能超过128位！"));
//     }else {
//       callback();
//     }
//   }else{
//     callback(new Error('只能输入汉字、数字、字母和下划线！'))
//   }
// }

var validateMchId = (rule, value, callback) => {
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
export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "labelWidth":120 ,
  "searchLabelWidth":120,
  "menu":true,
  "addBtn":false,
  "editBtn":false,
  delBtn:false,
  slot:true,
  "column": [
	  {
      "type": "input",
      "label": "账户系统编号",
      "prop": "accountSysId",
      "span": 12,
	  "search": "true",
        "addDisplay": false ,
        "editDisplay": false,
    },	  {
      "type": "input",
      "label": "账户系统名称",
      "prop": "accountSysName",
      "span": 12,
	  "search": "true",
      // rules: [{
      //   required: true,
      //   message: '请输入账户系统名称',
      //   trigger: 'blur'
      // },{validator: validateAccSysName, trigger: 'blur'}]
    },	  {
      "type": "input",
      "label": "商户号",
      "prop": "mchId",
      "span": 12,
	  "search": "true",
      rules: [{
        required: true,
        message: '请输入商户号',
        trigger: 'blur'
      },{validator: validateMchId, trigger: 'blur'}]
    },	 	  {
      "type": "radio",
      "label": "状态",
      "prop": "status",
	   "dicUrl": '/admin/dict/type/status',
	  "addDisplay": false ,
      "span": 12,
	  "search": "true",
    },	  {
      "type": "input",
      "label": "自定义参数",
      "prop": "metadata",
      "span": 12,
	  "hide": true,
	  "addDisplay": false ,
	  "editDisplay": false,
    },	 {
      "type": "input",
      "label": "参数域",
      "prop": "params",
      'formslot':true,
      "span": 24,
      "hide": true,
	  
    },  {
      "type": "datetime",
      "label": "创建时间",
      "prop": "crtTime",
      "span": 12,
	  "format": 'yyyy-MM-dd HH:mm:ss',
	  "valueFormat": 'yyyy-MM-dd HH:mm:ss',
      "addDisplay": false ,
      "editDisplay": false,
    },	  {
      "type": "datetime",
      "label": "更新时间",
      "prop": "updTime",
      "span": 12,
	  "format": 'yyyy-MM-dd HH:mm:ss',
	  "valueFormat": 'yyyy-MM-dd HH:mm:ss',
      "addDisplay": false ,
      "editDisplay": false,
    } ,
	 ]
}
