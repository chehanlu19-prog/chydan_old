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
  "labelWidth": 120,
  "searchLabelWidth": 100,
  "column": [
	  {
      "type": "input",
      "label": "编号",
      "prop": "id",
      "span": 12,
      addDisplay:false,
      editDisabled:true
    },
    {
      "type": "select",
      "label": "机构类型",
      "prop": "organType",
      "dicUrl": '/admin/dict/type/core_organ_type',
      "span": 12,
      change: ({value,column}) => {

                    console.log('值改变',value)
                    console.log('值改变',column)
                  },
      "rules": [
        {
          required: true,
          message: '请选择类型',
        }
      ],
    },{
      "type": "select",
      "label": "机构",
      "prop": "organId",
      "dicUrl": '/core/coreorganinfo/all/selectDic',
      "span": 12,
      editDisabled: true,
      'props': {
        label: 'name',
        value: 'organId'
      },
      rules: [
        {
          required: true,
          message: '请选择机构',
        }
      ]
      rules: [{
        required: true,
        message: '请选择机构',
      }]
    },
    {
      "type": "select",
      "label": "收单通道",
      "prop": "galleryId",
      editDisabled: true,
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
      search: true,
      rules: [{
        required: true,
        message: '请选择收单通道',
      }]
    },
    {
      "type": "select",
      "label": "支付渠道",
      "prop": "bizChannel",
      editDisabled: true,
      "dicUrl": '/admin/dict/type/biz_channel',
      "span": 12,
      rules: [
        {
          required: true,
          message: '请选择支付渠道',
        }
      ]
      "span": 12
    },
    {
      "type": "select",
      "label": "支付方式",
      "prop": "payMethId",
      "span": 12,
      "dicUrl": '/core/corepaymethinfo/info/selectDic',
      'props': {
        label: 'payMethName',
        value: 'payMethId'
      },
      search:true,
      rules: [
        {
          required: true,
          message: '请选择收单通道',
        }
      ]
      search: true,
      rules: [{
        required: true,
        message: '请选择支付方式',
      }]
    },
    {
      "type": "input",
      "label": "优先顺序",
      "prop": "sort",
      "span": 12,
      rules: [
        {
          required: true,
          message: '请输入优先顺序',
        }
      ]
      type: 'select',
      dicData: [{
        label: '1',
        value: 1
      }, {
        label: '2',
        value: 2
      }, {
        label: '3',
        value: 3
      }],
      rules: [{
        required: true,
        message: '请输入优先顺序',
      }]
    },
    {
      "type": "select",
      "label": "状态",
      "prop": "status",
      "span": 12,
      "dicUrl": '/admin/dict/type/conf_status',

    },
    {
      "type": "input",
      "label": "删除标记",
      "prop": "deletedFlag",
      "span": 12,
      display:false,
      hide:true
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
      "addDisplay": false ,
      "addDisplay": false,
      "editDisplay": false
    },
    {
      "type": "datetime",
      "label": "修改时间",
      "prop": "updatedTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      "addDisplay": false ,
      "addDisplay": false,
      "editDisplay": false
    }
  ]
}


export const tableOptionSign = {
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
  "labelWidth": 120,
  "searchLabelWidth": 100,
  "column": [{

    },
    {

    }

  ]
}
