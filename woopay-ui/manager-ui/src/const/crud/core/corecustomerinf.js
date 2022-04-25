export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "labelWidth":140 ,
  editBtn:false,
  delBtn:false,
  "searchLabelWidth":100,
  "column": [
    {
      "type": "input",
      "label": "客户编号",
      "prop": "customerId",
      "span": 12,
      search:true
    },
    {
      "type": "input",
      "label": "客户名称",
      "prop": "customerName",
      "span": 12,
      search:true
    },
      {
      "type": "input",
      "label": "手机号码",
      "prop": "phoneNumber",
      "span": 12,
        "search":true
    },	  {
      "type": "input",
      "label": "邮箱",
      "prop": "email",
      "span": 12
    },	  {
      "type": "input",
      "label": "交易授权码",
      "prop": "password",
      "span": 12
    },	  {
      "type": "input",
      "label": "证件信息",
      "prop": "idCardInfo",
      display: false,
      hide:true,
      "span": 12
    },
    {
      "type": "select",
      "label": "人脸识别结果",
      "prop": "faceRecognition",
      "span": 12,
      "dicUrl": '/admin/dict/type/face_recognition',
      search:true
    },
    {
      "type": "select",
      "label": "实名状态",
      "prop": "realNameStatus",
      "span": 12,
      "dicUrl": '/admin/dict/type/real_name_status',
      search:true
    },
    {
      "type": "input",
      "label": "小程序唯一识别号",
      "prop": "unionId",
      "span": 12
    },
    {
      "type": "radio",
      "label": "客户状态",
      "prop": "customerStatus",
      "span": 12,
      "dicUrl": '/admin/dict/type/customer_status',
      search:true
    },

    {
      "type": "input",
      "label": "扩展字段",
      "prop": "ext",
      "span": 12,
      display: false,
      hide: true
    },
    {
      "type": "input",
      "label": "删除标记",
      "prop": "deletedFlag",
      "span": 12,
      display:false,
      hide:true
    },
    {
      "type": "datetime",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      "addDisplay": false ,
      "editDisplay": false
    },
    {
      "type": "datetime",
      "label": "修改时间",
      "prop": "updatedTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      "addDisplay": false ,
      "editDisplay": false
    } ]
}


export const tableOptionIdCard = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "labelWidth":140 ,
  "searchLabelWidth":100,
  detail:true,
  "column": [
    {
      "type": "input",
      "label": "姓名",
      "prop": "name",
      "span": 12,
    },
    {
      "type": "input",
      "label": "身份证号码",
      "prop": "idNo",
      "span": 12,
    },
    {
      "type": "input",
      "label": "手机号",
      "prop": "phoneNumber",
      "span": 12,
    },

  ]
}
