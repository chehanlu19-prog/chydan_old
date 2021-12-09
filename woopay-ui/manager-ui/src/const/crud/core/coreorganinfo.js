import { cardid, isvalidatemobile } from "@/util/validate";
import { checkName } from "@/api/core/coreorganinfo";

var validateName = (rule, value, callback) => {
  if (window.boxType === 'edit') callback()
  let name = /^[\u4E00-\u9FA5A-Za-z0-9_]+$/
  if (value && (!(name).test(value))) {
    callback(new Error('请输入中文、英文、数字包括下划线'))
  } else {
    if (value.length > 32) {
      callback(new Error("长度不能超过32位！"));
    } else {
      var data = { name: value }
      checkName(data).then(response => {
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
  if (window.boxType === 'edit') callback()
  if (isvalidatemobile(value)[0]) {
    callback(new Error(isvalidatemobile(value)[1]));
  } else {
    callback();
  }
};

//校验证件号码
const validateCardid = (rule, value, callback) => {
  if (cardid(value)[0]) {
    callback(new Error(cardid(value)[1]));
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
  "labelWidth": 120,
  "searchLabelWidth": 100,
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
      hide: true,
      "span": 12,
      "rules": [
        {
          required: true,
          message: '请选择类型',
        }
      ],
      display: false
    },
    {
      "type": "select",
      "label": "类型",
      "prop": "userType",
      "dicUrl": '/admin/dict/type/core_user_type',
      "span": 12,
      "rules": [
        {
          required: true,
          message: '请选择类型',
        }
      ],
    },
    {
      "type": "input",
      "label": "名称",
      "prop": "name",
      "span": 12,
      search: true,
      "rules": [
        {
          required: true,
          message: '请输入名称',
        },
        {
          validator: validateName,
          trigger: 'blur'
        }
      ]
    },
    {
      "type": "input",
      "label": "级别",
      "prop": "level",
      "span": 12,
      "rules": [
        {
          required: true,
          message: '请输入级别',
        }
      ],
      hide: true,
      display: false
    },
    {
      "type": "input",
      "label": "星级",
      "prop": "starLevel",
      "span": 12,
      "rules": [
        {
          required: true,
          message: '请输入星级',
        }
      ],
      hide: true,
      display: false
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
    }, {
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
          trigger: 'blur'
        }
      ]
    },
    {
      "type": "select",
      "label": "状态",
      "prop": "status",
      "dicUrl": '/admin/dict/type/core_organ_status',
      search: true,
      "span": 12,
      addDisplay: false,
      "rules": [
        {
          required: true,
          message: '请输入联系人手机号',
        }
      ]
    },
    {
      "type": "input",
      "label": "开户状态",
      "prop": "acctStatus",
      "span": 12,
      display: false
    },
    {
      "type": "select",
      "label": "删除标记",
      "prop": "deletedFlag",
      "dicUrl": '/admin/dict/type/deleted_flag',
      "span": 12,
      display: false,
      hide: true
    },
    {
      "type": "datetime",
      "label": "创建时间",
      "prop": "createdTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      "addDisplay": false,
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
      "addDisplay": false,
      "editDisplay": false,
      hide: true
    }
  ]
}

//企业用户开户信息维护
export const tableOptionCorporation = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "labelWidth": 140,
  "searchLabelWidth": 100,
  "group": [
    {
      "label": '绑卡信息',
      "arrow": false,
      "prop": 'bankAccount',
      "colors":"#F7BA2A",
      "icon": 'el-icon-edit-outline',
      "column": [
        //绑卡信息
        {
          "type": "input",
          "label": "银⾏账户绑定流⽔号",
          "prop": "BindingTxSN",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入银⾏账户绑定流⽔号',
            }],
        },
        {
          "type": "input",
          "label": "绑定银行",
          "prop": "BankID",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入绑定银行',
            }],
        },
        {
          "type": "input",
          "label": "银⾏账户号码",
          "prop": "BankAccountNumber",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入绑定银行',
            }],
        },
        {
          "type": "input",
          "label": "银⾏卡预留手机号码",
          "prop": "BankPhoneNumber",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入银⾏预留手机号码',
            }],
        },
        {
          "type": "input",
          "label": "人民银行联行号",
          "prop": "CNAPSCode",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入人民银行联行号',
            }],
        },
        {
          "type": "input",
          "label": "分支行名称",
          "prop": "BranchName",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入分支行名称',
            }],
        },
        {
          "type": "input",
          "label": "省份",
          "prop": "BankProvince",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入省份',
            }],
        },
        {
          "type": "input",
          "label": "城市",
          "prop": "BankCity",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入城市',
            }],
        },{
          "type": "select",
          "label": "操作标识",
          "prop": "OperationFlag",
          "span": 12,
          "dicUrl": '/admin/dict/type/operation_flag',
          "rules": [
            {
              required: true,
              message: '请选择操作标识',
            }],
        },{
          "type": "select",
          "label": "卡类型",
          "prop": "BankCardType",
          "span": 12,
          "dicUrl": '/admin/dict/type/bankcard_type',
        },{
          "type": "input",
          "label": "用户ID",
          "prop": "UserID",
          display: false,
          "span": 12
        },
      ]
    }, {
      icon: 'el-icon-edit-outline',
      label: '企业信息',
      arrow: false,
      prop: 'corporationInfo',
      column: [
        //企业信息：CorporationInfo
        {
          "type": "input",
          "label": "编号",
          "prop": "OrganId",
          // disabled: true,
          display: false,
          "span": 12
        }, {
          "type": "input",
          "label": "参数名",
          "prop": "ParamName",
          display: false,
          "span": 12
        }, {
          "type": "input",
          "label": "参数值",
          "prop": "ParamValue",
          display: false,
          "span": 12
        },
        {
          "type": "input",
          "label": "企业名称",
          "prop": "CorporationName",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入企业名称',
            }],
        },
        {
          "type": "input",
          "label": "客户简称",
          "prop": "CorporationShort",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入客户简称',
            }],
        },
        {
          "type": "input",
          "label": "分类类别",
          "prop": "CategoryType",
          "span": 12,
          "dicUrl": '/admin/dict/type/category_type',
          "rules": [
            {
              required: true,
              message: '请请入分类类别',
            }],
        },
        {
          "type": "input",
          "label": "企业邮箱",
          "prop": "CorEmail",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入企业邮箱',
            }],
        },
        {
          "type": "input",
          "label": "企业地址",
          "prop": "CorAddress",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入企业地址',
            }],
        },
        {
          "type": "input",
          "label": "省份",
          "prop": "Province",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入省份',
            }],
        },
        {
          "type": "input",
          "label": "城市",
          "prop": "City",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入城市',
            }],
        },
        {
          "type": "input",
          "label": "区/县",
          "prop": "District",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入区县',
            }],
        },
        {
          "type": "input",
          "label": "行业代码",
          "prop": "IndustryBelongType",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入行业代码',
            }],
        },
        {
          "type": "input",
          "label": "通用行业代码",
          "prop": "Industry",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入通用行业代码',
            }],
        },
        {
          "type": "select",
          "label": "企业规模",
          "prop": "Scale",
          "span": 12,
          dicUrl: "/admin/dict/type/scale",
          "rules": [
            {
              required: true,
              message: '请选择企业规模',
            }],
        },
        {
          "type": "input",
          "label": "企业银行账户",
          "prop": "BasicAcctNo",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入企业银行账户',
            }],
        },
        {
          "type": "input",
          "label": "开户许可证核准号",
          "prop": "ApprovalNo",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入开户许可证核准号',
            }],
        },
        {
          "type": "number",
          "label": "注册资本",
          "prop": "AuthCapital",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入注册资本',
            }],
        },
        {
          "type": "input",
          "label": "经营范围",
          "prop": "BusinessScope",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入经营范围',
            }],
        },
        {
          "type": "select",
          "label": "企业类型",
          "prop": "CorType",
          "span": 12,
          dicUrl: "/admin/dict/type/cor_type",
          "rules": [
            {
              required: true,
              message: '请选择企业类型',
            }],
        },
        {
          "type": "input",
          "label": "统一社会信息证代码",
          "prop": "UnifiedSocialCreditCode",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入统一社会信息证代码',
            }],
        },{
          "type": "date",
          "label": "统⼀社会信息证代码发证⽇",
          "prop": "AllLicenceIssDate",
          "span": 12,
        },
        {
          "type": "date",
          "label": "统一社会信息证代码有效期",
          "prop": "AllLicenceExpiryDate",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请选择日期',
            }],
        },
      ]
    }, {
      icon: 'el-icon-edit-outline',
      label: '法人信息',
      arrow: false,
      prop: 'legalPerson',
      column: [
        //法⼈信息：LegalPerson
        {
          "type": "input",
          "label": "法人姓名",
          "prop": "LegalPersonName",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入法人姓名',
            }],
        },
        {
          "type": "select",
          "label": "证件类型",
          "prop": "LegalCredentialType",
          "span": 12,
          dicUrl: "/admin/dict/type/credential_type",
          "rules": [
            {
              required: true,
              message: '请选择证件类型',
            }],
        },
        {
          "type": "input",
          "label": "证件号码",
          "prop": "LegalCredentialNumber",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请选择证件类型',
            }],
        },
        {
          "type": "date",
          "label": "证件发证日",
          "prop": "LegalPersonIssDate",
          "span": 12,
          format: 'yyyy-MM-dd',
          valueFormat: 'yyyyMMdd',
          "rules": [
            {
              required: true,
              message: '请选择证件发证日',
            }],
        },
        {
          "type": "date",
          "label": "证件到期日",
          "prop": "LegalPersonExpiryDate",
          "span": 12,
          format: 'yyyy-MM-dd',
          valueFormat: 'yyyyMMdd',
          "rules": [
            {
              required: true,
              message: '请选择证件到期日',
            }],
        },
        {
          "type": "input",
          "label": "手机号",
          "prop": "LegalPersonContactNumber",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入手机号',
            }],
        },
        {
          "type": "input",
          "label": "法人邮箱",
          "prop": "LegalPersonEmail",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入法人邮箱',
            }],
        },
        {
          "type": "input",
          "label": "控股股东",
          "prop": "Shareholder",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入控股股东',
            }],
        },
        {
          "type": "input",
          "label": "实际控制人",
          "prop": "Controller",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入实际控制人',
            }],
        },        
      ]
    }, {
      //企业开户影印件：CorporationPhoto
      icon: 'el-icon-edit-outline',
      label: '企业开户影印件',
      arrow: false,
      prop: 'corporationPhoto',
      column: [
        {
          "type": "upload",
          "label": "统⼀社会代码征",
          "prop": "unifiedSocialCreditImage",
          formslot: true,
          action: "/admin/sys-file/upload",
          listType: 'picture-img',
          span: 24,
          "rules": [
            {
              required: true,
              message: '请上传统⼀社会代码征',
            }],
        },
        {
          "type": "upload",
          "label": "开户证明",
          "prop": "approvalImage",
          formslot: true,
          action: "/admin/sys-file/upload",
          listType: 'picture-img',
          span: 24,
          "rules": [
            {
              required: true,
              message: '请上传开户证明',
            }],

        },
        {
          "type": "upload",
          "label": "法人证件人像面",
          "prop": "legalPersonFace",
          formslot: true,
          action: "/admin/sys-file/upload",
          listType: 'picture-img',
          span: 24,
          "rules": [
            {
              required: true,
              message: '请上传证件头像面',
            }],
        },
        {
          "type": "upload",
          "label": "法人证件国徽面",
          "prop": "legalPersonTna",
          formslot: true,
          action: "/admin/sys-file/upload",
          listType: 'picture-img',
          span: 24,
          "rules": [
            {
              required: true,
              message: '请上传证件国徽面',
            }],

        },
      ]
    }, 
   //经办⼈信息：Consignee
    // {
    //   icon: 'el-icon-edit-outline',
    //   label: '经办⼈信息',
    //   arrow: false,
    //   prop: 'consignee',
    //   column: [
    //     {
    //       "type": "input",
    //       "label": "经办人姓名",
    //       "prop": "ConsigneeName",
    //       "span": 12,
    //       "rules": [
    //         {
    //           required: true,
    //           message: '请输入经办人姓名',
    //         }],
    //     },
    //     {
    //       "type": "select",
    //       "label": "经办人证件类型",
    //       "prop": "ConsigneeCredentialType",
    //       "span": 12,
    //       dicUrl: "/admin/dict/type/credential_type",
    //       "rules": [
    //         {
    //           required: true,
    //           message: '请选择经办人证件类型',
    //         }],
    //     },
    //     {
    //       "type": "input",
    //       "label": "经办人证件号码",
    //       "prop": "ConsigneeCredentialNumber",
    //       "span": 12,
    //       "rules": [
    //         {
    //           required: true,
    //           message: '请输入经办人证件号码',
    //         }],
    //     },
    //     {
    //       "type": "date",
    //       "label": "经办人证件开始日期",
    //       "prop": "ConsigneeIssDate",
    //       "span": 12,
    //       format: 'yyyy-MM-dd',
    //       valueFormat: 'yyyyMMdd',
    //       "rules": [
    //         {
    //           required: true,
    //           message: '请选择经办人证件开始日期',
    //         }],
    //     },
    //     {
    //       "type": "date",
    //       "label": "经办人证件结束日期",
    //       "prop": "ConsigneeExpiryDate",
    //       "span": 12,
    //       format: 'yyyy-MM-dd',
    //       valueFormat: 'yyyyMMdd',
    //       "rules": [
    //         {
    //           required: true,
    //           message: '请选择经办人证件结束日期',
    //         }],
    //     },
    //     {
    //       "type": "input",
    //       "label": "经办人手机号码",
    //       "prop": "ConsigneeContactNumber",
    //       "span": 12,
    //       "rules": [
    //         {
    //           required: true,
    //           message: '请输入经办人手机号码',
    //         }],
    //     },
    //     {
    //       "type": "input",
    //       "label": "实际收益人",
    //       "prop": "Beneficiary",
    //       "span": 12,
    //       "rules": [
    //         {
    //           required: true,
    //           message: '请输入实际收益人',
    //         }],
    //     },
    //   ]
    // }, {
    //   icon: 'el-icon-edit-outline',
    //   label: '经办⼈影印件',
    //   arrow: false,
    //   prop: 'consigneePhoto',
    //   column: [
    //     //经办⼈影印件：ConsigneePhoto
    //     {
    //       "type": "upload",
    //       "label": "经办人证件人像面",
    //       "prop": "consigneeFace",
    //       formslot: true,
    //       action: "/admin/sys-file/upload",
    //       listType: 'picture-img',
    //       span: 24,
    //       "rules": [
    //         {
    //           required: true,
    //           message: '请上传经办人证件人像面',
    //         }],
    //     },
    //     {
    //       "type": "upload",
    //       "label": "经办人证件国徽面",
    //       "prop": "consigneeTna",
    //       formslot: true,
    //       action: "/admin/sys-file/upload",
    //       listType: 'picture-img',
    //       span: 24,
    //       "rules": [
    //         {
    //           required: true,
    //           message: '请上传经办人证件国徽面',
    //         }
    //       ]
    //     }
    //   ],
    // },
],
    }

