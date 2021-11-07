<template>
	<form name="punchout_form" method="post" action="https://openapi.alipay.com/gateway.do?charset=UTF-8&method=alipay.trade.wap.pay&sign=I0KQOQknc5QMRJJOQcrq0KrmGhersQLTLP3aUXqPUKezNGX9CFEDBvO0Nez6bDqwrsJcetIeL9cghzL%2FJPSpptK7v3%2F64zmFwIMiTmamENwNyNkMvboYpQXMu0qoNczAAt7WdDq9%2F9SmluWHNnJmAp%2FyHNAEgtrlaHXBNCi7YUs%3D&notify_url=https%3A%2F%2F117.135.202.16%3A8781%2Falipay%2Fnotify&version=1.0&app_id=2017060207404264&sign_type=RSA&timestamp=2021-03-01+14%3A27%3A38&alipay_sdk=alipay-sdk-java-3.1.0&format=json"> 
	<input type="hidden" name="biz_content" value="{&quot;extend_params&quot;:{&quot;sys_service_provider_id&quot;:&quot;2088521634787278&quot;},&quot;total_amount&quot;:99.99,&quot;subject&quot;:&quot;测试5271订单&quot;,&quot;product_code&quot;:&quot;QUICK_WAP_WAY&quot;}">
	<input type="submit" value="立即支付" style="display:none" > 
	</form> 
</template>

<script>
	
	src="https://code.jquery.com/jquery-3.5.1.min.js">
	document.forms[0].submit();

</script>

