const validateNum = (rule, value, callback) => {
  /*if (window.boxType === 'edit') callback()*/
  if(!(/(^[1-9]\d*$)/.test(value))){
    callback(new Error('请输入正整数！'))
  }else{
    callback()
  }
};

const validateDownPaymentRatio = (rule, value, callback) => {
  /*if (window.boxType === 'edit') callback()*/
  if(value>=0 && value<1){
    callback()
  }else{
    callback(new Error('请输入0-1之间的小数！'))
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
  "column": [
	  {
      "type": "input",
      "label": "规则明细编号",
      "prop": "ruleDetailId",
      "span": 12,
      showColumn:true,
      addDisplay:false,
      editDisplay: false
    },	  {
      type: 'select',
      "label": "规则类型",
      "prop": "ruleType",
      'dicUrl': '/admin/dict/type/rule_type',
      "span": 12,
      'disabled':true,
      rules: [
        {
          required: true,
          message: '请选择规则类型',
        }
      ]
    },	  {
      "type": "input",
      "label": "规则名称",
      "prop": "ruleName",
      "span": 12,
      rules: [
        {
          required: true,
          message: '请输入规则名称',
        }
      ]
    },	  {
      "type": "input",
      "label": "首付比例",
      "prop": "downPaymentRatio",
      "span": 12,
      rules: [
        {
          required: true,
          message: '请输入首付比例',
        },
        {
          validator: validateDownPaymentRatio,
          trigger: 'blur'
        }
      ]
    },  {
      "type": "input",
      "label": "还款期数",
      "prop": "numOfPayment",
      "span": 12,
      rules: [
        {
          required: true,
          message: '请输入还款期数',
        },
        {
          validator: validateNum,
          trigger: 'blur'
        }
      ]
    },  {
      "type": "input",
      "label": "还款账期",
      "prop": "acctPeriod",
      "span": 12,
      rules: [
        {
          required: true,
          message: '请输入还款账期',
        },
        {
          validator: validateNum,
          trigger: 'blur'
        }
      ]
    },	  {
      "type": "input",
      "label": "规则描述",
      "prop": "ruleDesc",
      "span": 12,
      rules: [
        {
          required: false,
          message: '',
        },
        { max: 128, message: '长度在 128 个字符内', trigger: 'blur' }
      ]

    },	  {
      "type": "input",
      "label": "创建人",
      "prop": "createdUserId",
      "span": 12,
      showColumn:true,
      addDisplay:false,
      editDisplay: false,
      "dicUrl": '/admin/user/userSelect',
    },	  {
      "type": "input",
      "label": "最后更新人",
      "prop": "updatedUserId",
      "span": 12,
      showColumn:true,
      addDisplay:false,
      editDisplay: false,
      "dicUrl": '/admin/user/userSelect',
    },	 /* {
      "type": "input",
      "label": "删除标记",
      "prop": "deletedFlag",
      "span": 12
    },*/	  {
      "type": "input",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12,
      showColumn:true,
      addDisplay:false,
      editDisplay: false
    },	  {
      "type": "input",
      "label": "更新时间",
      "prop": "updatedTime",
      "span": 12,
      showColumn:true,
      addDisplay:false,
      editDisplay: false
    }  ]
}
