export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  addBtn:false,
  viewBtn:false,
  delBtn:false,
  editBtn:false,
  "column": [
    {
      "type": "input",
      "label": "编号",
      "prop": "id",
      "span": 12,
      hide:true
    },	   {
      "type": "select",
      "label": "业务系统",
      "prop": "bizSysId",
      "span": 12,
      props: {
        label: 'name',
        value: 'bizSysId'
      },
      "search": "true",
      "editDisabled":true,
      "dicUrl": '/base/bizsysinfo/getSysIdName',
      dicMethod: 'get',
      dicFlag: true,
      "rules": [
        {
          required: true,
          message: '请选择业务系统',
        }
      ]
    },  {
      "type": "input",
      "label": "商户号",
      "prop": "bizUserId",
      "span": 12

    },	  {
      "type": "input",
      "label": "事件编号",
      "prop": "eventId",
      "span": 12
      ,hide: true
    },	  {
      "type": "daterange",
      "label": "账单日期",
      "prop": "boaDate",
      "span": 12,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyyMMdd',
      search: true,
      searchRange:true
    },	  {
      "type": "input",
      "label": "文件名称",
      "prop": "fileName",
      "span": 12
    },	  {
      "type": "input",
      "label": "桶名称",
      "prop": "bucketName",
      "span": 12,
      hide: true
    },	  {
      "type": "input",
      "label": "类型",
      "prop": "type",
      "span": 12
      ,hide: true
    },	  {
      "type": "input",
      "label": "文件大小",
      "prop": "fileSize",
      "span": 12
    },	  {
      "type": "date",
      "label": "上传时间",
      "prop": "createTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
    },	  {
      "type": "input",
      "label": "更新时间",
      "prop": "updateTime",
      "span": 12,
      hide: true
    }  ]
}
