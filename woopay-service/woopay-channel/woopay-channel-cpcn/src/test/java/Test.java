import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.HttpTools;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description:
 * @date 2021-08-03 11:01:03
 * @Version 1.0
 */
public class Test {
	public static void main(String[] args) {

		//聚合扫码支付测试
//		String url = "http://localhost:6071/scanCodePay";
//		Map< String, Object > request = new HashMap<>( );
//		request.put("bizSysId","0001");
//		request.put("subject","b2c测试");
//		request.put("outTime",10);
//		request.put("ordAmt",new BigDecimal("55.55"));
//		request.put("payOrdId",DateUtils.getDateTime());//20210804102553
//		request.put("gateChnId","ZJB2C_ALIPAY");
//		System.out.println( "请求信息:" + JSON.toJSONString( request ) );
//		String respMsg = HttpTools.doPost( url , JSON.toJSONString( request ) );
//		System.out.println( "返回消息:" + respMsg );



		//聚合支付订单查询测试
		String url = "http://localhost:6071/orderQuery";
		Map< String, Object > request = new HashMap<>( );
		request.put("bizSysId","0001");
		request.put("payOrdId","20210804141858");//83684054842474496
		request.put("appType","05");
		request.put("gateChnId","ZJB2C_ALIPAY");
		System.out.println( "请求信息:" + JSON.toJSONString( request ) );
		String respMsg = HttpTools.doPost( url , JSON.toJSONString( request ) );
		System.out.println( "返回消息:" + respMsg );


		//聚合支付订单退款测试
//		String url = "http://localhost:6071/refund";
//		Map< String, Object > request = new HashMap<>( );
//		request.put("bizSysId","0001");
//		request.put("payOrdId","20210804111929");
//		request.put("refOrdId",DateUtils.getDateTime());
//		request.put("appType","05");
//		request.put("bizType","A");
//		request.put("refAmt",new BigDecimal("58.88"));
//		request.put("ordAmt",new BigDecimal("58.88"));
//		request.put("gateChnId","ZJB2C_ALIPAY");
//		System.out.println( "请求信息:" + JSON.toJSONString( request ) );
//		String respMsg = HttpTools.doPost( url , JSON.toJSONString( request ) );
//		System.out.println( "返回消息:" + respMsg );


		//聚合支付退款订单查询测试
//		String url = "http://localhost:6071/ordRfdQuery";
//		Map< String, Object > request = new HashMap<>( );
//		request.put("bizSysId","0001");
//		request.put("refOrdId","202108041407181");
//		request.put("appType","05");
//		request.put("gateChnId","ZJB2C_ALIPAY");
//		System.out.println( "请求信息:" + JSON.toJSONString( request ) );
//		String respMsg = HttpTools.doPost( url , JSON.toJSONString( request ) );
//		System.out.println( "返回消息:" + respMsg );


		//聚合支付订单关闭测试
//		String url = "http://localhost:6071/orderClose";
//		Map< String, Object > request = new HashMap<>( );
//		request.put("bizSysId","0001");
//		request.put("payOrdId","20210804141858");
//		request.put("appType","05");
//		request.put("gateChnId","ZJB2C_ALIPAY");
//		System.out.println( "请求信息:" + JSON.toJSONString( request ) );
//		String respMsg = HttpTools.doPost( url , JSON.toJSONString( request ) );
//		System.out.println( "返回消息:" + respMsg );






	}
}
