export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "searchMenuSpan": 6,
  "labelWidth":100 ,
  "searchLabelWidth":100,
  "column": [
	  {
      "type": "input",
      "label": "收单路由编号",
      "prop": "id",
      "span": 12,
      display:false
    },
    {
      "type": "select",
      "label": "商户",
      "prop": "merchantId",
      "span": 12,
      "dicUrl": '/core/coreorganinfo/selectDic?type=S',
      'props': {
        label: 'name',
        value: 'organId'
      },
      search:true,
      rules: [
        {
          required: true,
          message: '请选择商户',
        }
      ]
    },
    {
      "type": "select",
      "label": "收单通道",
      "prop": "galleryId",
      "span": 12,
      "dicUrl": '/core/coreacqgalleryinfo/info/selectDic',
      'props': {
        label: 'galleryName',
        value: 'galleryId'
      },
      search:true,
      rules: [
        {
          required: true,
          message: '请选择收单通道',
        }
      ]
    },
    {
      "type": "select",
      "label": "资金方",
      "prop": "funderId",
      "span": 12,
      "dicUrl": '/core/coreorganinfo/selectDic?type=Z',
      'props': {
        label: 'name',
        value: 'organId'
      },
      search:true,
      rules: [
        {
          required: true,
          message: '请选择资金方',
        }
      ]
    },
    {
      "type": "select",
      "label": "标识状态",
      "prop": "flagStatus",
      "span": 12,
      "dicUrl": '/admin/dict/type/flag_status',
      search: true,
      rules: [
        {
          required: true,
          message: '请选择状态',
        }
      ]
    },
    {
      "type": "input",
      "label": "删除标记",
      "prop": "deletedFlag",
      "span": 12,
      hide:true,
      display: false,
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
    }  ]
}
