<template>
	<div style="background-color:#F9FAFC;">
		<div style="height: 20px;"></div>
		<div>
			<div>
				<view style="text-align: center;">
				  <view class="text" style="-webkit-flex: 1;flex: 1; font-size: 20px;">请在{{rocallTime}}内完成支付，超时订单将会自动取消</view>
				</view>
			</div>
			
			<div style="width: auto; text-align: center; margin-top: 20px;">
			
				<view class="uni-flex uni-row" style="-webkit-justify-content: space-between;justify-content: space-between;">
					<view class="text" style="margin-left: 50px;">项目：订单编号：{{orderId}}</view>
					<view class="text" style="margin-right: 50px;color:#FF0000;">应付金额￥{{price}}元</view>
				</view>
			
			</div>
			
			<div style="margin-left: 35px; margin-top: 60px;">
				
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
							<label class="text" v-for="(item, index) in payTypeList" :key="item.value">
								<span>
									<radio :value="item.value" :checked="index === current" @click="getRadioVal (item.value,item.name)" />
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
					<view class="text" style="font-size: 20px;">支付￥{{price}}元</view>
				</view>
				<view class="uni-flex uni-row" style="-webkit-justify-content: space-between;justify-content: space-between;">
					<view class="text"></view>
					<view class="text" style="margin-top: 10px;">
						<button type="primary" class="btn-commit" @click="pay()" round>去付款</button>
					</view>
				</view>
			</div>
			
			<div style="height: 20px;"></div>
		</div>

	</div>

</template>

<script>
	export default {
		data() {
			return {
				rocallTime: '30:00',
				options: {
					expirationTime: 45000000
				},
				payTypeList: [{
						value: '1',
						name: '微信支付'
					},
					{
						value: '2',
						name: '支付宝支付'
					},
					{
						value: '3',
						name: '其他支付'
					}
				],
				price: '20.00',
				current: 999999,
				orderId: "9554521666256666",
				submitPayType: {
					value: '',
					name: ''
				},
			}
		},
		onLoad(options) {
			// 这个expirationTime是从待支付列表中点击支付按钮传递过来的时间戳参数
			this.expirationTime = options.expirationTime;
			// 如果没有这个时间戳参数，则代表是从创建订单的时候进入的此支付页面，默认为4500000时间。
			var result = 45000000;
			if (options.expirationTime) {
				var now = new Date();
				var end = new Date(options.expirationTime);
				// 用当前的时间与时间戳时间比较，如果到了时间戳时间，则代表倒计时结束，交易失败。
				if (end - now > 45000000) {
					result = 45000000;
				} else {
					result = Math.floor(end - now);
				}
			}
			this.runBack(result);

		},
		methods: {
			runBack(cm) {
				if (cm > 0) {
					cm > 60000 ?
						(this.rocallTime = (new Date(cm).getMinutes() < 10 ? "0" + new Date(cm).getMinutes() : new Date(cm).getMinutes()) +
							":" + (new Date(cm).getSeconds() < 10 ? "0" + new Date(cm).getSeconds() : new Date(cm).getSeconds())) :
						(this.rocallTime = "00:" + (new Date(cm).getSeconds() < 10 ? "0" + new Date(cm).getSeconds() : new Date(cm).getSeconds()));
					let _msThis = this;
					// 此处是一个递归，调用时间计时器函数，一秒时间减少一秒，一秒后继续调用当前函数，这就是函数的递归。
					setTimeout(function() {
						cm -= 1000;
						_msThis.runBack(cm);
					}, 1000);
				} else {
					this.ispay = false
				}
			},
			getRadioVal(value, name) {
				console.log("当前选择的支付方式为：", value + name)
				this.submitPayType.value = value;
				this.submitPayType.name = name;
			},
			radioChange: function(evt) {
				for (let i = 0; i < this.payTypeList.length; i++) {
					if (this.payTypeList[i].value === evt.target.value) {
						this.current = i;
						break;
					}
				}
			},
			pay() {
				if (this.submitPayType.name === "") {
					console.log("请先选择支付方式")
				} else {
					console.log("当前选择的支付方式为：", this.submitPayType.name)
				}
			},
		}
	}
</script>

<style>
</style>
