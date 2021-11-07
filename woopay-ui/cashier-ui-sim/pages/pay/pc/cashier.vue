    <template>
	
	<div class="container " >
		<div class="header-title">
			<div class="withfit">
				<h2>支付订单</h2>
			</div>
			
		</div>
		<div class="confirm-order">
			<div class="section section-order">
				<i class="iconfont icon-right">√</i>
				<div class ="order-info"  >
					<div class="fl">
						<p class="order-info-title">订单提交成功！请及时付款~</p>
						<view class="text order-time " >请在<span>{{rocallTime}}</span>内完成支付，超时订单将会自动取消</view>
						<view class="text post-info" >项目：{{subject}}</view>
						<view class="text" style="margin-right: 50px;color:#FF0000;"></view>
						<view class="text post-info" >订单编号: {{orderId}}</view>
						
					</div>
					<div class="fr">
						<view class="total">
							应付金额 
								<span class="money">
									<em>{{price}}</em>
									<span>元</span> 
								</span>
						</view>
					</div>
				</div>
			</div>
		</div>
		<div class="confirm-pay">
			<div style="margin-left: 35px; margin-top: 10px;">
				<view class="uni-flex uni-row" style="-webkit-justify-content: space-between;justify-content: space-between;">
					<view class="text" style="margin-left: 25px;">移动支付</view>
					<view class="text" style="margin-right: 50px;">
						<span>支付帮助</span>
						<span style="margin-left: 10px;">意见反馈</span>
					</view>
				</view>
				<view class="uni-padding-wrap" style="margin-top: 10px;">
					<view class="uni-flex uni-row">
						<radio-group @change="radioChange">
							<label class="text" v-for="(item, index) in payTypeList" :key="item.value" @click = "getRadioVal (item.value,item.name,item.gateBankId)">
								<span class="pc-radio-span" >
									<radio :value="item.value" :checked="index === current" />
									<image style="width: 26px; height: 26px; margin-right: 5px; top: 8px" :src="item.logo"/>
									{{item.name }}
								</span>
							</label>
						</radio-group>
					</view>
				</view>
			</div>
			<div style="margin-top: 100px; margin-right: 50px; color:#FF0000;">
				<view class="uni-flex uni-row" style="-webkit-justify-content: space-between;justify-content: space-between;">
					<view class="text"></view>
					<view class="text" style="font-size: 20px;color: #e23d37;">支付￥{{this.price}}元</view>
				</view>
				<view class="uni-flex uni-row" style="-webkit-justify-content: space-between;justify-content: space-between;">
					<view class="text"></view>
					<view class="text" style="margin-top: 10px;">
						<button type="primary" class="btn-commit" @click="pay()" round>去付款</button>
					</view>
				</view>
			</div>
		</div>
	</div>

</template>

