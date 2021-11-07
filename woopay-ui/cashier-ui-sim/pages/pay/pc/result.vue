<template xlang="wxml">
	<view class="container">
		<view class="qrimg">
			
			<div class="container " >
				<div class="header-title">
					<div class="withfit">
						<h2>订单支付结果</h2>
					</div>
					
				</div>
				<div class="confirm-order">
					<div class="section section-order">
						<i class="iconfont icon-right" v-show="txnStatus=='S'">√</i>
						<i class="iconfont icon-error" v-show="txnStatus=='F'">x</i>
						<p class="resultMsg">{{resultMsg}}</p>
						<div class ="order-info"  >
							<div class="fl">
								<view class="text post-info" >项目：{{subject}}</view>
								<view class="text" style="margin-right: 50px;color:#FF0000;"></view>
								<view class="text post-info" >订单号: {{payOrdId}}</view>
								
							</div>
							<div class="fr">
								<view class="total">
									订单金额 :
										<span class="money">
											<em>{{price}}</em>
											<span>元</span> 
										</span>
								</view>
							</div>
						</div>
						<!-- <button type="primary"  class="btn-finish" @click="finish()" >完 成</button> -->
					</div>
				</div>
				</div>
			</div>
			
		</view>
	</view>
</template>
<script>
export default {
	data() {
		return {
			subject:'',
			payOrdId:'',
			price:'',
			bizSysId:'',
			resultMsg:'',
			txnStatus:'',
			result:''
		}
	},
	methods: {
		finish(){
			if(this.returnUrl){
				window.clearTimeout(this.result);//去掉定时器  
				window.location.href = this.returnUrl;
			}
		}
	},
	onLoad: function (options) { 
		    this.payOrdId = options.payOrdId;
			this.price = options.orderAmt;
			this.subject = options.subject;
			this.returnUrl = options.returnUrl;
			this.txnStatus = options.txnStatus;
			if("S"===options.txnStatus){
				this.resultMsg='支付成功！'
			}else{
				this.txnStatus='F';
				this.resultMsg='支付失败！'
			}
			this.$nextTick(function () {
			    this.result = setInterval(this.finish, 5000);
			})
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
		height: 500px;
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
		margin-top:80px;
	}
	.order-info .fr{
		float: right;
	}
	.fr .total {
		color: #757575;
		font-size: 20px;
		margin-top: 110px;
		margin-right: 120px;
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
		margin-left: -80px;
		color: #616161;
		font-size: 20px;
		transition: height .3s ease;
	}
	.iconfont{
		font-family: iconfont!important;
		font-style: normal;
		-webkit-font-smoothing: antialiased;
		-webkit-text-stroke-width: .2px;
	}
	.icon-error{
		width: 100px;
		height: 100px;
		line-height: 90px;
		position: absolute;
		top: 420%;
		left: 25%;
		font-size: 80px;
		color: #ff0000;
		text-align: center;
		border: 2px solid #ff0000;
		border-radius: 50px;
		overflow: hidden;
	}
	.icon-right{
		width: 90px;
		height: 89px;
		line-height: 90px;
		position: absolute;
		top: 420%;
		left: 25%;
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
		margin-left: -180px;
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
	
	.resultMsg{
		width: 500px;
		height: 100px;
		line-height: 100px;
		position: absolute;
		top: 420%;
		left: 40%;
		font-size: 40px;
	}
</style>
