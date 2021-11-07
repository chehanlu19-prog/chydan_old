package com.sunyard.woopay.common.security.token.service.Impl;


import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.sunyard.woopay.common.core.exception.CommonException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.token.dto.TokenCreateResult;
import com.sunyard.woopay.common.security.token.dto.TokenInfo;
import com.sunyard.woopay.common.security.token.dto.TokenUserInfo;
import com.sunyard.woopay.common.security.token.enums.SecurityEnums;
import com.sunyard.woopay.common.security.token.service.TokenService;
import com.sunyard.woopay.common.security.token.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @Description token实现类
 * @Author : diao.w
 * @Date : 2021/1/28 15:48
 * @Version : 1.0
 */
@Service(value = "tokenService")
@Slf4j
public class TokenServiceImpl implements TokenService {

	/**
	 * token生成加密串
	 */
	private static String tokenSecret = "f26e587c28064d0e855e72c0a6a0e618";

	/**
	 * token 信息临时名称
	 */
	private static String userInfoKey = "userInfo";



	/**
	 * 生成token
	 *
	 * @param tokenUserInfo
	 * @return
	 */
    @Override
	public TokenCreateResult sign(TokenUserInfo tokenUserInfo) {
		try {
			//转换订单创建时间格式
			Long createTime = DateUtils.dateToStamp(tokenUserInfo.getCreateTime());
			//过期时间
			Date date = new Date(createTime + tokenUserInfo.getActiveTime()*60*1000L);
			//处理到期时间格式
			String expireTime = dealTime(date);
			//私钥及加密算法
			Algorithm algorithm = Algorithm.HMAC256(tokenSecret);
			//设置头部信息
			Map<String, Object> header = new HashMap<>(2);
			header.put("typ", "jwt");
			header.put("alg", "HS256");
			// 附带user信息，生成签名
			String token = JWT.create()
					.withHeader(header)
					.withClaim(userInfoKey, JsonUtils.toJsonString(tokenUserInfo))
//					.withExpiresAt(date)
					.sign(algorithm);
			//封装token信息
			TokenInfo tokenInfo = createTokenInfo(tokenUserInfo, token, expireTime);
			return TokenCreateResult.success(token, tokenInfo);
		} catch (UnsupportedEncodingException e) {
			log.error("生成token出现错误:", e);
			return TokenCreateResult.fail(SecurityEnums.TOKEN_CREATE_ERROR_001);
		}
	}


	private TokenInfo createTokenInfo(TokenUserInfo tokenUserInfo, String token, String expireTime) {
		TokenInfo tokenInfo = new TokenInfo();
		tokenInfo.setBizSysId(tokenUserInfo.getBizSysId());
		tokenInfo.setUserId(tokenUserInfo.getUserId());
		tokenInfo.setOrdLogId(tokenUserInfo.getOrdLogId());
		tokenInfo.setCreateTime(tokenUserInfo.getCreateTime());
		tokenInfo.setExpireTime(expireTime);
		tokenInfo.setActiveTime(tokenUserInfo.getActiveTime());
		tokenInfo.setToken(token);
		return tokenInfo;
	}


	/**
	 * 校验并更新token信息
	 *
	 * @param tokenInfo
	 * @return
	 */
	@Override
	public TokenUserInfo verify(TokenInfo tokenInfo) {
		// 校验参数
		verifyParam(tokenInfo.getBizSysId(), tokenInfo.getUserId(), tokenInfo.getOrdLogId(), tokenInfo.getToken());
		// 验证并读取token参数
		TokenUserInfo tokenUserInfo = verify(tokenInfo.getToken());
		// 检查上送token的用户信息与报文传递用户信息是否一致
		verifyTokenParam(tokenUserInfo, tokenInfo);
		return tokenUserInfo;
	}



	private void verifyTokenParam(TokenUserInfo tokenUserInfo, TokenInfo tokenInfo) {
		if (tokenInfo == null) {
			throw new CommonException(SecurityEnums.TOKEN_USER_ERROR_001);
		}
		if (!StringUtils.equals(tokenInfo.getOrdLogId(), tokenUserInfo.getOrdLogId())) {
			throw new CommonException(SecurityEnums.REQORDID_NULL_ERROR_001);
		}
		if (!StringUtils.equals(tokenInfo.getBizSysId(), tokenUserInfo.getBizSysId())) {
			throw new CommonException(SecurityEnums.TOKEN_DIFFERENT_SYSTEM_ID);
		}
		if (!StringUtils.equals(tokenInfo.getUserId(), tokenUserInfo.getUserId())) {
			throw new CommonException(SecurityEnums.TOKEN_DIFFERENT_USER_ID);
		}
		boolean isExpire = verifyActiveTime(tokenInfo);
		if (!isExpire) {
			throw new CommonException(SecurityEnums.TOKEN_VERIFY_ERROR_002);
		}
	}

	private String dealTime(Date date) {
		SimpleDateFormat formatter = new SimpleDateFormat(DateUtils.STYLE_TRANS_TIME);
		return formatter.format(date);
	}


	private boolean verifyActiveTime(TokenInfo tokenInfo) {
		// 获取失效时间
		String expireTimeStr = tokenInfo.getExpireTime();
		Date expireTime = DateUtils.toDate(expireTimeStr, DateUtils.STYLE_TRANS_TIME);
		Date currentTime = new Date();
		return currentTime.before(expireTime);
	}


	private void verifyParam(String bizSysId, String userId, String OrdLogId, String token) {
		if (StringUtils.isEmpty(token)) {
			throw new CommonException(SecurityEnums.TOKEN_NULL_ERROR_001);
		}
		if (StringUtils.isEmpty(OrdLogId)) {
			throw new CommonException(SecurityEnums.TOKEN_NULL_ERROR_001);
		}
		if (StringUtils.isEmpty(userId)) {
			throw new CommonException(SecurityEnums.TOKEN_LACK_USER_ID);
		}
		if (StringUtils.isEmpty(bizSysId)) {
			throw new CommonException(SecurityEnums.TOKEN_LACK_SYSTEM_ID);
		}
	}

	private TokenUserInfo verify(String token) {
		try {
			Algorithm algorithm = Algorithm.HMAC256(this.tokenSecret);
			JWTVerifier verifier = JWT.require(algorithm).build();
			DecodedJWT jwt = verifier.verify(token);
			// token不存在
			if (jwt == null) {
				throw new CommonException(SecurityEnums.TOKEN_USER_ERROR_001);
			}
			// 读取用户信息
			String userInfoJson = jwt.getClaim(this.userInfoKey).asString();
			return JsonUtils.toBean(userInfoJson, TokenUserInfo.class);
		} catch (Exception e) {
			log.error("验证token出现错误:", e);
			throw new CommonException(SecurityEnums.TOKEN_VERIFY_ERROR_003);
		}
	}




}
