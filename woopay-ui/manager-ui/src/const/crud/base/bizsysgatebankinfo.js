import {getInfoByNo,getOneByName} from '@/api/base/bizsysgatebankinfo'
/* var validateGateBankId = (rule, value, callback) => {
  getInfoByNo(value).then(response => {
    if (window.boxType === 'edit') callback()
    const result = response.data.data
    if (result !== null) {
      callback(new Error('网关银行编号已经存在！'))
    } else {
      callback()
    }
  })
} */
var validateGateBankId = (rule, value, callback) => {
	var reg = /^\w+$/;
	var pattern = new RegExp(reg);
	if(pattern.test(value)) {
	    if(value.length>32){
          callback(new Error("长度不能超过32位！"));
        }else {
          getInfoByNo(value).then(response =>{
              if (window.boxType === 'edit') callback()
              const result = response.data.data
              if (result !== null) {
                if(result.status=='D'){
                  callback(new Error('该网关银行编号已存在历史信息中！'))
                }else {
                  callback(new Error('该网关银行编号已经存在！'))
                }
              } else {
                callback()
              }
          })
	    }
	}else{
		callback(new Error('只能输入数字、字母和下划线！'))
	}
}

var validateBankName= (rule, value, callback) => {
  var reg = /^[a-zA-Z0-9_\u4e00-\u9fa5]+$/;
  var pattern = new RegExp(reg);
  if(pattern.test(value)) {
    if(value.length>32){
      callback(new Error("长度不能超过32位！"));
    }else {
      var data={gateBankName:value,id:this.form.id}
      getOneByName(data).then(response =>{
        if (window.boxType === 'edit') callback()
        const result = response.data.data
        if (result !== null) {
          if(result.status=='D'){
            callback(new Error('该网关银行编号已存在历史信息中！'))
          }else {
            callback(new Error('该网关银行编号已经存在！'))
          }
        } else {
          callback()
        }
      })
    }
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
  delBtn:false,
  "searchMenuSpan": 6,
  "column": [
    // {
    //   "label": "业务系统",
    //   "prop": "bizSysId",
    //   props: {
    //     label: 'name',
    //     value: 'bizSydId'
    //   },
    //   "span": 12,
    //   "search": "true",
    //   "type": 'select',
    //   dataType: 'array',
    //   "dicUrl": '/base/bizsysinfo/getSysIdName',
    //   rules: [{
    //     required: true,
    //     message: '请选择业务系统',
    //     trigger: 'change'
    //   }]
    // },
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
      "rules": [
        {
          required: true,
          message: '请选择业务系统',
        }
      ]
    },
    {
      "type": "input",
      "label": "网关银行编号",
      "prop": "gateBankId",
      "span": 12,
      "search": "true",
      "labelWidth":130 ,
      "searchLabelWidth":110,
      "editDisabled": true,
      rules: [{
        required: true,
        message: '请输入网关银行编号',
        trigger: 'blur'
      },{validator: validateGateBankId, trigger: 'blur'}]
    },

    {
      "type": "select",
      "label": "业务类型",
      "prop": "bizType",
      "span": 12,
      // "search": "true",
      "dicUrl": '/admin/dict/type/biz_type',
      "rules": [{
        required: true,
        message: '请选择支付类型',
        trigger: 'change'
      }]

    },
    {
      "type": "input",
      "label": "网关银行名称",
      "search": "true",
      "prop": "gateBankName",
      "labelWidth":130 ,
      // "rules": [{
      //   required: true,
      //   message: '请输入网关银行名称',
      //   trigger: 'change'
      // },{validator: validateBankName, trigger: 'blur'}],
      "searchLabelWidth":110,
      "span": 12
    },
    {
      "type": "select",
      "label": "支付类型",
      "prop": "chnType",
      "span": 12,
      // "search": "true",
      "dicUrl": '/admin/dict/type/gate_ghn_id',
      "rules": [{
        required: true,
        message: '请选择支付类型',
        trigger: 'change'
      }]

    },
    {
      "type": 'radio',
      "label": "状态",
      "prop": "status",
      "span": 12,
      "search": "true",
      "labelWidth":90 ,
      "searchLabelWidth":70,
      "dicUrl": '/admin/dict/type/biz_sys_status',
      addDisplay: false

    },	  {
      "label": "创建时间",
      "prop": "crtTime",
      "span": 12,
      'type':'datetime',
      'searchSpan':12,
      'searchRange':true,
      'search':false,
      "addDisplay": false,
      "editDisplay":false,
      format: 'yyyy-MM-dd HH:mm:ss',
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
      "editDisplay":false,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyyMMdd HHmmss'
    } ]
}
