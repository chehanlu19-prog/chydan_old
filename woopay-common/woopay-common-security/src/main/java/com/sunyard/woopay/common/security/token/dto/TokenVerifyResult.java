package com.sunyard.woopay.common.security.token.dto;

import com.sunyard.woopay.common.core.dto.BaseResult;
import com.sunyard.woopay.common.core.util.enums.EnumAware;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * @Description * @Description
 * @Author : diao.w
 * @Date : 2021/1/28 16:16
 * @Version : 1.0
 */
@Data
public class TokenVerifyResult extends BaseResult {

	/**
	 * token中包含的用户信息
	 */
	@Getter
	@Setter
	private TokenUserInfo userInfo;

	/**
	 * 校验通过更新后的token信息
	 */
	@Getter
	@Setter
	private TokenInfo tokenInfo;

	/**
	 * 结果依赖传入
	 *
	 * @param result
	 * @param errorCode
	 * @param errorMsg
	 * @param userInfo
	 * @param tokenInfo
	 */
	public TokenVerifyResult( boolean result , String errorCode , String errorMsg , TokenUserInfo userInfo ,
							  TokenInfo tokenInfo ) {
		super( result , errorCode , errorMsg );
		this.userInfo = userInfo;
		this.tokenInfo = tokenInfo;
	}

	/**
	 * 通过
	 *
	 * @param userInfo
	 * @param tokenInfo
	 */
	public static TokenVerifyResult pass( TokenUserInfo userInfo , TokenInfo tokenInfo ) {
		return new TokenVerifyResult( true , null , null , userInfo , tokenInfo );
	}

	/**
	 * 未通过
	 *
	 * @param enumAware
	 */
	public static TokenVerifyResult notPass( EnumAware enumAware ) {
		return new TokenVerifyResult( false , enumAware.getCode( ) , enumAware.getMsg( ) , null , null );
	}
}
