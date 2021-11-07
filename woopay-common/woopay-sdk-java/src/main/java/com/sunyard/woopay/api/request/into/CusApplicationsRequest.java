package com.sunyard.woopay.api.request.into;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.into.CusApplicationsResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 个人进件
 * @Author : diao.w
 * @Date : 2021/1/19 14:20
 * @Version : 1.0
 */
@Data
public class CusApplicationsRequest implements WoopayRequestContent<CusApplicationsResponse> {

    /**
     * 请求唯一编号
     */
	private String reqApplyId;

	/**
	 * 证件信息
	 */
	private IdCard idCard;

	/**
	 * 手机号码
	 */
	private String mobileNumber;

	/**
	 * 绑定账户信息
	 */
	private SettleAcct settleAcct;

	/**
	 * 短信验证码
	 */
	private String smsCode;

	/**
	 * 交易授权码
	 */
	private String password;

	/**
	 * 系统Id
	 */
	private String bizSysId;

	/**
	 * 用户Id
	 */
	private String bizUserId;

	/**
	 * 是否设置为默认收款户
	 */
	private String defaultFlag;

	/**
	 * 账户路由编号
	 */
	private String accountRouteId;

	/**
	 * 自定义参数
	 */
	private Object metadata;

    @Override
    public String getTxnCode() {
        return "AI0003";
    }

    @Override
    public String getUrl() {
        return "/into/cusApplications";
    }

    @Override
    public Class<CusApplicationsResponse> getResponseClass() {
        return CusApplicationsResponse.class;
    }

    @Override
    public void validateParam() {

    }

    @AllArgsConstructor
	@NoArgsConstructor
    @Data
    public static class IdCard {
		private String copy;
		private String national;
		private String name;
		private String number;
		private String validTime;
	}
}
