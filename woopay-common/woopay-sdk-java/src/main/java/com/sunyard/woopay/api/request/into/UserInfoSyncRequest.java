package com.sunyard.woopay.api.request.into;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.into.UserInfoSyncResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description 用户信息批量同步
 * @Author : diao.w
 * @Date : 2021/1/19 14:20
 * @Version : 1.0
 */
@Data
public class UserInfoSyncRequest implements WoopayRequestContent<UserInfoSyncResponse> {

    /**
     * 请求订单号
     */
	private List<UserInfo> userInfoList;

    @Override
    public String getTxnCode() {
        return "AI0000";
    }

    @Override
    public String getUrl() {
        return "/into/userInfoSyncList";
    }

    @Override
    public Class<UserInfoSyncResponse> getResponseClass() {
        return UserInfoSyncResponse.class;
    }

    @Override
    public void validateParam() {

    }

    @Data
	@AllArgsConstructor
	@NoArgsConstructor
    public static class UserInfo {
		/**
		 * 主键
		 */
//		private String userId;
		/**
		 * 业务用户号
		 */
		private String bizUsrId;
		/**
		 * 业务用户名称
		 */
		private String refUsrName;
		/**
		 * 用户类型
		 */
		private String usrType;
		/**
		 * 状态
		 */
//		private String status;
		/**
		 * 进件标识
		 */
//		private String applyFlag;
		/**
		 * 自定义参数
		 */
		private Object metadata;
	}
}
