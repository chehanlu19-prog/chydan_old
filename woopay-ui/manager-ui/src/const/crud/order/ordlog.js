
export const tableOption = {
  "border": true,
  "index": true,
  "indexLabel": "序号",
  "stripe": true,
  "menuAlign": "center",
  "align": "center",
  "labelWidth":150 ,
  "searchLabelWidth":100,
  "searchMenuSpan": 6,
	"expand": true,
	"expandRowKeys":[],
	"detail":false,
  "viewBtn":false,
  menuWidth:140,
  delBtn:false,
  // "rowKey":'id',
  "column": [
    {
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
    },
    {
      "type": "input",
      "label": "付款用户",
      "prop": "bizUsrId",
      "span": 12
    },
    {
      "type": "input",
      "label": "支付订单号",
      "prop": "payOrdId",
      "span": 12,
      hide:true,
    },
    {
      "type": "input",
      "label": "请求订单号",
      "prop": "reqOrdId",
      "span": 12,
      search: "true",
	  detail:true,
    },
    {
      "type": "input",
      "label": "请求渠道支付订单号",
      "prop": "chnReqPayOrdId",
      "span": 12
    },
    {
      "type": "input",
      "label": "平台订单号",
      "prop": "payOrdId",
      "span": 12,
      search: "true",
	  detail:true,
      display: false
    },
    {
      "type": "input",
      "label": "业务类型",
      "prop": "bizType",
      "span": 12,
      hide:true,
      display: false
    },
    {
      "type": "select",
      "label": "订单类型",
      "prop": "ordType",
      "dicUrl": '/admin/dict/type/ord_type',
      "span": 12,
      hide:true
    },
    {
      "type": "select",
      "label": "费项",
      "prop": "feeType",
      "span": 12,
     hide:true,
      "dicUrl": '/admin/dict/type/feetype_conf',
      rules: [
        {
          required: true,
          message: '请选择费项',
          trigger: 'blur'
        }
      ]
    },
    {
      "type": "input",
      "label": "结算类型",
      "prop": "settleType",
      "span": 12,
      hide:true,
      display: false
    },
    {
      "type": "select",
      "label": "终端类型",
      "prop": "terminalType",
      "span": 12,
      "dicUrl": '/admin/dict/type/terminal_type',
      hide:true
    },
    {
      "type": "select",
      "label": "应用类型",
      "prop": "appType",
      "span": 12,
      "dicUrl": '/admin/dict/type/apply_type',
      hide:true
    },
    {
      "type": "input",
      "label": "终端IP",
      "prop": "terminalIp",
      "span": 12,
      hide:true
    },
    {
      "type": "input",
      "label": "订单来源",
      "prop": "ordSource",
      "span": 12,
      hide:true,
      display: false
    },
    {
      "type": "input",
      "label": "订单标题",
      "prop": "subject",
      "span": 12
    },
    {
      "type": "number",
      "label": "订单总金额",
      "prop": "ordAmt",
      precision:2,
      "span": 12,
      formatter: (row,value,label,column) => {
        label = parseFloat(value).toFixed(2);
        return label
      }
    },
    {
      "type": "number",
      "label": "系统支付金额",
      "prop": "sysPayAmt",
      "span": 12,
      precision:2,
      hide:true,
      display: false
    },
    {
      "type": "number",
      "label": "系统优惠金额",
      "prop": "sysDiscountAmt",
      "span": 12,
      precision:2,
      hide:true,
      display: false
    },
    {
      "type": "number",
      "label": "通道支付金额",
      "prop": "channelPayAmt",
      "span": 12,
      precision:2,
      hide:true,
      display: false
    },
    {
      "type": "number",
      "label": "通道优惠金额",
      "prop": "channelDiscountAmt",
      precision:2,
      "span": 12,
      hide:true,
      display: false
    },
    {
      "type": "number",
      "label": "订单手续费",
      "prop": "feeAmt",
      precision:2,
      "span": 12,
      hide:true
    },
    {
      "type": "number",
      "label": "通道手续费",
      "prop": "channelFeeAmt",
      "span": 12,
      precision:2,
      hide: true
    },
    {
      "type": "number",
      "label": "平台手续费",
      "prop": "platFeeAmt",
      precision:2,
      hide: true,
      "span": 12
    },
    {
      "type": "number",
      "label": "商户实际到账金额",
      "prop": "mchActualAmt",
      precision:2,
      hide: true,
      "span": 12
    },	{
      "type": "datetime",
      "label": "请求日期",
      "prop": "txnDate",
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyyMMdd',
      "span": 12,
      hide:true
    },	  {
      "type": "datetime",
      "label": "请求时间",
      "prop": "txnTime",
      format: 'HH:mm:ss',
      valueFormat: 'HHmmss',
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "返回地址",
      "prop": "returnUrl",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "通知地址",
      "prop": "notifyUrl",
      "span": 12,
      hide:true
    },	  {
      "type": "input",
      "label": "中断地址",
      "prop": "quitUrl",
      "span": 12,
      hide:true,
      display: false
    },	  {
      "type": "input",
      "label": "超时时间",
      "prop": "overTime",
      "span": 12,
      hide:true,
      display: false
    },	  {
      "type": "datetime",
      "label": "支付截至时间",
      "prop": "payEndTime",
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyyMMddHHmmss',
      "span": 12,
      hide:true
    },
    {
      "type": "select",
      "label": "交易状态",
      "prop": "txnStatus",
      "span": 12,
      search: "true",
      "dicUrl": '/admin/dict/type/ord_txn_status',
      "rules": [
        {
          required: true,
          message: '请选择交易状态',
        }
      ]
    },	  {
      "type": "input",
      "label": "已退款次数",
      "prop": "refCnt",
      "span": 12,
      hide: true
    },	  {
      "type": "number",
      "label": "已退款金额",
      "prop": "refAmt",
      precision:2,
      "span": 12,
      hide: true,
      formatter: (row,value,label,column) => {
        label = parseFloat(value).toFixed(2);
        return label
      }
    },	  {
      "type": "select",
      "label": "对账状态",
      "prop": "chkStatus",
      "span": 12,
      "dicUrl": '/admin/dict/type/ord_chk_status',
      hide: true
    },	  {
      "type": "datetime",
      "label": "对账日期",
      "prop": "chkDate",
      "span": 12,
      hide: true
    },	  {
      "type": "select",
      "label": "记账状态",
      "prop": "acctStatus",
      "dicUrl": '/admin/dict/type/ord_acct_status',
      "span": 12,
      hide: true
    },	  {
      "type": "datetime",
      "label": "记账日期",
      "prop": "acctDate",
      "span": 12,
      hide: true
    },	  {
      "type": "select",
      "label": "网关银行",
      "prop": "gateBankId",
      'props': {
        label: 'gateBankName',
        value: 'gateBankId'
      },
      "span": 12,
      dicUrl: "/base/bizsysgatebankinfo/getBankName",
      "rules": [
        {
          required: true,
          message: '请选择网关银行',
        }
      ],
      hide:true
    },	  {
      "type": "input",
      "label": "备注",
      "prop": "remark",
      "span": 12,
      hide: true
    },
    {
      "type": "select",
      "label": "是否依法送通知",
      "prop": "isNotify",
      "dicUrl": '/admin/dict/type/is_notify',
      "span": 12,
      hide: true
    },{
      "type": "input",
      "label": "创建日期",
      "prop": "crtDate",
      "span": 12,
      format: 'yyyy-MM-dd',
      valueFormat: 'yyyy-MM-dd',
      hide: true,
      display: false
    },	  {
      "type": "date",
      "label": "创建时间",
      "prop": "crtTime",
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      "span": 12,
      search: "true",
      searchRange: true
    },	  {
      "type": "datetime",
      "label": "修改时间",
      "prop": "updTime",
      "span": 12,
      format: 'yyyy-MM-dd HH:mm:ss',
      valueFormat: 'yyyy-MM-dd HH:mm:ss',
      hide: true
    }  ]
}
