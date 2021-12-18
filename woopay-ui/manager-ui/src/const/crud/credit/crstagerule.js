export const tableOption = (_this)=>{
  return {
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
        "label": "所属源",
        "prop": "ruleSource",
        "dicUrl": '/core/coreorganinfo/all/selectDic',
        'props': {
          label: 'name',
          value: 'organId'
        },
        "span": 12,
        editDisabled:true,
        change: ({value, column}) => {
          const text = _this.getDicSelectText(column.prop, value);
          _this.form.ruleSourceType = text;
        },
        "rules": [
          {
            required: true,
            message: '请选择所属源',
          }
        ],
      },	{
        "type": "select",
        "label": "所属源类型",
        "prop": "ruleSourceType",
        "span": 12,
        editDisabled:true,
        addDisabled:true,
        "rules": [
          {
            required: true,
            message: '请选择所属源类型',
          }
        ],
        "dicUrl": '/admin/dict/type/core_organ_type',
      },	 {
        "type": "select",
        "label": "规则明细编号",
        "prop": "ruleDetailId",
        "dicUrl": '/credit/crstagedetailrule/all/selectDic',
        'props': {
          label: 'ruleName',
          value: 'ruleDetailId'
        },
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
}
