package com.sunyard.woopay.service.core.dto.req;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:微信获取access_token请求参数
 * @author: ali.lv
 * @create: 2022/03/10 3:01 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccessTokenReqDto {

	private String grant_type;

	private String appid;

	private String secret;

	private String accessTokenUrl;

}
