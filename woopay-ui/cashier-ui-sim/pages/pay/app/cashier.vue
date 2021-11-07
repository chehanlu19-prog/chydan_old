<!--支付初始页面 -->
<template>
	<div style=" text-align: center;">
		<uni-nav-bar left-icon="back" left-text="返回" @clickLeft=clickLeft()  title="收银台"></uni-nav-bar>
		
		<view class="price" style="text-align: center; font-size: 30px;">￥ {{price}} </view>
		<view class="rocall-time" style="text-align: center;"><span>支付剩余时间 ：{{rocallTime}}</span></view>
		<div style="margin-top:150px ;text-align: center; ">

			<view class="uni-padding-wrap">
				<view class="uni-list">
					<radio-group @change="radioChange">
						<label class="uni-list-cell uni-list-cell-pd" v-for="(item, index) in payTypeList"
							:key="item.value"  @click="getRadioVal (item.value,item.name,item.gateBankId)">
							<view style="display: flex;">
								<image style="width: 40px; height: 40px; margin-right: 10px;" :src="item.logo" />
								<view style="line-height: 40px;">{{item.name}}</view>
							</view>
							<view>
								<radio :value="item.value" :checked="index === current"
									 />
							</view>
						</label>
					</radio-group>
				</view>
			</view>
		</div>
		<div class="pay">
			<!-- <navigator animation-type="pop-out" animation-duration="300" open-type="navigateBack" >navigator</navigator> -->
			<button type="primary" class="btn-commit" @click="pay()" round>立即支付</button>
		</div>
	</div>
</template>

