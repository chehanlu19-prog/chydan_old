package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.GalleryOrderRepayResponse;
import lombok.Data;

/**
 * @ClassName PrecreateRepayOrderRequest
 * @PACKAGE_NAME: com.sunyard.woopay.api.request
 * @Description: 还款订单预创建请求业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/3 16:59
 * @Version: V1.0
 */
@Data
public class GalleryRepayOrderRequest implements WoopayRequestContent<GalleryOrderRepayResponse> {

	/**
	 * 客户编号
	 */
	private String customerId;

	/**
	 * 平台订单编号
	 */
	private String orderId;

	/**
	 * 外部订单编号
	 */
	private String outOrderId;

	/**
	 * 实付金额
	 */
	private String payAmt;

	/**
	 * 支付方式编号
	 */
	private String payMethId;

	/**
	 * 子支付方式编号
	 */
	private String subMethId;

	/**
	 * 用户id
	 */
	private String openId;


    @Override
    public void validateParam() {
        //必输性校验
    }

    @Override
    public String getTxnCode() {
        return "2101";
    }

    @Override
    public String getUrl() {
        return "/exchange/order/repayment/pay";
    }

    @Override
    public Class<GalleryOrderRepayResponse> getResponseClass() {
        return GalleryOrderRepayResponse.class;
    }

}
