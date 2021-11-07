package com.sunyard.woopay.api.response.into;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @Description
 * @Author : diao.w
 * @Date : 2021/1/19 15:58
 * @Version : 1.0
 */
@Data
public class UserInfoSyncResponse extends WoopayResponseContent {

    /**
     * 同步状态
     */
	private String synchronizedStatus;
}
