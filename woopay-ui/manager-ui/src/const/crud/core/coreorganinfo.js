import {isvalidatemobile} from "@/util/validate";
import {checkName} from "@/api/core/coreorganinfo";

var validateName = (rule, value, callback) => {
  let name = /^[\u4E00-\u9FA5A-Za-z0-9_]+$/
  if (value && (!(name).test(value))) {
    callback(new Error('请输入中文、英文、数字包括下划线'))
  } else {
    if(value.length>32){
      callback(new Error("长度不能超过32位！"));
    }else {
      var data={name:value}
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


  const validatePhone = (rule, value, callback) => {
    if (isvalidatemobile(value)[0]) {
      callback(new Error(isvalidatemobile(value)[1]));
    } else {
      callback();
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
  "labelWidth":120 ,
  "searchLabelWidth":100,
  "column": [
    {
      "type": "input",
      "label": "编号",
      "prop": "organId",
      "span": 12,
      display: false

    },
    {
      "type": "select",
      "label": "类型",
      "prop": "type",
      "dicUrl": '/admin/dict/type/core_organ_type',
      "span": 12,
      search:true,
      "rules": [
        {
          required: true,
          message: '请选择类型',
        }
      ]
    },	  {
      "type": "input",
      "label": "名称",
      "prop": "name",
      "span": 12,
      search:true,
      "rules": [
        {
          required: true,
          message: '请输入名称',
        },
        {
          validator: validateName,
          trigger: 'blur'}
      ]
    },	  {
      "type": "input",
      "label": "级别",
      "prop": "level",
      "span": 12,
      "rules": [
        {
          required: true,
          message: '请输入级别',
        }
      ]
    },	  {
      "type": "input",
      "label": "星级",
      "prop": "starLevel",
      "span": 12,
      "rules": [
        {
          required: true,
          message: '请输入星级',
        }
      ]
    },
    {
      "type": "input",
      "label": "唯一识别号",
      "prop": "uniqueId",
      "span": 12,
      display: false

    },
    {
      "type": "input",
      "label": "联系人",
      "prop": "contactPerson",
      "span": 12,
      "rules": [
        {
          required: true,
          message: '请输入联系人',
        }
      ]
    },	  {
      "type": "input",
      "label": "联系人手机号",
      "prop": "contactPersonPhone",
      "span": 12,
      "rules": [
        {
          required: true,
          message: '请输入联系人手机号',
        },
        {
          validator: validatePhone,
          trigger: 'blur'}
      ]
    },
    {
      "type": "select",
      "label": "状态",
      "prop": "status",
      "dicUrl": '/admin/dict/type/core_organ_status',
      search:true,
      "span": 12,
      addDisplay: false
    },	  {
      "type": "input",
      "label": "开户状态",
      "prop": "acctStatus",
      "span": 12,
      display: false
    },	  {
      "type": "select",
      "label": "删除标记",
      "prop": "deletedFlag",
      "dicUrl": '/admin/dict/type/deleted_flag',
      "span": 12,
      display: false,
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
      "label": "更新时间",
      "prop": "updatedTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      "addDisplay": false ,
      "editDisplay": false
    }
    ]
}
