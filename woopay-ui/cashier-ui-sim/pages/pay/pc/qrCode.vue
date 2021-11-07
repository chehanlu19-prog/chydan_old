<template xlang="wxml">
	<view class="container">
		<view class="qrimg">
			
			<div class="container " >
				<div class="header-title">
					<div class="withfit">
						<h2>扫码支付订单</h2>
					</div>
					
				</div>
				<div class="confirm-order">
					<div class="section section-order">
						<i class="iconfont icon-right">√</i>
						<div class ="order-info"  >
							<div class="fl">
								<p class="order-info-title">订单创建成功！</p>
								<view class="text post-info" >项目：{{subject}}</view>
								<view class="text" style="margin-right: 50px;color:#FF0000;"></view>
								<view class="text post-info" >订单号: {{payOrdId}}</view>
								
							</div>
							<div class="fr">
								<view class="total">
									应付金额 :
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
					<div style="margin-left: 300px; margin-top: 10px;">
						<view class="uni-flex uni-row" style="-webkit-justify-content: space-between;justify-content: space-between;">
							<p class="order-payType">{{pre}}{{payType}}支付：</p>
							<p class="order-overTime">距离二维码过期还剩<b class="font-overTime">{{this.overTime}}</b>秒，过期后请<b class="flush" @click="flush()" >刷新</b>刷新页面重新获取二维码。</p>
						</view>
						<view class="uni-padding-wrap" style="margin-top: 10px;">
							<view class="uni-flex uni-row">
								<view class="qrimg-i">
									<tki-qrcode v-if="ifShow" cid="qrcode" ref="qrcode" :val="val" 
									:size="size" :onval="onval" :loadMake="loadMake" :usingComponents="true" @result="qrR" />
								</view>
								<view>
									<p class="order-reminder">请打开{{payType}}扫一扫进行扫码付款~</p>
									<!-- <p class="order-reminder">
										<image  :src="this.icon"/>
									</p> -->
									
								</view>
							</view>
						</view>
					</div>
					</div>
				</div>
			</div>
			
			
			
			
			
		</view>
	</view>
</template>
<script>
import tkiQrcode from '@/components/tki-qrcode/tki-qrcode.vue'
export default {
	data() {
		return {
			ifShow: true,
			val: '2', // 要生成的二维码值
			size: 400, // 二维码大小
			unit: 'upx', // 单位
			background: '#b4e9e2', // 背景色
			foreground: '#309286', // 前景色
			pdground: '#32dbc6', // 角标色
			icon: '../../../static/wechatTitle.png', // 二维码图标
			iconsize: 40, // 二维码图标大小
			lv: 3, // 二维码容错级别 ， 一般不用设置，默认就行
			onval: true, // val值变化时自动重新生成二维码
			loadMake: true, // 组件加载完成后自动生成二维码
			src: '' ,// 二维码生成后的图片地址或base64
			subject:'',
			payOrdId:'',
			price:'',
			overTime:30,
			payCode:"",
			updateOrderStatus:'',
			bizSysId:'',
			reqOrdId:'',
			payType:'',
			pre:''
		}
	},
	mounted: function () {
	            this.$nextTick(function () {
	                this.updateOrderStatus = setInterval(this.updateOrderStatusMethod, 5000);
	            })
	        },
	methods: {
		dealTime() {
			var t = setInterval(()=>{
						let {overTime} = this
						overTime -- ;
						this.overTime = overTime
				 	if(this.overTime <= 0){
						this.showExpirtCode();
						window.clearTimeout(t);//去掉定时器  
						this.overTime=0;
					}
				},1000);
		},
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
								url: '/pages/pay/pc/result?subject='+this.subject+'&orderAmt='+this.price+'&totalAmt='+this.price+'&txnStatus='+res.data.data.txnStatus+'&returnUrl='+res.data.data.returnUrl
							})
							
						}
					}
			
				},
				fail: () => {
					this.$api.msg(res.data.ret_msg)
				},
				complete: () => {
			
				},
			})
		},
		updateRequest() {
			let request = {};
			let bizContent = {};
			request.bizSysId = this.bizSysId;
			request.reqOrdId = this.reqOrdId;
			request.bizContent = bizContent;
			return request;
		},
		showExpirtCode(){
			this.val = "当前支付码已失效，请刷新后重试！";
			this.creatQrcode();
		},
		flush(){
			if(this.overTime>0){
				this.overTime=30;
				return;
			}else{
				this.overTime=30;
				this.dealTime();
				this.val = this.payCode;
				this.creatQrcode();
			}
		},
		sliderchange(e) {
			this.size = e.detail.value
		},
		creatQrcode() {
			this.$refs.qrcode._makeCode()
		},
		saveQrcode() {
			this.$refs.qrcode._saveCode()
		},
		qrR(res) {
			this.src = res
		},
		clearQrcode() {
			this.$refs.qrcode._clearCode()
			this.val = ''
		},
		ifQrcode() {
			this.ifShow = !this.ifShow
		},
		dealPayType(val){
			this.payType = "";
			this.pre="";
			if(val.includes("ZJ")){
				this.pre = "中金"
			}
			if(val.includes("WECHATPAY")){
				this.payType = "微信";
			}else if(val.includes("ALIPAY")){
				this.payType = "支付宝";
			}
		}
	},
	components: {
		tkiQrcode
	},
	onLoad: function (options) { 
		if(options.qrCode){
			this.dealPayType(options.payType);
			this.payCode=options.qrCode;
			this.val = options.qrCode;
			this.payOrdId = options.payOrdId;
			this.subject = options.subject;
			this.price = options.totalAmt;
			this.bizSysId = options.bizSysId;
			this.reqOrdId = options.reqOrdId;
		}else{
			this.overTime=0;
			this.flush();
		}
		this.dealTime();
	},
}
</script>

<style>
.container {
	display: flex;
	flex-direction: column;
	width: 100%;
}

.qrimg {
	display: flex;
	justify-content: center;
}
.qrimg-i{
	margin-right: 10px;
}

slider {
	width: 100%;
}

input {
	width: 100%;
	margin-bottom: 20upx;
}

.btns {
	display: flex;
	flex-direction: column;
	width: 100%;
}

button {
	width: 100%;
	margin-top: 10upx;
}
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
		margin-top: 100px;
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
	.confirm-order{
		width: 800px;
		margin-left: -200px;
	}
	.confirm-pay{
		width: 800px;
		margin-left: -200px;
	}
	.order-reminder{
		margin-top: 250px;
		margin-left: -250px;
		font-size: 20px;
	}
	.order-payType{
		margin-left: -220px;
		font-size: 22px;
		color: #000000;
	}
	.order-overTime{
		margin-top: 10px;
		margin-right: 120px;
	}
	.flush{
		color: #0066CC;
	}
	.font-overTime{
		color: #e23d37;
	}
</style>
