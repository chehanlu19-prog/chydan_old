export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "menuWidth":120,
  "column": [
	  {
      "type": "input",
      "label": "编号",
      "prop": "userCreditId",
      "span": 12,
      hide:true,
      editDisabled: true,
    },	  {
      "type": "input",
      "label": "类型",
      "prop": "type",
      "span": 12,
      hide:true,
      editDisplay:false
    },	  {
      "type": "input",
      "label": "客户号",
      "prop": "customerId",
      "span": 12,
      search:true,
      editDisabled: true,
    },	  {
      "type": "input",
      "label": "客户名",
      "prop": "customerName",
      "span": 12,
      search:true,
      editDisabled: true,
    },	  /*{
      "type": "input",
      "label": "商户编号",
      "prop": "merchantId",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "商户名称",
      "prop": "merchantName",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "资方编号",
      "prop": "funderId",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "资方名称",
      "prop": "funderName",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "支付场景",
      "prop": "payScenes",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "业务渠道",
      "prop": "bizChannel",
      "span": 12,
      hide:true
    },	*/  {
      "type": "input",
      "label": "授信额度",
      "prop": "defaultQuota",
      "span": 12,
      editDisabled: true,
    },	  {
      "type": "input",
      "label": "指定额度",
      "prop": "specifyQuota",
      "span": 12
    },	  {
      "type": "input",
      "label": "可用额度",
      "prop": "usableQuota",
      "span": 12,
      editDisabled: true,
    },/*	  {
      "type": "input",
      "label": "冻结额度",
      "prop": "freezeQuota",
      "span": 12,
      hide:true
    },	*/ /* {
      "type": "input",
      "label": "可透支额度",
      "prop": "overQuota",
      "span": 12,
      hide:true
    },	 *//* {
      "type": "input",
      "label": "授信时间",
      "prop": "creditTime",
      "span": 12,
      editDisabled: true,
    },	 */ {
      "type": "select",
      "label": "授信状态",
      "prop": "creditStatus",
      "span": 12,
      editDisabled: true,
      search:true,
      'dicUrl': '/admin/dict/type/credit_status',
    },	 /* {
      "type": "input",
      "label": "状态",
      "prop": "status",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "生效时间",
      "prop": "effectTime",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "失效时间",
      "prop": "invalidTime",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "顺序号",
      "prop": "seqNo",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "拓展字段",
      "prop": "extendField",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "星级",
      "prop": "starLevel",
      "span": 12,
      hide:true
    },	*/  {
      "type": "input",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12,
      editDisabled: true,
    },	  {
      "type": "input",
      "label": "修改时间",
      "prop": "updatedTime",
      "span": 12,
      hide:true,
      editDisabled: true,
    },	/*  {
      "type": "input",
      "label": "删除标记",
      "prop": "deletedFlag",
      "span": 12
    }  */]
}
