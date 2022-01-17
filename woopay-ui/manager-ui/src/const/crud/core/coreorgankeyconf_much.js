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
      "label": "配置编号",
      "prop": "confId",
      "span": 12,
      display:false
    },

    {
      "type": "select",
      "label": "类型",
      "prop": "organType",
      disabled: true,
      value: 'F',
      "dicUrl": '/admin/dict/type/core_organ_type',
      "span": 12,
      "rules": [
        {
          required: true,
          message: '请选择类型',
        }
      ],
    },
    {
      "type": "select",
      "label": "机构",
      "prop": "organId",
      "span": 12,
      "dicUrl": '/core/coreorganinfo/selectDic?type=M',
      'props': {
        label: 'name',
        value: 'organId'
      },
      "rules": [
        {
          required: true,
          message: '请选择机构',
        }
      ],

    },
    {
      "type": "select",
      "label": "加密方式",
      "prop": "encryptType",
      "span": 12,
      "dicUrl": '/admin/dict/type/encrypt_type',
      "rules": [
        {
          required: true,
          message: '请选择加密方式',
        }
      ],
      // search: true
    },
    {
      "type": "select",
      "label": "签名类型",
      "prop": "signType",
      "span": 12,
      disabled: true,
      value: '1',
      "dicUrl": '/admin/dict/type/sign_type',
      "rules": [
        {
          required: true,
          message: '请选择签名类型',
        }
      ],
      // search:true
    },	  {
      "type": "input",
      "label": "机构密钥",
      "prop": "organKey",
      "span": 12,
      // display:false,
      addDisplay:false,
      hide:true

    },	  {
      "type": "input",
      "label": "系统密钥",
      "prop": "sysKey",
      "span": 12,
      "rules": [
        {
          required: false,
          message: '请输入系统密钥',
        },
        { max: 32, message: '长度在 32 个字符内', trigger: 'blur' }
      ],
			display:false,
      addDisplay:false,
      hide:true
    },
    {
      "type": "input",
      "label": "扩展参数",
      "prop": "extParam",
      "span": 12,
      display:false,
      addDisplay:false,
      hide:true

    },
    {
      "type": "input",
      "label": "描述",
      "prop": "description",
      "span": 12,
      rules: [
        {
          required: false,
          message: '',
        },
        { max: 128, message: '长度在 128 个字符内', trigger: 'blur' }
      ]
    },
    {
      "type": "select",
      "label": "创建人",
      "prop": "createdUserId",
      "span": 12,
      addDisplay:false,
      disabled:true,
      "dicUrl": '/admin/user/userSelect',
    },
    {
      "type": "select",
      "label": "最后更新人",
      "prop": "updatedUserId",
      "span": 12,
      addDisplay:false,
      disabled:true,
      "dicUrl": '/admin/user/userSelect',
    },
    {
      "type": "input",
      "label": "删除标记",
      "prop": "deletedFlag",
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
      "editDisplay": false,
      hide: true
    },
    {
      "type": "datetime",
      "label": "更新时间",
      "prop": "updatedTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      "addDisplay": false ,
      "editDisplay": false,
      hide:true
    }
    ]
}
export const tableOptionEX = {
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
      "label": "配置编号",
      "prop": "confId",
      "span": 12,
      display:false
    },

    {
      "type": "select",
      "label": "类型",
      "prop": "organType",
      disabled: true,
      value: 'M',
      "dicUrl": '/admin/dict/type/core_organ_type',
      "span": 12,
      "rules": [
        {
          required: true,
          message: '请选择类型',
        }
      ],
    },
    {
      "type": "select",
      "label": "机构",
      "prop": "organId",
      "span": 12,
      "dicUrl": '/core/coreorganinfo/selectDic?type=M',
      'props': {
        label: 'name',
        value: 'organId'
      },
      "rules": [
        {
          required: true,
          message: '请选择机构',
        }
      ],

    },
    {
      "type": "select",
      "label": "加密方式",
      "prop": "encryptType",
      "span": 12,
      "dicUrl": '/admin/dict/type/encrypt_type',
      "rules": [
        {
          required: true,
          message: '请选择加密方式',
        }
      ],
      // search: true
    },
    {
      "type": "select",
      "label": "签名类型",
      "prop": "signType",
      "span": 12,
      disabled: true,
      value: 'MD5',
      "dicUrl": '/admin/dict/type/sign_type',
      "rules": [
        {
          required: true,
          message: '请选择签名类型',
        }
      ],
      // search:true
    },	  {
      "type": "input",
      "label": "机构密钥",
      "prop": "organKey",
      "span": 12,
      // display:false,
      addDisplay:false,
      hide:true

    },	  {
      "type": "input",
      "label": "系统密钥",
      "prop": "sysKey",
      "span": 12,
      "rules": [
        {
          required: false,
          message: '请输入系统密钥',
        },
        { max: 32, message: '长度在 32 个字符内', trigger: 'blur' }
      ],
	  display:false,
      addDisplay:false,
      hide:true
    },
    {
      "type": "input",
      "label": "扩展参数",
      "prop": "extParam",
      "span": 12,
      display:false,
      addDisplay:false,
      hide:true

    },
    {
      "type": "input",
      "label": "描述",
      "prop": "description",
      "span": 12,
      rules: [
        {
          required: false,
          message: '',
        },
        { max: 128, message: '长度在 128 个字符内', trigger: 'blur' }
      ]
    },
    {
      "type": "select",
      "label": "创建人",
      "prop": "createdUserId",
      "span": 12,
      addDisplay:false,
      disabled:true,
      "dicUrl": '/admin/user/userSelect',
    },
    {
      "type": "select",
      "label": "最后更新人",
      "prop": "updatedUserId",
      "span": 12,
      addDisplay:false,
      disabled:true,
      "dicUrl": '/admin/user/userSelect',
    },
    {
      "type": "input",
      "label": "删除标记",
      "prop": "deletedFlag",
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
      "editDisplay": false,
      hide: true
    },
    {
      "type": "datetime",
      "label": "更新时间",
      "prop": "updatedTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      "addDisplay": false ,
      "editDisplay": false,
      hide:true
    }
    ]
}