export const tableOptionIndividual = {
    "border": true,
    "index": true,
    "indexLabel": "序号",
    "stripe": true,
    "menuAlign": "center",
    "align": "center",
    "searchMenuSpan": 6,
    "labelWidth": 120,
    "searchLabelWidth": 100,
    column: [
      {
        "type": "input",
        "label": "编号",
        "prop": "organId",
        disabled: true,
        "span": 12
      }, {
        "type": "input",
        "label": "参数名",
        "prop": "paramName",
        display: false,
        "span": 12
      }, {
        "type": "input",
        "label": "参数值",
        "prop": "paramValue",
        display: false,
        "span": 12
      },
      {
        "type": "input",
        "label": "开户手机号",
        "prop": "phoneNumber",
        "span": 12,
        "rules": [
          {
            required: true,
            message: '请输入开户手机号',
          }],
      },
      {
        "type": "input",
        "label": "用户姓名",
        "prop": "userName",
        "span": 12,
        "rules": [
          {
            required: true,
            message: '请输入用户姓名',
          }],
      },
      {
        "type": "select",
        "label": "证件类型",
        "prop": "credentialType",
        "span": 12,
        "dicUrl": '/admin/dict/type/credential_type',
        "rules": [
          {
            required: true,
            message: '请选择证件类型',
          }],
      },
      {
        "type": "input",
        "label": "证件号码",
        "prop": "credentialNumber",
        "span": 12,
        "rules": [
          {
            required: true,
            message: '请输入证件号码',
          }],
      },
      {
        "type": "date",
        "label": "证件发件日期",
        "prop": "issDate",
        "span": 12,
        format: 'yyyy-MM-dd',
        valueFormat: 'yyyyMMdd',
        "rules": [
          {
            required: true,
            message: '请选择证件发件日期',
          }],
      },
      {
        "type": "date",
        "label": "证件到期日",
        "prop": "expiryDate",
        "span": 12,
        format: 'yyyy-MM-dd',
        valueFormat: 'yyyyMMdd',
        "rules": [
          {
            required: true,
            message: '请选择证件到期日',
          }],
      },
      {
        "type": "input",
        "label": "联系地址",
        "prop": "indAddress",
        "span": 12,
        "rules": [
          {
            required: true,
            message: '请输入联系地址',
          }],
      },
      {
        "type": "input",
        "label": "身份证地址",
        "prop": "credentialAddress",
        "span": 12,
        "rules": [
          {
            required: true,
            message: '请输入身份证地址',
          }],
      },
      {
        "type": "upload",
        "label": "证件头像面",
        "prop": "indFace",
        formslot: true,
        action: "/admin/sys-file/upload",
        listType: 'picture-img',
        span: 24,
        "rules": [
          {
            required: true,
            message: '请上传证件头像面',
          }],
      },
      {
        "type": "upload",
        "label": "证件国徽面",
        "prop": "indTna",
        formslot: true,
        action: "/admin/sys-file/upload",
        listType: 'picture-img',
        span: 24,
        "rules": [
          {
            required: true,
            message: '请上传证件国徽面',
          }],

      }
    ]
  }
