/*
 *    Copyright (c) 2018-2025, woopay All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: woopay
 */
export const tableOption = {
  border: true,
  index: true,
  stripe: true,
  menuAlign: 'center',
  align: 'center',
  menuBtn: true,
  editBtn: false,
  delBtn: false,
  addBtn: false,
  copyBtn: false,
  searchMenuSpan: 6,
  menuType: 'menu',
  column: [
    {
      label: 'ID',
      prop: 'taskId',
      editDisabled: true,
      addDisplay: false,
      display:false,
      hide: true
    },
    {
      label: '任务名称',
      prop: 'taskName',
      editDisabled: true,
      addDisplay: false,
      display:false
    },
    {
      label: '任务类型',
      prop: 'type',
      "dicUrl": '/admin/dict/type/task_type',
      editDisabled: false,
      addDisplay:false,
      display:false
    },
    {
      label: '实例ID',
      prop: 'processInstanceId',
      editDisabled: true,
      addDisplay: false,
      display:false,
    },
    {
      label: '提交时间',
      prop: 'time',
      type: 'datetime',
      format: 'yyyy-MM-dd HH:mm',
      display:false
    },
    {
      label: 'mchOrdId',
      prop: 'mchOrdId',
      hide: true,
      showColumn: false,
      display:false
    },
    {
      label: '退款原因',
      prop: 'reason',
      hide: true,
      showColumn: false,
      display:false
    },
    {
      label: '退款金额',
      prop: 'refAmt',
      hide: true,
      showColumn: false,
      display:false
    },
    {
      label: '退款单号',
      prop: 'reqRefOrdId',
      hide: true,
      showColumn: false,
      display:false
    },
    {
      label: '商户号',
      prop: 'sellerId',
      type:'input',
      hide: false,
      display:false,
      showColumn: false,

      "span": 12,
    },
    {
      label: '操作员',
      prop: 'operator',
      type:'select',
      hide: false,
      display:false,
      showColumn: false,
      'props': {
        label: 'label',
        value: 'value'
      },
      "span": 12,
      dicUrl: "/admin/user/userInfo/getSelect",
    }

  ],
  group:[
    {
      icon:'el-icon-info',
      label: '流程信息',
      arrow:false,
      prop: 'group1',
      column: [{
        label: 'ID',
        prop: 'taskId',
        editDisabled: true,
        addDisplay: false
      }, {
        label: '任务名称',
        prop: 'taskName',
        editDisabled: true,
        addDisplay: false
      },
        {
          label: '任务类型',
          prop: 'type',
          editDisabled: false,
          addDisplay:false
        },
        {
          label: '实例ID',
          prop: 'processInstanceId',
          editDisabled: true,
          addDisplay: false
        },
        {
          label: '提交时间',
          prop: 'time',
          type: 'datetime',
          format: 'yyyy-MM-dd HH:mm'
        }]
    },{
      icon:'el-icon-info',
      label: '退款信息',
      arrow:false,
      prop: 'group2',
      column: [{
        label: '商户流水号',
        prop: 'mchOrdId',
        hide: true,
        showColumn: false,
      },
        {
          label: '退款原因',
          prop: 'reason',
          hide: true,
          showColumn: false,
        },
        {
          label: '退款金额',
          prop: 'refAmt',
          hide: true,
          showColumn: false,
        },
        {
          label: '退款单号',
          prop: 'reqRefOrdId',
          hide: true,
          showColumn: false,
        },
        {
          label: '商户号',
          prop: 'sellerId',
          type:'input',
          hide: true,
          showColumn: false,
          "span": 12,
        },
        {
          label: '操作员',
          prop: 'operator',
          type:'select',
          hide: true,
          showColumn: false,
          // 'props': {
          //   label: 'username',
          //   value: 'operator'
          // },
          "span": 12,
          dicUrl: "/admin/user/userInfo/getSelect",
        },
      ]
    }
  ]
}
export const formOption = {
  submitBtn: false,
  emptyBtn: false,
  card:true,
  group:[
    {
      icon:'el-icon-info',
      label: '流程信息',
      arrow:false,
      prop: 'group1',
      column: [{
        label: '任务编号',
        prop: 'taskId',
        disabled: true
      },
        {
          label: '任务名称',
          prop: 'taskName',
          disabled: true
        },
        {
          label: '申请人',
          prop: 'username',
          disabled: true
        },

        {
          label: '提交时间',
          prop: 'time',
          type: 'datetime',
          format: 'yyyy-MM-dd HH:mm',
          disabled: true
        },
        {
          disabled: true,
          display:false,
          hide: true,
          label: '详情',
          prop: 'content',
          type: 'ueditor',
          component: 'avueUeditor',
          row: true,
          span: 24,
          options: {
            action: "/admin/sys-file/upload",
            props: {
              res: "data",
              url: "url"
            },
          }
        },]
    },{
      icon:'el-icon-info',
      label: '退款信息',
      arrow:false,
      prop: 'group2',
      column: [{
        label: '商户流水号',
        prop: 'mchOrdId',
        hide: true,
        showColumn: false,
        disabled: true,
      },
        {
          label: '退款原因',
          prop: 'reason',
          hide: true,
          showColumn: false,
          disabled: true,
        },
        {
          label: '退款金额',
          prop: 'refAmt',
          hide: true,
          showColumn: false,
          disabled: true,
        },
        {
          label: '退款单号',
          prop: 'reqRefOrdId',
          hide: true,
          showColumn: false,
          disabled: true,
        },
        {
          label: '商户号',
          prop: 'sellerId',
          type:'input',
          hide: true,
          disabled: true,
          showColumn: false,
          "span": 12,
        },
        {
          label: '操作员',
          prop: 'operator',
          type:'select',
          hide: true,
          disabled: true,
          showColumn: false,
          // 'props': {
          //   label: 'username',
          //   value: 'operator'
          // },
          "span": 12,
          dicUrl: "/admin/user/userInfo/getSelect",
        },
        {
          label: '批注',
          prop: 'comment',
          type: 'textarea',
          row: true,
          span: 24,
          // rules: [{
          //   required: true,
          //   message: '请输入备注',
          //   trigger: 'blur'
          // }]
        }
        ]
    }
  ],
}

export const taskOption = {
  menu: false,
  page: false,
  addBtn: false,
  align: 'center',
  menuAlign: 'center',
  column: [{
    label: 'id',
    prop: 'id',
    hide: true
  },
    {
      label: '用户',
      prop: 'userId'
    },
    {
      label: '批注',
      prop: 'fullMessage'
    }, {
      label: '操作时间',
      prop: 'time',
      type: 'datetime',
      format: 'yyyy-MM-dd hh:mm:ss',
      valueFormat: 'yyyy-MM-dd hh:mm:ss'
    }
  ],

}
