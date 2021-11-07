package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.BizUserTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.SysStatusEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.service.account.dto.issue.open.*;
import com.sunyard.woopay.service.account.entity.VAccountRouteInfo;
import com.sunyard.woopay.service.account.entity.VAccountRouteUsrDefault;
import com.sunyard.woopay.service.account.entity.VUsrInfo;
import com.sunyard.woopay.service.account.enums.AcctAuthError;
import com.sunyard.woopay.service.account.service.VAccountRouteInfoService;
import com.sunyard.woopay.service.account.service.VAccountRouteUsrDefaultService;
import com.sunyard.woopay.service.account.service.VUsrInfoService;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.entity.BizSysInfo;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author daoq.c
 * @date 2021-03-18 20:21:53
 */
@Slf4j
@Service
@AllArgsConstructor
public class AcctRouteManager {

	@Autowired
	private TxnBaseFeign txnBaseFeign;

	@Autowired
	private VAccountRouteInfoService vAccountRouteInfoService;

	@Autowired
	private VUsrInfoService vUsrInfoService;

	@Autowired
	private VAccountRouteUsrDefaultService vAccountRouteUsrDefaultService;

	/**
	 * 账户路由查询
	 * @param issueReqDto
	 * @return
	 */
	public ResponseDto queryAccountRoute(AcctRouteQueryIssueReqDto issueReqDto) {
		try {
			// 校验业务系统
			verifyBizSys(issueReqDto.getBizSysId());
			// 查询默认账户路由
			List<VAccountRouteInfo> vAccountRouteInfoList = vAccountRouteInfoService.list(
					Wrappers.lambdaQuery(VAccountRouteInfo.class)
							.eq(VAccountRouteInfo::getBizSysId, issueReqDto.getBizSysId()));
			// 封装返回
			List<AcctRoute> acctRouteList = vAccountRouteInfoList
					.stream()
					.map(obj -> {
						AcctRoute issueRespDto = new AcctRoute();
						issueRespDto.setBizSysId(obj.getBizSysId());
						issueRespDto.setAcctRouteId(obj.getAccountRouteId());
						issueRespDto.setAcctRouteName(obj.getAccountRouteName());
						return issueRespDto;
			}).collect(Collectors.toList());

			AcctRouteQueryIssueRespDto acctRouteQueryIssueRespDto = new AcctRouteQueryIssueRespDto();
			acctRouteQueryIssueRespDto.setAcctRouteList(acctRouteList);
			return ResponseDto.successResp(acctRouteQueryIssueRespDto);

		} catch (Exception e) {
			log.error("账户路由查询，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
	}

	public void verifyBizSys(String bizSysId){
		R result = txnBaseFeign.findOne(bizSysId);
		if (result.getData() == null) {
			throw new AuthValidateException(AcctAuthError.INVALID_BIZSYS_ID);
		}
		BizSysInfo bizSysInfo = JSONUtil.toBean(JSONUtil.parseObj(result.getData()), BizSysInfo.class);
		if(!StringUtils.equals(bizSysInfo.getStatus(), SysStatusEnum.NORMAL.getCode())){
			throw new AuthValidateException(AcctAuthError.BIZSYS_STATE_CLOSE);
		}
	}

	/**
	 * 修改商户默认账户路由
	 * @param issueReqDto
	 * @return
	 */
	public ResponseDto updateAccountRoute(AcctRouteUpdateIssueReqDto issueReqDto) {
		try {
			// 校验商户是否存在
			verifyBizUser(issueReqDto);
			// 校验账户路由
			verifyAcctRoute(issueReqDto);

			// 查询默认绑定账户路由
			VAccountRouteUsrDefault vAccountRouteUsrDefault = vAccountRouteUsrDefaultService.getOne(
					Wrappers.lambdaQuery(VAccountRouteUsrDefault.class).
							eq(VAccountRouteUsrDefault::getBizUsrId, issueReqDto.getBizUserId()));
			if(null == vAccountRouteUsrDefault){
				throw new AccountException(AcctAuthError.USER_ACCTROUTE_NOT_CONFIGURED);
			}
			// 修改商户默认账户路由
			vAccountRouteUsrDefault.setAccountRouteId(issueReqDto.getAcctRouteId());
			vAccountRouteUsrDefault.setUpdTime(LocalDateTime.now());
			vAccountRouteUsrDefaultService.updateById(vAccountRouteUsrDefault);
			// 返回响应
			AcctRouteUpdateIssueRespDto issueRespDto = new AcctRouteUpdateIssueRespDto();
			BeanUtils.copyProperties(issueReqDto, issueRespDto);
			issueRespDto.setStatus("S");
			return ResponseDto.successResp(issueRespDto);

		} catch (Exception e) {
			log.error("修改商户默认账户路由，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(), e.getMessage());
		}
	}

	private void verifyAcctRoute(AcctRouteUpdateIssueReqDto issueReqDto) {
		VAccountRouteInfo vAccountRouteInfo = vAccountRouteInfoService.getOne(
				Wrappers.lambdaQuery(VAccountRouteInfo.class)
						.eq(VAccountRouteInfo::getAccountRouteId, issueReqDto.getAcctRouteId()));
		if(null == vAccountRouteInfo){
			throw new AccountException(AcctAuthError.INVALID_ACCTROUTE_ID);
		}
	}

	private void verifyBizUser(AcctRouteUpdateIssueReqDto issueReqDto) {
		VUsrInfo vUsrInfo = vUsrInfoService.getOne(
				Wrappers.lambdaQuery(VUsrInfo.class).eq(VUsrInfo::getBizUsrId, issueReqDto.getBizUserId()));
		if(null == vUsrInfo){
			// 二级商户不存在
			throw new AccountException(AcctAuthError.INVALID_USER_ID);
		}
		if(StringUtils.equals(vUsrInfo.getUsrType(), BizUserTypeEnum.PERSON.getCode())){
			// 个人用户不支持配置账户路由
			throw new AccountException(AcctAuthError.PERSON_ACCTROUTE_NOT_SUPPORT);
		}
	}
}
