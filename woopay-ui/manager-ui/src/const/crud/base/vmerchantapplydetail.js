export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
	"detail":true,
	"labelWidth":120 ,
	"searchLabelWidth":100,
  "column": [
	  {
      "type": "input",
      "label": "唯一主键",
      "prop": "id",
      "span": 12,
			"hide":true,
			"display": false
    },	  {
      "type": "input",
      "label": "申请id",
      "prop": "applyId",
      "span": 12
    },	  {
      "type": "input",
      "label": "主体类型",
      "prop": "organizationType",
      "span": 12
    },	  {
      "type": "input",
      "label": "商户简称",
      "prop": "shortName",
      "span": 12
    },	   {
      "type": "input",
      "label": "联系人证件信息",
      "prop": "contactIdCard",
      "span": 12
    },	  {
      "type": "input",
      "label": "法人手机号",
      "prop": "legalPersonMobileNumber",
      "span": 12
    },	  {
      "type": "input",
      "label": "联系人手机号",
      "prop": "contactMobileNumber",
      "span": 12
    },	  {
      "type": "input",
      "label": "联系人邮箱",
      "prop": "contactEmail",
      "span": 12
    },	  {
      "type": "input",
      "label": "企业信息",
      "prop": "businessInfo",
      "span": 12
    },	  {
      "type": "input",
      "label": "实际控制企业信息",
      "prop": "holdingCompany",
      "span": 12
    },	  {
      "type": "input",
      "label": "补充说明图片",
      "prop": "additionImgs",
      "span": 12,
      display: false
    },	  {
      "type": "input",
      "label": "补充文字说明",
      "prop": "additionDesc",
      "span": 12,
      display: false
    },	  {
      "type": "input",
      "label": "交易授权码",
      "prop": "password",
      "span": 12
    },	  {
      "type": "input",
      "label": "自定义参数",
      "prop": "metadata",
      "span": 12,
	  "hide":true,
	  "display": false		
    }  ,  {
      "type": "textarea",
      "label": "组织机构代码证",
      "prop": "organizationCert",
      "span": 12
    },	  {
      "type": "textarea",
      "label": "税务登记证",
      "prop": "taxRegistrationCert",
      "span": 12
    },	{
      "type": "textarea",
      "label": "营业执照信息",
      "prop": "businessLicense",
      "span": 12,
	 
    },	   {
      "type": "textarea",
      "label": "绑定账户信息",
      "prop": "settleAcct",
      "span": 12
    },	  {
      "type": "textarea",
      "label": "法人证件信息",
      "prop": "legalPersonIdCard",
      "span": 12
    },	
	]
}