//个人工商体开户信息维护
export const tableOptionRetailer = {
    "border": true,
    "index": true,
    "indexLabel": "序号",
    "stripe": true,
    "menuAlign": "center",
    "align": "center",
    "searchMenuSpan": 6,
    "labelWidth": 140,
    "searchLabelWidth": 100,
    "group": [
      {
        "label": '绑卡信息',
        "arrow": false,
        "prop": 'bankAccount',
        "icon": 'el-icon-edit-outline',
        "column": [
          //绑卡信息
          {
            "type": "input",
            "label": "银⾏账户绑定流⽔号",
            "prop": "BindingTxSN",
            "span": 12,
            "rules": [
              {
                required: true,
                message: '请输入银⾏账户绑定流⽔号',
              }],
          },
          {
            "type": "input",
            "label": "绑定银行",
            "prop": "BankID",
            "span": 12,
            "rules": [
              {
                required: true,
                message: '请输入绑定银行',
              }],
          },
          {
            "type": "input",
            "label": "银⾏账户号码",
            "prop": "BankAccountNumber",
            "span": 12,
            "rules": [
              {
                required: true,
                message: '请输入绑定银行',
              }],
          },
          {
            "type": "input",
            "label": "银⾏账户号码",
            "prop": "BankPhoneNumber",
            "span": 12,
            "rules": [
              {
                required: true,
                message: '请输入银⾏账户号码',
              }],
          },
          {
            "type": "input",
            "label": "人民银行联行号",
            "prop": "CNAPSCode",
            "span": 12,
            "rules": [
              {
                required: true,
                message: '请输入人民银行联行号',
              }],
          },
          {
            "type": "input",
            "label": "分支行名称",
            "prop": "BranchName",
            "span": 12,
            "rules": [
              {
                required: true,
                message: '请输入分支行名称',
              }],
          },
          {
            "type": "input",
            "label": "省份",
            "prop": "BankProvince",
            "span": 12,
            "rules": [
              {
                required: true,
                message: '请输入省份',
              }],
          },
          {
            "type": "input",
            "label": "城市",
            "prop": "BankCity",
            "span": 12,
            "rules": [
              {
                required: true,
                message: '请输入城市',
              }],
          },{
            "type": "select",
            "label": "操作标识",
            "prop": "OperationFlag",
            "span": 12,
            "dicUrl": '/admin/dict/type/operation_flag',
            "rules": [
              {
                required: true,
                message: '请选择操作标识',
              }],
          },{
            "type": "select",
            "label": "卡类型",
            "prop": "BankCardType",
            "span": 12,
            "dicUrl": '/admin/dict/type/bankcard_type',
          },{
            "type": "input",
            "label": "用户ID",
            "prop": "UserID",
            display: false,
            "span": 12
          },]
      }, {
        "label": '经营者证件信息',
        "arrow": false,
        "prop": 'retailerCertInfo',
        "icon": 'el-icon-edit-outline',
        "column": [
          {
            "type": "input",
            "label": "编号",
            "prop": "organId",
            disabled: true,
            display: false,
            "span": 12
          }, {
            "type": "input",
            "label": "参数名",
            "prop": "paramName",
            display: false,
            "span": 12
          }, {
            "type": "input",
            "label": "参数值",
            "prop": "paramValue",
            display: false,
            "span": 12
          },
          {
            "type": "input",
            "label": "姓名",
            "prop": "ManagerName",
            "span": 12,
            "rules": [
              {
                required: true,
                message: '请输入姓名',
              }],
          },
          {
            "type": "select",
            "label": "证件类型",
            "prop": "ManagerCredentialType",
            "span": 12,
            "dicUrl": '/admin/dict/type/credential_type',
            "rules": [
              {
                required: true,
                message: '请选择证件类型',
              }],
          },
          {
            "type": "input",
            "label": "证件号码",
            "prop": "ManagerCredentialNumber",
            "span": 12,
            "rules": [
              {
                required: true,
                message: '请输入证件号码',
              }],
          },
          {
            "type": "date",
            "label": "证件发证日期",
            "prop": "ManagerIssDate",
            "span": 12,
            format: 'yyyy-MM-dd',
            valueFormat: 'yyyyMMdd',
            "rules": [
              {
                required: true,
                message: '请选择证件发件日期',
              }],
          },
          {
            "type": "date",
            "label": "证件到期日",
            "prop": "ManagerExpiryDate",
            "span": 12,
            format: 'yyyy-MM-dd',
            valueFormat: 'yyyyMMdd',
            "rules": [
              {
                required: true,
                message: '请选择证件到期日',
              }],
          },
          {
            "type": "input",
            "label": "经营者身份证地址",
            "prop": "ManagerCredentialAddress",
            "span": 12,
            "rules": [
              {
                required: true,
                message: '请输入经营者身份证地址',
              }],
          },
          {
            "type": "select",
            "label": "职业",
            "prop": "ManagerOccupation",
            "span": 12,
            "dicUrl": '/admin/dict/type/manager_occupation',
            "rules": [
              {
                required: true,
                message: '请选择职业',
              }],
          },
        ]
      }, {
        "label": '经营者⼯商信息',
        "arrow": false,
        "prop": 'RetailerRegNumber',
        "icon": 'el-icon-edit-outline',
        "column": [
          {
            "type": "input",
            "label": "个体工商注册号码",
            "prop": "retailerRegNumber",
            "span": 12,
            "rules": [
              {
                required: true,
                message: '请输入个体工商注册号码',
              }],
          },
          {
            "type": "input",
            "label": "个体工商字号",
            "prop": "RetailerName",
            "span": 12,
            "rules": [
              {
                required: true,
                message: '请输入个体工商字号',
              }],
          },
          {
            "type": "select",
            "label": "组成形式",
            "prop": "RetailerFormation",
            "span": 12,
            "dicUrl": '/admin/dict/type/retailer_formation',
            "rules": [
              {
                required: true,
                message: '请选择组成形式',
              }],
          },
          {
            "type": "input",
            "label": "经营地址",
            "prop": "RetailerAddress",
            "span": 12,
            "rules": [
              {
                required: true,
                message: '请输入经营地址',
              }],
          },
          {
            "type": "input",
            "label": "省份",
            "prop": "RetailerProvince",
            "span": 12,
            "rules": [
              {
                required: true,
                message: '请输入省份',
              }],
          },
          {
            "type": "input",
            "label": "城市",
            "prop": "RetailerCity",
            "span": 12,
            "rules": [
              {
                required: true,
                message: '请输入城市',
              }],
          },
          {
            "type": "input",
            "label": "区/县",
            "prop": "RetailerDistrict",
            "span": 12,
            "rules": [
              {
                required: true,
                message: '请输入区/县',
              }],
          },
        ]
      }, {
        "label": '经营者影印件',
        "arrow": false,
        "prop": 'retailerPhoto',
        "icon": 'el-icon-edit-outline',
        "column": [
          {
            "type": "upload",
            "label": "个体工商营业执照",
            "prop": "retailerLicenseImg",
            formslot: true,
            action: "/admin/sys-file/upload",
            listType: 'picture-img',
            span: 24,
            "rules": [
              {
                required: true,
                message: '请上传营业执照',
              }],
          },{
            "type": "upload",
            "label": "身份证人像面",
            "prop": "managerCredentialFace",
            formslot: true,
            action: "/admin/sys-file/upload",
            listType: 'picture-img',
            span: 24,
            "rules": [
              {
                required: true,
                message: '请上传身份证人像面',
              }],
          },
          {
            "type": "upload",
            "label": "身份证国徽面",
            "prop": "managerCredentialTna",
            formslot: true,
            action: "/admin/sys-file/upload",
            listType: 'picture-img',
            span: 24,
            "rules": [
              {
                required: true,
                message: '请上传身份证国徽面',
              }],
          }
        ]
      }
    ],
    
  }

