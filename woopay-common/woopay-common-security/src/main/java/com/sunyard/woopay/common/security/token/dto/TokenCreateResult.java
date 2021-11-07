package com.sunyard.woopay.common.security.token.dto;


import com.sunyard.woopay.common.core.dto.BaseResult;
import com.sunyard.woopay.common.core.util.enums.EnumAware;
import lombok.Getter;
import lombok.Setter;

/**
 * @Description token生成结果
 * @Author : diao.w
 * @Date : 2021/1/28 16:16
 * @Version : 1.0
 */
public class TokenCreateResult extends BaseResult {

	/**
	 * token
	 */
	@Getter
	@Setter
	private String token;

	/**
	 * 生成成功后的token信息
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
	 * @param token
	 */
	public TokenCreateResult(
			boolean result , String errorCode , String errorMsg , String token ,
			TokenInfo tokenInfo
	) {
		super( result , errorCode , errorMsg );
		this.token = token;
		this.tokenInfo = tokenInfo;
	}

	/**
	 * token生成成功
	 *
	 * @param token
	 * @return
	 */
	public static TokenCreateResult success( String token , TokenInfo tokenInfo ) {
		return new TokenCreateResult( true , null , null , token , tokenInfo );
	}

	/**
	 * token生成失败
	 *
	 * @param enumAware
	 * @return
	 */
	public static TokenCreateResult fail( EnumAware enumAware ) {
		return new TokenCreateResult( false , enumAware.getCode( ) , enumAware.getMsg( ) , null , null );
	}
}
