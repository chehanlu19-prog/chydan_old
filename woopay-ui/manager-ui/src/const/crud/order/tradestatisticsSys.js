import {option} from "@/const/setting";

export const tableOption = {
  title:'商户交易统计表',
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  addBtn:false,
  menu:false,
  searchslot:true,
  excelBtn:false,
  slot:true,
  "column": [
    // {
    //   width: 200,
    //   label: '选择维度',
    //   prop: "flag",
    //   type: 'select',
    //   search: "true",
    //   value:2,
    //   rules:[{
    //     type:'number',
    //     required:true,
    //     message:'请选择平台或者商户',
    //   }],
    //   dicData: [{label: '平台', value: 1}, {label: '商户', value: 2}],
    //   hide: true,
    //   display:false
    // },
    {
      "type": "input",
      "label": "主键",
      "prop": "id",
      "span": 12,
        hide:true
    },	  {
      "type": "select",
      "label": "业务系统",
      "prop": "bizSysId",
      "span": 12,
      hide:false,
      props: {
        label: 'name',
        value: 'bizSysId'
      },
      "search": "true",
      // cascaderItem: ['accountSysId'],
      "editDisabled":true,
      "dicUrl": '/base/bizsysinfo/getSysIdName',
      dicFormatter:(res)=>{
        return res.data;//返回字典的层级结构
      }},
    {
      "type": "input",
      "label": "商户",
      "prop": "merchantId",
      "span": 12,
      search: "true",
      hide: true
    },	  {
      "type": "daterange",
      "label": "交易日期",
      "prop": "tradeDate",
      searchRange: true,
      "span": 12,
      search:true,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyyMMdd'

    },	  {
      "type": "input",
      "label": "商户交易总比数",
      "prop": "mchTxnNum",
      "span": 12
    },	  {
      "type": "number",
      "label": "商户交易总金额",
      "prop": "mchTxnAmt",
      "span": 12,
      precision:2,
      formatter: (row,value,label,column) => {
        label = parseFloat(value).toFixed(2);
        return label
      }
    },	  {
      "type": "input",
      "label": "商户成功交易笔数",
      "prop": "mchSuccessNum",
      "span": 12
    },	  {
      "type": "number",
      "label": "商户成功交易金额",
      "prop": "mchSuccessAmt",
      "span": 12,
      precision:2,
      formatter: (row,value,label,column) => {
        label = parseFloat(value).toFixed(2);
        return label
      }
    },	  {
      "type": "number",
      "label": "渠道成功交易手续费",
      "prop": "channelSuccessFeeAmt",
      "span": 12,
      precision:2,
      formatter: (row,value,label,column) => {
        label = parseFloat(value).toFixed(2);
        return label
      }
    },	  {
      "type": "number",
      "label": "系统成功交易手续费",
      "prop": "sysSuccessFeeAmt",
      "span": 12,
      precision:2,
      formatter: (row,value,label,column) => {
        label = parseFloat(value).toFixed(2);
        return label
      }
    },	  {
      "type": "number",
      "label": "商户成功交易实际到账金额",
      "prop": "mchSuccessActualAmt",
      "span": 12,
      precision:2,
      formatter: (row,value,label,column) => {
        label = parseFloat(value).toFixed(2);
        return label
      }
    },	  {
      "type": "datetime",
      "label": "统计时间",
      "prop": "statisticsTime",
      "span": 12,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyy-MM-dd',
      hide: true
    } ]
}