// 企业用户开户
export const openAccountCorporationOption = {
  "tabs": true,
  "tabsActive":1,
  "labelWidth": 140,
  "group": [
    {
      //企业开户影印件：CorporationPhoto
      icon: 'el-icon-edit-outline',
      label: '企业开户影印件',
      arrow: false,
      prop: 'CorporationPhoto',
      column: [
        {
          "type": "upload",
          "label": "统⼀社会代码征",
          "prop": "unifiedSocialCreditImage",
          formslot: true,
          action: "/admin/sys-file/upload",
          listType: 'picture-img',
          span: 24,
          "rules": [
            {
              required: true,
              message: '请上传统⼀社会代码征',
            }],
        },
        {
          "type": "upload",
          "label": "开户证明",
          "prop": "approvalImage",
          formslot: true,
          action: "/admin/sys-file/upload",
          listType: 'picture-img',
          span: 24,
          "rules": [
            {
              required: true,
              message: '请上传开户证明',
            }],

        },
        {
          "type": "upload",
          "label": "法人证件人像面",
          "prop": "legalPersonFace",
          formslot: true,
          action: "/admin/sys-file/upload",
          listType: 'picture-img',
          span: 24,
          "rules": [
            {
              required: true,
              message: '请上传证件头像面',
            }],
        },
        {
          "type": "upload",
          "label": "法人证件国徽面",
          "prop": "legalPersonTna",
          formslot: true,
          action: "/admin/sys-file/upload",
          listType: 'picture-img',
          span: 24,
          "rules": [
            {
              required: true,
              message: '请上传证件国徽面',
            }],

        },
      ]
    },{
      "label": '绑卡申请',
      "arrow": false,
      "prop": 'BankAccount',
      "colors":"#F7BA2A",
      "icon": 'el-icon-edit-outline',
      "column": [
        //绑卡信息
        {
          "type": "input",
          "label": "银⾏账户绑定流⽔号",
          "prop": "BindingTxSN",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入银⾏账户绑定流⽔号',
            }],
        },
        {
          "type": "input",
          "label": "绑定银行",
          "prop": "BankID",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入绑定银行',
            }],
        },
        {
          "type": "input",
          "label": "银⾏账户号码",
          "prop": "BankAccountNumber",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入绑定银行',
            }],
        },
        {
          "type": "input",
          "label": "银⾏预留手机号码",
          "prop": "BankPhoneNumber",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入银⾏预留手机号码',
            }],
        },
        {
          "type": "input",
          "label": "人民银行联行号",
          "prop": "CNAPSCode",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入人民银行联行号',
            }],
        },
        {
          "type": "input",
          "label": "分支行名称",
          "prop": "BranchName",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入分支行名称',
            }],
        },
        {
          "type": "input",
          "label": "省份",
          "prop": "BankProvince",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入省份',
            }],
        },
        {
          "type": "input",
          "label": "城市",
          "prop": "BankCity",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入城市',
            }],
        },{
          "type": "select",
          "label": "操作标识",
          "prop": "OperationFlag",
          "span": 12,
          "dicUrl": '/admin/dict/type/operation_flag',
          "rules": [
            {
              required: true,
              message: '请选择操作标识',
            }],
        },
        {
          "type": "select",
          "label": "卡类型",
          "prop": "BankCardType",
          "span": 12,
          "dicUrl": '/admin/dict/type/bankcard_type',
          "rules": [
            {
              required: true,
              message: '请选择卡类型',
            }],
        },
      ]
    },{
      "label": '绑卡确认',
      "arrow": false,
      "prop": 'bankAccount',//?文档里没有字段名
      "colors":"#F7BA2A",
      "icon": 'el-icon-edit-outline',
      "column": [
        {
          "type": "input",
          "label": "银行绑定账户流水",
          "prop": "TxSN",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入银行绑定账户流水',
            }],
        },
        {
          "type": "select",
          "label": "验证方式",
          "prop": "VerifyWay",
          "dicUrl": '/admin/dict/type/operation_flag',
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入绑定银行',
            }],
        },
        {
          "type": "input",
          "label": "短信验证码",
          "prop": "SMSCode",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入短信验证码',
            }],
        },
        {
          "type": "input",
          "label": "打款金额",
          "prop": "Amount",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入打款金额',
            }],
        },
      ]
    }, {
      icon: 'el-icon-edit-outline',
      label: '企业信息',
      arrow: false,
      prop: 'CorporationInfo',
      column: [
        //企业信息：CorporationInfo
        {
          "type": "input",
          "label": "编号",
          "prop": "OrganId",
          disabled: false,
          "span": 12
        }, {
          "type": "input",
          "label": "参数名",
          "prop": "ParamName",
          display: false,
          "span": 12
        }, {
          "type": "input",
          "label": "参数值",
          "prop": "ParamValue",
          display: false,
          "span": 12
        },
        {
          "type": "input",
          "label": "企业名称",
          "prop": "CorporationName",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入企业名称',
            }],
        },
        {
          "type": "input",
          "label": "客户简称",
          "prop": "CorporationShort",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入客户简称',
            }],
        },
        {
          "type": "input",
          "label": "分类类别",
          "prop": "CategoryType",
          "span": 12,
          "dicUrl": '/admin/dict/type/category_type',
          "rules": [
            {
              required: true,
              message: '请请入分类类别',
            }],
        },
        {
          "type": "input",
          "label": "企业邮箱",
          "prop": "CorEmail",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入企业邮箱',
            }],
        },
        {
          "type": "input",
          "label": "企业地址",
          "prop": "CorAddress",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入企业地址',
            }],
        },
        {
          "type": "input",
          "label": "省份",
          "prop": "Province",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入省份',
            }],
        },
        {
          "type": "input",
          "label": "城市",
          "prop": "City",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入城市',
            }],
        },
        {
          "type": "input",
          "label": "区/县",
          "prop": "District",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入区县',
            }],
        },
        {
          "type": "input",
          "label": "行业代码",
          "prop": "IndustryBelongType",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入行业代码',
            }],
        },
        {
          "type": "input",
          "label": "通用行业代码",
          "prop": "Industry",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入通用行业代码',
            }],
        },
        {
          "type": "select",
          "label": "企业规模",
          "prop": "Scale",
          "span": 12,
          dicUrl: "/admin/dict/type/scale",
          "rules": [
            {
              required: true,
              message: '请选择企业规模',
            }],
        },
        {
          "type": "input",
          "label": "企业银行账户",
          "prop": "BasicAcctNo",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入企业银行账户',
            }],
        },
        {
          "type": "input",
          "label": "开户许可证核准号",
          "prop": "ApprovalNo",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入开户许可证核准号',
            }],
        },
        {
          "type": "number",
          "label": "注册资本",
          "prop": "AuthCapital",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入注册资本',
            }],
        },
        {
          "type": "input",
          "label": "经营范围",
          "prop": "BusinessScope",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入经营范围',
            }],
        },
        {
          "type": "select",
          "label": "企业类型",
          "prop": "CorType",
          "span": 12,
          dicUrl: "/admin/dict/type/cor_type",
          "rules": [
            {
              required: true,
              message: '请选择企业类型',
            }],
        },
        {
          "type": "input",
          "label": "统一社会信息证代码",
          "prop": "UnifiedSocialCreditCode",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入统一社会信息证代码',
            }],
        },{
          "type": "date",
          "label": "统⼀社会信息证代码发证⽇",
          "prop": "AllLicenceIssDate",
          "span": 12,
        },
        {
          "type": "date",
          "label": "统一社会信息证代码有效期",
          "prop": "AllLicenceExpiryDate",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请选择日期',
            }],
        },
        //法⼈信息：LegalPerson
        {
          "type": "input",
          "label": "法人姓名",
          "prop": "LegalPersonName",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入法人姓名',
            }],
        },
        {
          "type": "select",
          "label": "证件类型",
          "prop": "LegalCredentialType",
          "span": 12,
          dicUrl: "/admin/dict/type/credential_type",
          "rules": [
            {
              required: true,
              message: '请选择证件类型',
            }],
        },
        {
          "type": "input",
          "label": "证件号码",
          "prop": "LegalCredentialNumber",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请选择证件类型',
            }],
        },
        {
          "type": "date",
          "label": "证件发证日",
          "prop": "LegalPersonIssDate",
          "span": 12,
          format: 'yyyy-MM-dd',
          valueFormat: 'yyyyMMdd',
          "rules": [
            {
              required: true,
              message: '请选择证件发证日',
            }],
        },
        {
          "type": "date",
          "label": "证件到期日",
          "prop": "LegalPersonExpiryDate",
          "span": 12,
          format: 'yyyy-MM-dd',
          valueFormat: 'yyyyMMdd',
          "rules": [
            {
              required: true,
              message: '请选择证件到期日',
            }],
        },
        {
          "type": "input",
          "label": "手机号",
          "prop": "LegalPersonContactNumber",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入手机号',
            }],
        },
        {
          "type": "input",
          "label": "法人邮箱",
          "prop": "LegalPersonEmail",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入法人邮箱',
            }],
        },
        {
          "type": "input",
          "label": "控股股东",
          "prop": "Shareholder",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入控股股东',
            }],
        },
        {
          "type": "input",
          "label": "实际控制人",
          "prop": "Controller",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入实际控制人',
            }],
        }, 
      ]
    },{
      "label": '签约入网',
      "arrow": false,
      "prop": 'bankAccount',//?文档里没有字段名
      "colors":"#F7BA2A",
      "icon": 'el-icon-edit-outline',
      "column": [
        {
          "type": "input",
          "label": "协议模板编号",
          "prop": "ProtocolNumber",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入协议模板编号',
            }],
        },
      ]
    },{
      "label": '进件',
      "arrow": false,
      "prop": 'bankAccount',//?文档里没有字段名
      "colors":"#F7BA2A",
      "icon": 'el-icon-edit-outline',
      "column": [
        {
          "type": "input",
          "label": "协议模板编号",
          "prop": "BindingTxSN",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入协议模板编号',
            }],
        },
        {
          "type": "select",
          "label": "支付方式",
          "prop": "PayWay",
          "dicUrl": "/admin/dict/type/pay_way",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请选择支付方式',
            }],
        },{
          "type": "input",
          "label": "行业类别",
          "prop": "Category",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入行业类别',
            }],
        },{
          "type": "select",
          "label": "支付类别",
          "prop": "PayType",
          "dicUrl": "/admin/dict/type/pay_type",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请选择支付类别',
            }],
        },{
          "type": "input",
          "label": "AppID",
          "prop": "AppID",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入AppID',
            }],
        },{
          "type": "input",
          "label": "AuthPath",
          "prop": "AuthPath",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入AuthPath',
            }],
        },
        
      ]
    },

    // {
    //   //经办⼈信息：Consignee
    //   icon: 'el-icon-edit-outline',
    //   label: '经办⼈信息',
    //   arrow: false,
    //   prop: 'consignee',
    //   column: [
    //     {
    //       "type": "input",
    //       "label": "经办人姓名",
    //       "prop": "consigneeName",
    //       "span": 12,
    //       "rules": [
    //         {
    //           required: true,
    //           message: '请输入经办人姓名',
    //         }],
    //     },
    //     {
    //       "type": "select",
    //       "label": "经办人证件类型",
    //       "prop": "consigneeCredentialType",
    //       "span": 12,
    //       dicUrl: "/admin/dict/type/credential_type",
    //       "rules": [
    //         {
    //           required: true,
    //           message: '请选择经办人证件类型',
    //         }],
    //     },
    //     {
    //       "type": "input",
    //       "label": "经办人证件号码",
    //       "prop": "consigneeCredentialNumber",
    //       "span": 12,
    //       "rules": [
    //         {
    //           required: true,
    //           message: '请输入经办人证件号码',
    //         }],
    //     },
    //     {
    //       "type": "date",
    //       "label": "经办人证件开始日期",
    //       "prop": "consigneeIssDate",
    //       "span": 12,
    //       format: 'yyyy-MM-dd',
    //       valueFormat: 'yyyyMMdd',
    //       "rules": [
    //         {
    //           required: true,
    //           message: '请选择经办人证件开始日期',
    //         }],
    //     },
    //     {
    //       "type": "date",
    //       "label": "经办人证件结束日期",
    //       "prop": "consigneeExpiryDate",
    //       "span": 12,
    //       format: 'yyyy-MM-dd',
    //       valueFormat: 'yyyyMMdd',
    //       "rules": [
    //         {
    //           required: true,
    //           message: '请选择经办人证件结束日期',
    //         }],
    //     },
    //     {
    //       "type": "input",
    //       "label": "经办人手机号码",
    //       "prop": "consigneeContactNumber",
    //       "span": 12,
    //       "rules": [
    //         {
    //           required: true,
    //           message: '请输入经办人手机号码',
    //         }],
    //     },
    //     {
    //       "type": "input",
    //       "label": "实际收益人",
    //       "prop": "beneficiary",
    //       "span": 12,
    //       "rules": [
    //         {
    //           required: true,
    //           message: '请输入实际收益人',
    //         }],
    //     },
    //   ]
    // }, {
    //   icon: 'el-icon-edit-outline',
    //   label: '经办⼈影印件',
    //   arrow: false,
    //   prop: 'consigneePhoto',
    //   column: [
    //     //经办⼈影印件：ConsigneePhoto
    //     {
    //       "type": "upload",
    //       "label": "经办人证件人像面",
    //       "prop": "consigneeFace",
    //       formslot: true,
    //       action: "/admin/sys-file/upload",
    //       listType: 'picture-img',
    //       span: 24,
    //       "rules": [
    //         {
    //           required: true,
    //           message: '请上传经办人证件人像面',
    //         }],
    //     },
    //     {
    //       "type": "upload",
    //       "label": "经办人证件国徽面",
    //       "prop": "consigneeTna",
    //       formslot: true,
    //       action: "/admin/sys-file/upload",
    //       listType: 'picture-img',
    //       span: 24,
    //       "rules": [
    //         {
    //           required: true,
    //           message: '请上传经办人证件国徽面',
    //         }
    //       ]
    //     }
    //   ],
    // },
],
}

