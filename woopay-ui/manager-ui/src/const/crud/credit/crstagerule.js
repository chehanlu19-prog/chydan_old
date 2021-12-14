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
      "label": "规则编号",
      "prop": "ruleId",
      "span": 12,
      showColumn:true,
      addDisplay:false,
      editDisplay: true,
      editDisabled:true,
      "rules": [
        {
          required: true,
          message: '请选择规则编号',
        }
      ],
    },	  {
      "type": "select",
      "label": "所属源类型",
      "prop": "ruleSourceType",
      "span": 12,
      editDisabled:true,
      "rules": [
        {
          required: true,
          message: '请选择所属源类型',
        }
      ],
    },	  {
      "type": "select",
      "label": "所属源编号",
      "prop": "ruleSource",
      "span": 12,
      editDisabled:true,
      "rules": [
        {
          required: true,
          message: '请选择所属源编号',
        }
      ],
    },	 {
      "type": "select",
      "label": "规则明细编号",
      "prop": "ruleDetailId",
      "span": 12,
      "rules": [
        {
          required: true,
          message: '请选择规则明细编号',
        }
      ],
    },	   {
      "type": "input",
      "label": "经营类目",
      "prop": "bizCategory",
      "span": 12,
      showColumn:true,
      addDisplay:false,
      editDisplay: false
    },	  {
      "type": "input",
      "label": "创建人",
      "prop": "createdUserId",
      "span": 12,
      showColumn:true,
      addDisplay:false,
      editDisplay: false
    },	  {
      "type": "input",
      "label": "最后更新人",
      "prop": "updatedUserId",
      "span": 12,
      showColumn:true,
      addDisplay:false,
      editDisplay: false
    },	 /* {
      "type": "input",
      "label": "删除标记",
      "prop": "deletedFlag",
      "span": 12,
      showColumn:true,
      addDisplay:false,
      editDisplay: false
    },	*/  {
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
