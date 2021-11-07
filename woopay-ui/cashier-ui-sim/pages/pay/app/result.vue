<!--支付结果页面 -->
<template>
	<div class="all-div">
		<uni-nav-bar left-icon="back" left-text="返回" @clickLeft=clickLeft()  title="支付结果"></uni-nav-bar>
		<view class="order-info" >
			<view class="order-subject">{{subject}}</view>
			<view class="order-amt">￥{{orderAmt}}</view>
		</view>
		<view class="payResult">
			<image style="width: 40px; height: 40px;" :src="logo" /></i>
			<span class="result-text" >{{message}}</span>
		</view>
	</div>
	
	
</template>

<script>
	import uniNavBar from '@/components/uni-nav-bar/uni-nav-bar.vue'
	export default {
		data() {
			return {
				orderAmt:'',
				subject:'',
				returnUrl:'',
				logo:'',
				message:''
			}
		},
		onLoad(options) {
			this.payOrdId = options.payOrdId;
			this.orderAmt = options.orderAmt;
			this.subject = options.subject;
			this.returnUrl = options.returnUrl;
			this.txnStatus = options.txnStatus;
			if("S" === options.txnStatus){
				this.logo='../../../static/result/success.png',
				this.message='支付成功！'
			}else{
				this.logo='../../../static/result/fail.png';
				this.message='支付失败！';
			}
			this.$nextTick(function () {
			    this.result = setInterval(this.finish, 5000);
			})
			
			
		},
		methods: {
			finish(){
				if(this.returnUrl){
					window.clearTimeout(this.result);//去掉定时器  
					window.location.href = this.returnUrl;
				}
			},
			clickLeft(){
				uni.navigateBack()
			}
			


		}
	}
</script>

<style>
	.all-div{
		height: 100%;
		background: #FFFFFF;
	}
	.payResult{
		background: #FFFFFF;
		margin-left: 100px;
	}
	.order-subject{
		font-size: 20px;
	}
	.order-info{
		height:100px;
		text-align: center;
	}
	
	.order-amt{
		font-size: 30px;
	}
	.result-text{
		font-size: 30px;
	}

	
	
</style>