<script>
	export default {
		data() {
			return {
				temp: {
					bizSysId: "",
					reqOrdId: "",
					token: ""
				},
				surplusTime: 1800000, //
				rocallTime: '',
				options: {
					expirationTime: 0
				},
				payTypeList: [],
				price: '',
				current: 9,
				bizType:"",
				appType:"",
				orderId: "",
				subject: "",
				submitPayType: {
					value: '',
					name: '',
					gateBankId:''
				},
				payType:'',
				payGateBankId:'',
				buyerId:'',
				openid:''
			}
		},
		onLoad(options) {
			this.buyerId=options.buyerId;
			this.openid = options.openid;
			this.temp.bizSysId = options.a;
			this.temp.reqOrdId = options.b;
			this.temp.token = options.id;
			this.$cache.setKey('access-token', this.temp.token);
		},
		mounted: function () {
		            this.$nextTick(function () {
		                this.updateOrderStatus = setInterval(this.updateOrderStatusMethod, 5000);
		            })
		        },
		created() {
			this.initCashier(this.temp.bizSysId, this.temp.reqOrdId);
		},
		methods: {
			updateOrderStatusMethod(){
				//访问后端接口
				uni.request({
					url: this.$url + 'cashier/searchAndUpdateOrderStatus',
					method: 'POST',
					header: {
						'content-type': 'application/json',                 
						'access-token': this.$cache.getKey('access-token')
					},
					data: JSON.stringify(this.updateRequest()),
					success: res => {
						if(res.data.ret_code=="10000"){
							if(res.data.data.txnStatus ==='S' || res.data.data.txnStatus ==='F' ){
								//跳转到支付结果页面
								window.clearTimeout(this.updateOrderStatus);//去掉定时器  
								uni.navigateTo({
									url: '/pages/pay/pc/result?subject='+res.data.data.subject+'&orderAmt='+res.data.data.orderAmt+'&payOrdId='+res.data.data.payOrdId+'&txnStatus='+res.data.data.txnStatus+'&returnUrl='+res.data.data.returnUrl
								})
							}else{
								window.clearTimeout(this.updateOrderStatus);//去掉定时器  
							}
						}else{
							uni.showToast({
							   title:res.data.ret_msg ,
							   icon:'none',
							   duration: 2000
							});
						}
					},
					fail: () => {
						uni.showToast({
						   title:res.data.ret_msg ,
						   icon:'none',
						   duration: 2000
						});
					},
					complete: () => {
				
					},
				})
			},
			updateRequest() {
				let request = {};
				let bizContent = {};
				request.bizSysId = this.temp.bizSysId;
				request.reqOrdId = this.temp.reqOrdId;
				request.bizContent = bizContent;
				return request;
			},
			dealTime() {
				let _msThis = this;
				let f = setInterval(function() {
					let surplusTime = _msThis.surplusTime;
					_msThis.calc();
					if(_msThis.surplusTime<1000){
						clearInterval(f);
					}
					surplusTime -= 1000;
					_msThis.surplusTime = surplusTime;
				}, 1000);
			},
			/*** 
			格式化 
			 *@params money {Number or String} 金额 
			    *@params digit {Number} 小数点的位数，不够补0 
			 *@returns {String} 格式化后的金额    
			**/
			formatMoney(money, digit) {
				var tpMoney = '0.00';
				if (undefined != money) {
					tpMoney = money;
				}
				tpMoney = new Number(tpMoney);
				if (isNaN(tpMoney)) {
					return '0.00';
				}
				tpMoney = tpMoney.toFixed(digit) + '';
				var re = /^(-?\d+)(\d{3})(\.?\d*)/;
				while (re.test(tpMoney)) {
					tpMoney = tpMoney.replace(re, "$1,$2$3")
				}

				return tpMoney;
			},
			calc(){
				let t = this.surplusTime/1000;
				let hour = parseInt(t/3600);
				hour = hour<10?"0"+hour : hour;
				let m = parseInt((t-3600*hour)/60);
				m = m<10?"0"+m:m;
				let s = parseInt(t%60);
				s = s<10?"0"+s:s;
				this.rocallTime = hour +":"+ m + ":"+ s;
			},	
			
			getRadioVal(value, name,gateBankId) {
				var payChannel = value.substring(0,value.indexOf("|"));
				this.submitPayType.value = payChannel;
				this.submitPayType.name = name;
				this.submitPayType.gateBankId=gateBankId;
				this.payType = payChannel;
				this.payGateBankId = gateBankId;
			},
			radioChange: function(evt) {
				var obj = evt.target.value;
				var gateBankId = obj.substring(obj.lastIndexOf("|")+1);
				for (let i = 0; i < this.payTypeList.length; i++) {
					if (this.payTypeList[i].gateBankId === gateBankId) {
						this.current = i;
						break;
					}
				}
			},
			pay() {
				if (this.submitPayType.name === "") {
					uni.showToast({
					   title:"请先选择支付方式" ,
					   icon:'none',
					   duration: 2000
					});
				} else {
					//访问后端接口,发起支付请求
					uni.request({
						url: this.$url + 'cashier/pay',
						method: 'POST',
						header: {
							'content-type': 'application/json',
							'access-token': this.$cache.getKey('access-token')
						},
						data: JSON.stringify(this.payRequest()),
						success: res => {
							if(res.data.ret_code=="10000"){
								if("ALIPAY" === this.payType){//支付宝
									 window.location.href = res.data.data.payInfo;
								}else{//微信
								   //携带相关参数跳转到二维码页面内
									 uni.navigateTo({
										url: '/pages/pay/pc/qrCode?qrCode='+res.data.data.payInfo+'&payOrdId='+this.orderId+'&subject='+this.subject+'&totalAmt='+this.price+'&bizSysId='+this.temp.bizSysId+'&reqOrdId='+this.temp.reqOrdId+'&payType='+this.payGateBankId
									 })
								}
							}else{
								uni.showToast({
								   title:res.data.ret_msg ,
								   icon:'none',
								   duration: 2000
								});
							}
						},
						fail: () => {
							uni.showToast({
							   title:res.data.ret_msg ,
							   icon:'none',
							   duration: 2000
							});
						},
						complete: () => {

						},
					})
				}
			},
			payRequest(){
				const request ={};
				const bizContent = {};
				bizContent.buyerId = this.buyerId;
				bizContent.openid = this.openid;
				bizContent.subOpenId="";
				bizContent.subAppId="";
				bizContent.totalAmt= this.price.replace(/,/g, '');//金额千分位分隔符去除
				bizContent.bizType = this.bizType;
				bizContent.appType = this.appType;
				bizContent.gateBankId = this.submitPayType.gateBankId;
				bizContent.payChannel = this.submitPayType.value;
				request.reqOrdId = this.temp.reqOrdId;
				request.bizSysId = this.temp.bizSysId;
				request.bizContent = bizContent;
				return request;
			},

			initCashier(bizSysId, reqOrdId, token) {
				//访问后端接口
				uni.request({
					url: this.$url + 'cashier/init',
					method: 'POST',
					header: {
						'content-type': 'application/json',
						'access-token': this.$cache.getKey('access-token')
					},

					data: JSON.stringify(this.initRequest(bizSysId, reqOrdId)),
					success: res => {
						var expirTimeStr = res.data.data.expirTime;
						this.surplusTime = res.data.data.surplusTime;
						this.orderId = res.data.data.ordLogId;
						this.price = this.formatMoney(res.data.data.totalAmt, 2);
						this.subject = res.data.data.subject;
						if(res.data.ret_code=="10000"){
							this.surplusTime = res.data.data.surplusTime;
							this.orderId = res.data.data.ordLogId;
							this.price = this.formatMoney(res.data.data.totalAmt,2);
							this.subject = res.data.data.subject;
							this.appType = res.data.data.appType;
							this.bizType = res.data.data.bizType;
							const payChannelList = res.data.data.payChannel;
							for(var i=0;i<payChannelList.length;i++){
								var obj={};
								for(var key in payChannelList[i]){
									obj.value = payChannelList[i].chn_type +"|"+ payChannelList[i].gate_bank_id;
									obj.gateBankId = payChannelList[i].gate_bank_id;
									obj.name = payChannelList[i].name;
									if ("ALIPAY" === payChannelList[i].chn_type) {
										obj.logo = "../../../static/payType/alipay.png";
									} else if ("WXPAY" === payChannelList[i].chn_type) {
										obj.logo = "../../../static/payType/wechat.png";
									} else if ("ZJB2C" === payChannelList[i].chn_type) {
										if(obj.gateBankId.includes("ALIPAY")){
											obj.logo = "../../../static/payType/alipay.png";
											// obj.name = "支付宝支付";
										}else if(obj.gateBankId.includes("WECHATPAY")){
											obj.logo = "../../../static/payType/wechat.png";
											// obj.name = "微信支付";O
										}
									} 
									/* else {
										obj.name = "其他支付";
									} */
								}
								this.payTypeList.push(obj);
							}
						}else{
							uni.showToast({
							   title:res.data.ret_msg ,
							   icon:'none',
							   duration: 2000
							});
							
						}
						this.dealTime();

					},
					fail: () => {
						uni.showToast({
						   title:res.data.ret_msg ,
						   icon:'none',
						   duration: 2000
						});
					},
					complete: () => {

					},
				})
			},
			initRequest(bizSysId, reqOrdId) {
				let request = {};
				let bizContent = {};
				request.bizSysId = bizSysId;
				request.reqOrdId = reqOrdId;
				request.bizContent = bizContent;
				return request;
			}
		}
	}