<script>
	import uniNavBar from '@/components/uni-nav-bar/uni-nav-bar.vue'
	export default {
		components: {uniNavBar},
		data() {
			return {
				url: '',
				temp: {
					bizSysId: "",
					reqOrdId: "",
					token: ""
				},
				surplusTime: 1800000,
				rocallTime: '',
				options: {
					expirationTime: 0
				},
				price: '',
				radio: '1',
				bizType: "",
				appType: "",
				payTypeList: [],
				submitPayType: {
					value: '',
					name: '',
					gateBankId: ''
				},
				subject:'',
				index: 0,
				current: 9,
				updateOrderStatus:'',
				buyerId:'',
				openid:'',
				returnUrl:''
			}
		},
		onLoad(options) {
			this.buyerId=options.buyerId;
			this.openid = options.openid;
			this.temp.bizSysId = options.a;
			this.temp.reqOrdId = options.b;
			this.temp.token = options.id;
			this.$cache.setKey('access-token', this.temp.token);
			this.updateOrderStatusMethod();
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
			clickLeft(){
				if ("01" == this.appType) {
					this.backListenMethod(this.returnUrl);
				} else {
					window.location.href = this.returnUrl;
				}
			},
			backListenMethod(params) {
				try {
					var userAgent = navigator.userAgent.toLowerCase();
					if (userAgent.match(/Android/i) == "android") {
						window.jsObj.backListen(params);
					} else { //ios
						window.webkit.messageHandlers.backListen.postMessage(params);
					}
				} catch (error) {}
			},
			//获取订单交易状态信息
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
							this.returnUrl = res.data.data.returnUrl;
							if(res.data.data.txnStatus ==='S' || res.data.data.txnStatus ==='F'){
								//跳转到支付结果页面
								window.clearTimeout(this.updateOrderStatus);//去掉定时器  
								uni.navigateTo({
									url: '/pages/pay/app/result?subject='+res.data.data.subject+'&orderAmt='+res.data.data.orderAmt+'&txnStatus='+res.data.data.txnStatus+'&returnUrl='+res.data.data.returnUrl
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
			//支付方式
			paymentTypeChange(val) {
				this.rechargeParams.paymentType = val
			},
			dealTime() {
				let _msThis = this;
				let f = setInterval(function() {
					let surplusTime = _msThis.surplusTime;
					_msThis.calc();
					if (_msThis.surplusTime < 1000) {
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
			calc() {
				let t = this.surplusTime / 1000;
				let hour = parseInt(t / 3600);
				hour = hour < 10 ? "0" + hour : hour;
				let m = parseInt((t - 3600 * hour) / 60);
				m = m < 10 ? "0" + m : m;
				let s = parseInt(t % 60);
				s = s < 10 ? "0" + s : s;
				this.rocallTime = hour + ":" + m + ":" + s;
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

			getRadioVal(value, name, gateBankId) {
				var payChannel = value.substring(0,value.indexOf("|"));
				this.submitPayType.value = payChannel;
				this.submitPayType.name = name;
				this.submitPayType.gateBankId = gateBankId;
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
						if (res.data.ret_code == "10000") {
							this.surplusTime = res.data.data.surplusTime;
							this.orderId = res.data.data.ordLogId;
							this.price = this.formatMoney(res.data.data.totalAmt, 2);
							this.subject = res.data.data.subject;
							this.appType = res.data.data.appType;
							this.bizType = res.data.data.bizType;
							const payChannelList = res.data.data.payChannel;
							for (var i = 0; i < payChannelList.length; i++) {
								var obj = {};
								for (var key in payChannelList[i]) {
									obj.value = payChannelList[i].chn_type +"|"+ payChannelList[i].gate_bank_id;
									obj.gateBankId = payChannelList[i].gate_bank_id;
									obj.name = payChannelList[i].name;
									if ("ALIPAY" === payChannelList[i].chn_type) {
										obj.logo = "../../../static/payType/alipay.png";
									} else if ("WXPAY" === payChannelList[i].chn_type) {
										obj.logo = "../../../static/payType/wechat.png";
									}else if ("ZJB2C" === payChannelList[i].chn_type) {
										if(obj.gateBankId.includes("ALIPAY")){
											obj.logo = "../../../static/payType/alipay.png";
											// obj.name = "支付宝支付";
										}else if(obj.gateBankId.includes("WECHATPAY")){
											obj.logo = "../../../static/payType/wechat.png";
											// obj.name = "微信支付";
										}
									} 
									// else {
									// 	obj.name = "其他支付";
									// }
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
			},
			pay() {
				if (this.submitPayType.name === "") {} else {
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
								//如果是app支付：
								if ("01" == this.appType) {
									// this.payAgain(res.data.data.payInfo);
									this.launchApp(res.data.data.payInfo);
								}else if("02" == this.appType){//公众号支付
									this.pubPay(res.data.data.payInfo)
								}else if("03" == this.appType){//小程序
								    if("ZJB2C" === this.submitPayType.value){
										if(this.submitPayType.gateBankId.includes("WECHATPAY")){//微信支付
											this.pubPay(res.data.data.payInfo)
										}else{
											this.tradePay(res.data.data.payInfo);
										}
								    }else{
								    	window.location.href = res.data.data.payInfo;
								    }
								}else{
									this.tradePay(res.data.data.payInfo);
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
			
			/**
			 * 生活号支付
			 * 
			 */
			tradePay(tradeNO) {
				// 通过传入交易号唤起快捷调用方式(注意tradeNO大小写严格)
				AlipayJSBridge.call("this.tradePay(tradeNO)", {tradeNO: tradeNO}, function (data) {
					 if ("9000" == data.resultCode) {
						 uni.showModal({
							showCancel: false,
							title: "提示",
							content: "支付成功！"
						 })
					 }else{
						 uni.showModal({
							showCancel: false,
							title: "提示",
							content: data.result
						 })
					 }
				});
			},
			/**
			 * 公众号支付
			 * @param {Object} payInfo
			 */
			pubPay(payInfo){
				if (typeof WeixinJSBridge == "undefined"){
				   if( document.addEventListener ){
				       document.addEventListener('WeixinJSBridgeReady', this.onBridgeReady(payInfo), false);
				   }else if (document.attachEvent){
				       document.attachEvent('WeixinJSBridgeReady', this.onBridgeReady(payInfo)); 
				       document.attachEvent('onWeixinJSBridgeReady', this.onBridgeReady(payInfo));
				   }
				}else{
				   this.onBridgeReady(payInfo);
				}
			},
			//公众号支付
			onBridgeReady(payInfo){
				var getBrandWCPayRequest = payInfo;
			   WeixinJSBridge.invoke(
			      "getBrandWCPayRequest",getBrandWCPayRequest,
			      function(res){
			      if(res.err_msg == "get_brand_wcpay_request:ok" ){
			         uni.showModal({
			         	showCancel: false,
			         	title: "提示",
			         	content: "支付成功！"
			         })
			      } 
			   }); 
			},
			
			
			launchApp(data) {  
				let sendDate = this.dealData(data);
				var ua = window.navigator.userAgent.toLowerCase();
				if (ua.match(/MicroMessenger/i) == 'micromessenger') {
					uni.showModal({
						showCancel: false,
						title: "提示",
						content: "请用外部浏览器打开！"
					})
					return
				}
				if (navigator.userAgent.match(/(iPhone|iPod|iPad);?/i)) {
					plus.runtime.launchApplication({ action: 'zhonglingguanghui://',extra:sendDate }, function(e) {  
						console.log('Open system default browser failed: ' + e.message);  
					});  
					
				} else if (navigator.userAgent.match(/android/i)) {
					plus.runtime.launchApplication(  
						{  
							pname: 'cc.natapp4.testhkzy'  ,
							extra:sendDate
						},  
						function(e) {  
							console.log('Open system default browser failed: ' + e.message);  
						}  
					); 
				}
			} ,
			dealData(data){
				var arr = data.split("&");
				var obj = new Object();
				// 将每一个数组元素以=分隔并赋给obj对象
				for (var i = 0; i < arr.length; i++) {
					var tmp_arr = arr[i].split("=");
					obj[decodeURIComponent(tmp_arr[0])] = decodeURIComponent(tmp_arr[1]);
				}
				return obj;
			},

			payAgain(params) {
				try {
					var userAgent = navigator.userAgent.toLowerCase();
					if (userAgent.match(/Android/i) == "android") {
						window.jsObj.getMessage(params);
					} else { //ios
						window.webkit.messageHandlers.getMessage.postMessage(params);
					}
				} catch (error) {}
			},
			//获取OC的返回信息
			getOcMessage(msg) {
				alert(msg)
			},
			payRequest() {
				const request = {};
				const bizContent = {};
				bizContent.totalAmt = this.price.replace(/,/g, ''); //金额千分位分隔符去除
				bizContent.bizType = this.bizType;
				bizContent.appType = this.appType;
				bizContent.buyerId = this.buyerId;
				bizContent.openid = this.openid;
				bizContent.subOpenId = "";
				bizContent.subAppId = "";
				bizContent.gateBankId = this.submitPayType.gateBankId;
				bizContent.payChannel = this.submitPayType.value;
				request.reqOrdId = this.temp.reqOrdId;
				request.bizSysId = this.temp.bizSysId;
				request.bizContent = bizContent;
				return request;
			},



		}
	}
</script>

<style>
	.row-bg {
		padding: 10px 0;
		background-color: #f9fafc;
	}
	.uni-page-head{
	    background-color: #e64340;
	    color: rgb(255, 255, 255);
	}
	.rocall-time{
		
		width: 40%;
		
		margin: 0 auto;
	}
	.price{
		padding: 20px 0px;
		color: #e23d37;
	}
	.rocall-time span{
		background-color: #e5e5e5;
		border-radius: 20px;
		padding: 4px 10px;
		text-align: center;
		
	}
	.pay{
		width: 100%;
		position: absolute;
		top: 86%;
	}
	.btn-commit {
		/* position: fixed; //将button按钮固定在页面底部，注意，：和；是英文的哦，一定不要写成中文哦。
		bottom: 10px; */
		/* margin-top: 86%; */
		background: #e23d37;
		width: calc(100% - 40px);
		border-radius: 40px;
	}
	.go-top {
		position: relative;
		display: none;
			
		image {
			position: fixed;
			right: 30rpx;
			top: 80%;
			width: 100rpx;
			height: 100rpx;
			line-height: 100rpx;	
		}
	}
</style>
