export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  menu:false,
  "column": [
	  {
      "type": "input",
      "label": "主键",
      "prop": "id",
      "span": 12,
        hide:true
    },	 {
      "type": "select",
      "label": "业务系统",
      "prop": "bizSysId",
      "span": 12,
      props: {
        label: 'name',
        value: 'bizSysId'
      },
      "search": "true",
      "dicUrl": '/base/bizsysinfo/getSysIdName',
      dicMethod: 'get',
      dicFlag: true,
      "rules": [
        {
          required: true,
          message: '请选择业务系统',
        }
      ]
    },   {
      "type": "input",
      "label": "收款用户",
      "prop": "bizUsrId",
      "span": 12,
      search:true
    },	  {
      "type": "input",
      "label": "结算笔数",
      "prop": "confirmNum",
      "span": 12
    },	  {
      "type": "number",
      "label": "结算金额",
      "prop": "confirmAmt",
      "span": 12,
      precision:2,
      formatter: (row,value,label,column) => {
        label = parseFloat(value).toFixed(2);
        return label
      }
    },	  {
      "type": "input",
      "label": "成功结算笔数",
      "prop": "confirmNumSucc",
      "span": 12
    },	  {
      "type": "number",
      "label": "成功结算金额",
      "prop": "confirmAmtSucc",
      precision:2,
      "span": 12,
      formatter: (row,value,label,column) => {
        label = parseFloat(value).toFixed(2);
        return label
      }
    } ,	  {
      "type": "date",
      "label": "结算日期",
      "prop": "acctDate",
      "span": 12,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyyMMdd',
      search: true,
      searchRange: true
    } ,	  {
      "type": "date",
      "label": "统计时间",
      "prop": "statisticsTime",
      "span": 12,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyy-MM-dd'
    }]
}