// 个人工商体用户开户
export const openAccountRetailerOption = {
  "tabs": true,
  "tabsActive":1,
  "labelWidth": 140,
  "group": [
    {
      "label": '绑卡信息',
      "arrow": false,
      "prop": 'bankAccount',
      "icon": 'el-icon-edit-outline',
      "column": [
        //绑卡信息
        {
          "type": "input",
          "label": "银⾏账户绑定流⽔号",
          "prop": "bindingTxSN",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入银⾏账户绑定流⽔号',
            }],
        },
        {
          "type": "input",
          "label": "绑定银行",
          "prop": "bankID",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入绑定银行',
            }],
        },
        {
          "type": "input",
          "label": "银⾏账户号码",
          "prop": "bankAccountNumber",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入绑定银行',
            }],
        },
        {
          "type": "input",
          "label": "银⾏账户号码",
          "prop": "bankPhoneNumber",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入银⾏账户号码',
            }],
        },
        {
          "type": "input",
          "label": "人民银行联行号",
          "prop": "CNAPSCode",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入人民银行联行号',
            }],
        },
        {
          "type": "input",
          "label": "分支行名称",
          "prop": "branchName",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入分支行名称',
            }],
        },
        {
          "type": "input",
          "label": "省份",
          "prop": "bankProvince",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入省份',
            }],
        },
        {
          "type": "input",
          "label": "城市",
          "prop": "bankCity",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入城市',
            }],
        },{
          "type": "select",
          "label": "操作标识",
          "prop": "operationFlag",
          "span": 12,
          "dicUrl": '/admin/dict/type/operation_flag',
          "rules": [
            {
              required: true,
              message: '请选择操作标识',
            }],
        },
        {
          "type": "select",
          "label": "卡类型",
          "prop": "BankCardType",
          "span": 12,
          "dicUrl": '/admin/dict/type/bankcard_type',
          "rules": [
            {
              required: true,
              message: '请选择卡类型',
            }]
        }]
    }, {
      "label": '经营者证件信息',
      "arrow": false,
      "prop": 'retailerCertInfo',
      "icon": 'el-icon-edit-outline',
      "column": [
        // {
        //   "type": "input",
        //   "label": "编号",
        //   "prop": "organId",
        //   disabled: false,
        //   "span": 12
        // }, {
        //   "type": "input",
        //   "label": "参数名",
        //   "prop": "paramName",
        //   display: false,
        //   "span": 12
        // }, {
        //   "type": "input",
        //   "label": "参数值",
        //   "prop": "paramValue",
        //   display: false,
        //   "span": 12
        // },
        {
          "type": "input",
          "label": "经营者姓名",
          "prop": "managerName",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入姓名',
            }],
        },
        {
          "type": "select",
          "label": "经营者证件类型",
          "prop": "managerCredentialType",
          "span": 12,
          "dicUrl": '/admin/dict/type/credential_type',
          "rules": [
            {
              required: true,
              message: '请选择证件类型',
            }],
        },
        {
          "type": "input",
          "label": "经营者证件号码",
          "prop": "managerCredentialNumber",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入证件号码',
            }],
        },
        {
          "type": "date",
          "label": "经营者证件发证日期",
          "prop": "managerIssDate",
          "span": 12,
          format: 'yyyy-MM-dd',
          valueFormat: 'yyyyMMdd',
          "rules": [
            {
              required: true,
              message: '请选择证件发件日期',
            }],
        },
        {
          "type": "date",
          "label": "经营者证件到期日",
          "prop": "managerExpiryDate",
          "span": 12,
          format: 'yyyy-MM-dd',
          valueFormat: 'yyyyMMdd',
          "rules": [
            {
              required: true,
              message: '请选择证件到期日',
            }],
        },
        {
          "type": "input",
          "label": "经营者身份证地址",
          "prop": "managerCredentialAddress",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入经营者身份证地址',
            }],
        },
        {
          "type": "select",
          "label": "经营者职业",
          "prop": "managerOccupation",
          "span": 12,
          "dicUrl": '/admin/dict/type/manager_occupation',
          "rules": [
            {
              required: true,
              message: '请选择职业',
            }],
        },
      ]
    }, {
      "label": '经营者⼯商信息',
      "arrow": false,
      "prop": 'retailerBussInfo',
      "icon": 'el-icon-edit-outline',
      "column": [
        {
          "type": "input",
          "label": "个体工商注册号码",
          "prop": "retailerRegNumber",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入个体工商注册号码',
            }],
        },
        {
          "type": "input",
          "label": "个体工商字号",
          "prop": "retailerName",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入个体工商字号',
            }],
        },
        {
          "type": "select",
          "label": "组成形式",
          "prop": "retailerFormation",
          "span": 12,
          "dicUrl": '/admin/dict/type/retailer_formation',
          "rules": [
            {
              required: true,
              message: '请选择组成形式',
            }],
        },
        {
          "type": "input",
          "label": "经营地址",
          "prop": "retailerAddress",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入经营地址',
            }],
        },
        {
          "type": "input",
          "label": "省份",
          "prop": "retailerProvince",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入省份',
            }],
        },
        {
          "type": "input",
          "label": "城市",
          "prop": "retailerCity",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入城市',
            }],
        },
        {
          "type": "input",
          "label": "区县",
          "prop": "retailerDistrict",
          "span": 12,
          "rules": [
            {
              required: true,
              message: '请输入区县',
            }],
        },
      ]
    },
    {
      "label": '经营者影印件',
      "arrow": false,
      "prop": 'retailerPhoto',
      "icon": 'el-icon-edit-outline',
      "column": [
        {
          "type": "upload",
          "label": "个体工商营业执照",
          "prop": "retailerLicenseImg",
          formslot: true,
          action: "/admin/sys-file/upload",
          listType: 'picture-img',
          span: 24,
          "rules": [
            {
              required: true,
              message: '请上传营业执照',
            }],
        },{
          "type": "upload",
          "label": "身份证人像面",
          "prop": "managerCredentialFace",
          formslot: true,
          action: "/admin/sys-file/upload",
          listType: 'picture-img',
          span: 24,
          "rules": [
            {
              required: true,
              message: '请上传身份证人像面',
            }],
        },
        {
          "type": "upload",
          "label": "身份证国徽面",
          "prop": "managerCredentialTna",
          formslot: true,
          action: "/admin/sys-file/upload",
          listType: 'picture-img',
          span: 24,
          "rules": [
            {
              required: true,
              message: '请上传身份证国徽面',
            }],

        }
      ]
    },
  ],
  
}
