export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  searchLabelWidth:100,
  labelWidth:160,
  addBtn:false,
  editBtn:false,
  slot:true,
  "column": [
	  {
      "type": "input",
      "label": "主键id",
      "prop": "id",
      "span": 12,
        hide:true,
        display: false
    },	  {
      "type": "select",
      "label": "风控类型",
      "prop": "riskManageType",
      "span": 12,
      "dicUrl": '/admin/dict/type/risk_manage_type',
      search: true,
      rules: [
        {
          required: true,
          message: '请选择风控类型',
          trigger: 'blur'
        }
      ]
    },	 {
      type: 'select',
      label: '业务系统编号',
      span: 12,
      display: true,
      parent: true,
      props: {
        label: 'name',
        value: 'bizSysId'
      },
      search:true,
      prop:"bizSysId",
      dicMethod: 'get',
      dicFlag: true,
      dicUrl: '/base/bizsysinfo/getSysIdName',
      rules: [
        {
          required: true,
          message: '业务系统编号不能为空'
        }
      ]
    },  {
      "type": "input",
      "label": "用户编号",
      "prop": "bizUsrId",
      "span": 12,
      search: true
    },	  {
      "type": "select",
      "label": "交易类型",
      "prop": "transType",
      "span": 12,
      "dicUrl": '/admin/dict/type/trans_type',
      search: true,
      rules: [
        {
          required: true,
          message: '请选择交易状态',
          trigger: 'blur'
        }
      ]
    },	 {
      "type": "input",
      "label": "交易请求报文参数内容",
      "prop": "reqParams",
      slot: true,
      'formslot':true,
      "span": 12,
      hide: true
    },	  {
      "type": "input",
      "label": "交易响应结果报文内容",
      "prop": "respParams",
      'formslot':true,
      slot:true,
      "span": 12,
      hide: true
    } ,
    {
      "type": "date",
      "label": "交易时间",
      "prop": "transTime",
      searchRange:true,
      search: true,
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss'
    }]
}
