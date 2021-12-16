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
      "label": "编号",
      "prop": "userCreditId",
      "span": 12,
      hide:true,
      addDisplay:false,
      editDisplay: false,
    },	/*  {
      "type": "input",
      "label": "类型",
      "prop": "type",
      "span": 12,
      hide:true,
      addDisplay:false,
    },	  {
      "type": "input",
      "label": "客户号",
      "prop": "customerId",
      "span": 12,
      hide:true,
      addDisplay:false,
    },	  {
      "type": "input",
      "label": "客户名",
      "prop": "customerName",
      "span": 12,
      hide:true,
      addDisplay:false,
    },	 *//* {
      "type": "select",
      "label": "商户编号",
      "prop": "merchantName",
      "span": 12,
      addDisplay:false,
      editDisplay: false,
    },*/{
      "type": "select",
      "label": "商户",
      "prop": "merchantId",
      "span": 12,
      "dicUrl": '/core/coreorganinfo/selectDic?type=M',
      'props': {
        label: 'name',
        value: 'organId'
      },
      rules: [
        {
          required: true,
          message: '请选择商户',
        }
      ],
      editDisabled:true,
    },	  {
      "type": "select",
      "label": "资方",
      "prop": "funderId",
      "span": 12,
      "dicUrl": '/core/coreorganinfo/selectDic?type=F',
      'props': {
        label: 'name',
        value: 'organId'
      },
      "rules": [
        {
          required: true,
          message: '请选择资方',
        }
      ],
      editDisabled:true,
    },	  /*{
      "type": "input",
      "label": "资方名称",
      "prop": "funderName",
      "span": 12,
      addDisplay:false,
      editDisplay: false,
    },*/	/*  {
      "type": "input",
      "label": "支付场景",
      "prop": "payScenes",
      "span": 12,
      hide:true,
      addDisplay:false,
    },	  {
      "type": "input",
      "label": "业务渠道",
      "prop": "bizChannel",
      "span": 12,
      hide:true,
      addDisplay:false,
    },	*/  {
      "type": "input",
      "label": "默认额度",
      "prop": "defaultQuota",
      "span": 12,
      addDisplay:false,
      editDisplay: true,
      editDisabled:true,
    },	  {
      "type": "input",
      "label": "授信额度",
      "prop": "specifyQuota",
      "span": 12,
      "rules": [
        {
          required: true,
          message: '授信额度',
        }
      ],
    },	  {
      "type": "input",
      "label": "可用额度",
      "prop": "usableQuota",
      "span": 12,
      addDisplay:false,
      editDisabled:true,
    },	  {
      "type": "input",
      "label": "冻结额度",
      "prop": "freezeQuota",
      "span": 12,
      addDisplay:false,
      editDisabled:true,
    },	/*  {
      "type": "input",
      "label": "可透支额度",
      "prop": "overQuota",
      "span": 12,
      hide:true,
      addDisplay:false,
    },	*/  {
      "type": "input",
      "label": "授信时间",
      "prop": "creditTime",
      "span": 12,
      addDisplay:false,
      editDisabled:true,
    },	  {
      "type": "select",
      "label": "授信状态",
      "prop": "creditStatus",
      'dicUrl': '/admin/dict/type/credit_status',
      "span": 12,
      addDisplay:false,
      editDisabled:true,
    },	  {
      "type": "datetime",
      "label": "生效时间",
      "prop": "effectTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
     /* rules: [
        {
          required: true,
          message: '请选择生效时间',
        }
      ]*/
    },	  {
      "type": "datetime",
      "label": "失效时间",
      "prop": "invalidTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
    }, {
      "type": "select",
      "label": "状态",
      "prop": "status",
      'dicUrl': '/admin/dict/type/credit_listStatus',
      "span": 12,
      addDisplay:false,
    },	 	/*  {
      "type": "input",
      "label": "顺序号",
      "prop": "seqNo",
      "span": 12,
      hide:true,
      addDisplay:false,
    },	  {
      "type": "input",
      "label": "拓展字段",
      "prop": "extendField",
      "span": 12,
      hide:true,
      addDisplay:false,
    },	  {
      "type": "input",
      "label": "星级",
      "prop": "starLevel",
      "span": 12,
      hide:true,
      addDisplay:false,
    },	*/  {
      "type": "input",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12,
      addDisplay:false,
      editDisplay: false,
    },	  {
      "type": "input",
      "label": "修改时间",
      "prop": "updatedTime",
      "span": 12,
      addDisplay:false,
      editDisplay: false,
    },	/*  {
      "type": "input",
      "label": "删除标记",
      "prop": "deletedFlag",
      "span": 12,
      hide:true,
      addDisplay:false,
    } */ ]
}
