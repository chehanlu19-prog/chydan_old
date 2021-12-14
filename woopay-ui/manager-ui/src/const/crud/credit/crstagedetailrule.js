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
        }
      ]
    },	  {
      "type": "input",
      "label": "规则描述",
      "prop": "ruleDesc",
      "span": 12
    },	  {
      "type": "input",
      "label": "创建人",
      "prop": "createdUserId",
      "span": 12,
      showColumn:true,
      addDisplay:false,
    },	  {
      "type": "input",
      "label": "最后更新人",
      "prop": "updatedUserId",
      "span": 12,
      showColumn:true,
      addDisplay:false,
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
    },	  {
      "type": "input",
      "label": "更新时间",
      "prop": "updatedTime",
      "span": 12,
      showColumn:true,
      addDisplay:false,
    }  ]
}