</script>

<style>
	.pc-radio-span{
		padding: 8px;
		margin-right: 10px;
		border: 1px solid #777777;
	}
	.header-title{
		    width: 100%;
		    height: 100px;
		    background-color: #fff;
		    position: fixed;
		    left: 0;
		    top: 0;
			z-index: 999;
	}
	.header-title .withfit{
		width: 46%;
		height: 100px;
		line-height: 100px;
		margin: 0 auto;
	}
	.header-title .withfit h2{
		float: left;
		height: 100px;
		line-height: 100px;
		font-size: 28px;
		color: #e23d37;
	}
	.container{
		width: 46%;
		margin:0 auto; 
		
		margin-top: 38px;
	}
	
	.confirm-order{
		background-color:#fff ;
		overflow: hidden;
		padding: 0px 0px 26px 0px;
		box-shadow: 0px 0px 3px #f1f1f1;
		margin-top: 100px;
	}
	.confirm-pay{
		background-color: #fff;
		padding: 20px 0px;
		 margin-top: 38px;
		 box-shadow: 0px 0px 3px #f1f1f1;
	}
	.section{
		
		 position: relative;
	}
	.section-order{
		padding: 30px 48px;
		margin-bottom: 30px;
		background-color: #fff;
		color: #424242;
		   
	}
	.order-info{
		 padding-left:16% ;
		
	}
	.order-info .fl{
		float: left;
	}
	.order-info .fr{
		float: right;
	}
	.fr .total {
		color: #757575;
		font-size: 18px;
	}
	.fr .total .money{
		color: #e23d37;
		font-size: 18px;
		
	}
	.fr .total .money em{
		font-style: normal;
		font-size: 24px;
	}
	
	.order-info .order-info-title{
		margin-bottom: 10px;
		font-size: 24px;
		font-weight: 400;
		line-height: 36px;
	}
	.order-info .order-time{
		    color: #616161;
		    margin-bottom: 5px;
		    line-height: 2;
	}
	.order-info .order-time span{
		color: #ff6700;
	}
	.order-info .post-info{
		color: #616161;
		transition: height .3s ease;
	}
	.iconfont{
		font-family: iconfont!important;
		font-style: normal;
		-webkit-font-smoothing: antialiased;
		-webkit-text-stroke-width: .2px;
	}
	.icon-right{
		width: 90px;
		height: 89px;
		line-height: 90px;
		position: absolute;
		top: 60%;
		left: 5%;
		font-size: 80px;
		color: #83c44e;
		text-align: center;
		border: 2px solid #83c44e;
		border-radius: 50px;
		overflow: hidden;
		
	}
	.btn-commit{
		background-color:#e23d37; 
		padding: 0px 26px;
	}
</style>
