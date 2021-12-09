import {checkName} from "@/api/core/coreacqgalleryinfo";

var validateName = (rule, value, callback) => {
  if (window.boxType === 'edit') callback()
  let name = /^[\u4E00-\u9FA5A-Za-z0-9_]+$/
  if (value && (!(name).test(value))) {
    callback(new Error('请输入中文、英文、数字包括下划线'))
  } else {
    if(value.length>32){
      callback(new Error("长度不能超过32位！"));
    }else {
      var data={galleryName:value}
      checkName(data).then(response =>{
        // if (window.boxType === 'edit') callback()
        const result = response.data.data
        if (result) {
          callback(new Error('该名称已经存在！'))
        } else {
          callback()
        }
      })
    }
  }
}
export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "labelWidth":120 ,
  "searchLabelWidth":100,
  "column": [
	  {
      "type": "input",
      "label": "通道编号",
      "prop": "galleryId",
      "span": 12,
      addDisplay:false,
      editDisabled:true
    },
    {
      "type": "input",
      "label": "通道名称",
      "prop": "galleryName",
      "span": 12,
      "rules": [
        {
          required: true,
          message: '请输入通道名称',
        },
        {
          validator: validateName,
          trigger: 'blur'}
      ]
    },	  {
      "type": "input",
      "label": "通道序号",
      "prop": "gallerySeqNo",
      "span": 12,
      value:"1",
      rules: [
        {
          required: true,
          message: '请输入通道序号',
        }
      ]
    },
    {
      "type": "select",
      "label": "通道状态",
      "prop": "status",
      "dicUrl": '/admin/dict/type/core_organ_status',
      addDisplay: false,
      search:true,
      "span": 12,
      rules: [
        {
          required: true,
          message: '请选择通道状态',
        }
      ]
    },
    {
      "type": "input",
      "label": "通道参数",
      "prop": "galleryParam",
      "span": 12,
      rules: [
        {
          required: true,
          message: '请输入通道参数',
        }
      ]
    },
    {
      "type": "datetime",
      "label": "通道生效时间",
      "prop": "galleryEffectTime",
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      "span": 12,
      rules: [
        {
          required: true,
          message: '请选择通道生效时间',
        }
      ]
    },
    {
      "type": "datetime",
      "label": "通道失效时间",
      "prop": "galleryInvalidTime",
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      "span": 12,
      rules: [
        {
          required: true,
          message: '请选择通道失效时间',
        }
      ]
    },
    {
      "type": "input",
      "label": "删除标记",
      "prop": "deletedFlag",
      "dicUrl": '/admin/dict/type/deleted_flag',
      display: false,
      hide:true,
      "span": 12
    },	  {
      "type": "datetime",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      "addDisplay": false ,
      "editDisplay": false
    },	  {
      "type": "datetime",
      "label": "修改时间",
      "prop": "updatedTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      "addDisplay": false ,
      "editDisplay": false
    }  ]
}
