import { isvalidatemobile } from "@/util/validate";

const validatePhone = (rule, value, callback) => {
  /*if (window.boxType === 'edit') callback()*/
  if(value){
    if (isvalidatemobile(value)[0]) {
      callback(new Error(isvalidatemobile(value)[1]));
    } else {
      callback();
    }
  }else{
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
  "disabled":true,
  "column": [
	  {
      "type": "input",
      "label": "编号",
      "prop": "organId",
      "span": 12,
      disabled:true,
    },	  {
      "type": "select",
      "label": "类型",
      "prop": "type",
      display:false,
      "dicUrl": '/admin/dict/type/core_organ_type',
      "span": 12
    },	  {
      "type": "input",
      "label": "名称",
      "prop": "name",
      "span": 12
    },	  {
      "type": "input",
      "label": "级别",
      "prop": "level",
      display:false,
      "span": 12
    },	  {
      "type": "input",
      "label": "星级",
      "prop": "starLevel",
      display:false,
      "span": 12
    },	  {
      "type": "input",
      "label": "唯一识别号",
      "prop": "uniqueId",
      "span": 12
    },	  {
      "type": "input",
      "label": "联系人",
      "prop": "contactPerson",
      "span": 12,
      rules: [
        {
          required: false,
          message: '',
        },
        { max: 50, message: '长度在 50 个字符内', trigger: 'blur' }
      ]
    },	  {
      "type": "input",
      "label": "联系人手机号",
      "prop": "contactPersonPhone",
      "span": 12,
      "rules": [
        {
          required: false,
          message: '请输入联系人手机号',
        },
        {
          validator: validatePhone,
          trigger: 'blur'
        }
      ]
    },	  {
      "type": "select",
      "label": "状态",
      "prop": "status",
      display:false,
      "dicUrl": '/admin/dict/type/core_organ_status',
      "span": 12
    },	  {
      "type": "select",
      "label": "开户状态",
      "prop": "acctStatus",
      "dicUrl": '/admin/dict/type/open_type',
      disabled:true,
      display:false,
      "span": 12
    },	  {
      "type": "select",
      "label": "删除标记",
      display:false,
      "prop": "deletedFlag",
      "dicUrl": '/admin/dict/type/deleted_flag',
      "span": 12
    }
    ]
}
