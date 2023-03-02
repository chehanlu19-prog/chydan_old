package com.sunyard.woopay.exchange.manager.market;

import com.alibaba.fastjson.JSON;
import com.kuye.chydan.common.core.constant.Rresult;
import com.kuye.chydan.service.market.dto.req.user.PageReq;
import com.kuye.chydan.service.market.dto.req.user.UserAuthReq;
import com.kuye.chydan.service.market.dto.req.user.UserBindRedReq;
import com.kuye.chydan.service.market.dto.req.user.UserIncomeDetailReq;
import com.kuye.chydan.service.market.dto.req.user.UserIncomeReq;
import com.kuye.chydan.service.market.dto.req.user.UserPhoneReq;
import com.kuye.chydan.service.market.dto.req.user.UserScanReq;
import com.kuye.chydan.service.market.dto.req.user.WechatUserLoginReq;
import com.kuye.chydan.service.market.dto.resp.user.UserAgreeListResp;
import com.kuye.chydan.service.market.dto.resp.user.UserIncomeResp;
import com.kuye.chydan.service.market.dto.resp.user.UserInfoResp;
import com.kuye.chydan.service.market.dto.resp.user.UserLoginResp;
import com.kuye.chydan.service.market.dto.resp.user.UserSettleListResp;
import com.kuye.chydan.service.market.feign.ChydanMarketFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author taoye
 * @description 微信服务号
 * @date 2023-03-01 09:29
 */
@Slf4j
@Service
public class WechatServerManager {

	@Autowired(required = false)
	private ChydanMarketFeign chydanMarketFeign;


	public Rresult<UserLoginResp> userLogin(WechatUserLoginReq wxLoginReq) {
		Rresult res = null;
		try {
			res = chydanMarketFeign.userLogin(wxLoginReq, SecurityConstants.FROM_IN);
			log.info("推广员静默登录调用结果:{}", JSON.toJSON(res));
		} catch (Exception e) {
			log.error("推广员静默登录调用异常:{}", e.getMessage());
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}

		if (res == null) {
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		} else {
			return res;
		}

	}

	public Rresult<UserInfoResp> getOne() {

		Rresult res = null;
		try {
			res = chydanMarketFeign.userQuery(SecurityConstants.FROM_IN);
			log.info("查询推广员信息调用结果:{}", JSON.toJSON(res));
		} catch (Exception e) {
			log.error("查询推广员信息异常:{}", e.getMessage());
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}

		if (res == null) {
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		} else {
			return res;
		}


	}

	public Rresult sendSms(UserPhoneReq req) {
		Rresult res = null;
		try {
			res = chydanMarketFeign.getVerifyCode(req, SecurityConstants.FROM_IN);
			log.info("获取手机验证码调用结果:{}", JSON.toJSON(res));
		} catch (Exception e) {
			log.error("获取手机验证码异常:{}", e.getMessage());
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}

		if (res == null) {
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		} else {
			return res;
		}

	}

	public Rresult<UserAgreeListResp> getUserAgree() {
		Rresult res = null;
		try {
			res = chydanMarketFeign.agreement(SecurityConstants.FROM_IN);
			log.info("协议查询调用结果:{}", JSON.toJSON(res));
		} catch (Exception e) {
			log.error("协议查询调用异常:{}", e.getMessage());
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}

		if (res == null) {
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		} else {
			return res;
		}


	}

	public Rresult auth(UserAuthReq req) {
		Rresult res = null;
		try {
			res = chydanMarketFeign.auth(req, SecurityConstants.FROM_IN);

			log.info("推广员灵活用工认证调用的结果:{}", JSON.toJSON(res));
		} catch (Exception e) {
			log.error("推广员灵活用工认证调用异常:{}", e.getMessage());
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}
		if (res == null) {
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		} else {
			return res;
		}

	}

	public Rresult bindRedCode(UserBindRedReq req) {

		Rresult res = null;
		try {
			res = chydanMarketFeign.bind(req, SecurityConstants.FROM_IN);

			log.info("推广员绑定空白红包码调用的结果:{}", JSON.toJSON(res));
		} catch (Exception e) {
			log.error("推广员绑定空白红包码调用异常:{}", e.getMessage());
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}
		if (res == null) {
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		} else {
			return res;
		}

	}

	public Rresult getRedCode() {

		Rresult res = null;
		try {
			res = chydanMarketFeign.get(SecurityConstants.FROM_IN);

			log.info("推广员领取生成码调用的结果:{}", JSON.toJSON(res));
		} catch (Exception e) {
			log.error("推广员领取生成码调用异常:{}", e.getMessage());
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}
		if (res == null) {
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		} else {
			return res;
		}


	}

	public Rresult<UserIncomeResp> getIncome(UserIncomeReq req) {
		Rresult res = null;
		try {
			res = chydanMarketFeign.queryIncome(req, SecurityConstants.FROM_IN);

			log.info("推广员查看收益调用的结果:{}", JSON.toJSON(res));
		} catch (Exception e) {
			log.error("推广员查看收益调用异常:{}", e.getMessage());
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}
		if (res == null) {
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		} else {
			return res;
		}


	}

	public Rresult<UserSettleListResp> settleList(PageReq req) {

		Rresult res = null;
		try {
			res = chydanMarketFeign.settleList(req, SecurityConstants.FROM_IN);

			log.info("结算明细查询调用的结果:{}", JSON.toJSON(res));
		} catch (Exception e) {
			log.error("结算明细查询调用异常:{}", e.getMessage());
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}
		if (res == null) {
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		} else {
			return res;
		}

	}

	public Rresult wxconfig(UserScanReq req) {
		Rresult res = null;
		try {
			res = chydanMarketFeign.wxconfig(req, SecurityConstants.FROM_IN);

			log.info("微信配置信息获取调用的结果:{}", JSON.toJSON(res));
		} catch (Exception e) {
			log.error("微信配置信息获取调用异常:{}", e.getMessage());
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}
		if (res == null) {
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		} else {
			return res;
		}

	}

	public Rresult incomeDetail( UserIncomeDetailReq req) {
		Rresult res = null;
		try {
			res = chydanMarketFeign.incomeDetail(req, SecurityConstants.FROM_IN);

			log.info("查看每天具体收益调用的结果:{}", JSON.toJSON(res));
		} catch (Exception e) {
			log.error("查看每天具体收益调用异常:{}", e.getMessage());
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}
		if (res == null) {
			return Rresult.failed(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		} else {
			return res;
		}
	}

}
