package com.sunyard.woopay.service.account.service;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.BizTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.SysStatusEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.service.account.dto.issue.BaseReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.GuaranteeConfirmIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.GuaranteeReceiptIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.ImmediateReceiptIssueReqDto;
import com.sunyard.woopay.service.account.entity.*;
import com.sunyard.woopay.service.account.enums.AcctAuthError;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.entity.BizSysInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description RB 请求体的具体业务信息， RS: 返回对象的具体业务信息
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
public abstract class AbstractCommonReqService<RB extends BaseReqDto> {

	private static Logger log = LoggerFactory.getLogger(AbstractCommonReqService.class);

	@Autowired
	private TxnBaseFeign txnBaseFeign;

	@Autowired
	private VAcctLogService vAcctLogService;

	@Autowired
	private VAccountRouteInfoService vAccountRouteInfoService;

	@Autowired
	private VAccountSystemInfoService vAccountSystemInfoService;

	@Autowired
	private VAccountRouteUsrDefaultService vAccountRouteUsrDefaultService;

	@Autowired
	private VBalanceAcctInfoService vBalanceAcctInfoService;

	@Autowired
	private VAcctRechargeLogService vAcctRechargeLogService;

	@Autowired
	private VAcctConsumeLogService vAcctConsumeLogService;

	@Autowired
	private VGuaranteeConfirmLogService vGuaranteeConfirmLogService;

	@Autowired
	private VAccountRouteSysDefaultService vAccountRouteSysDefaultService;

	/**
	 * 业务参数合法性校验
	 *
	 * @param reqDto 业务数据实例
	 */
	public void validateParam(RB reqDto) {
		reqDto.validateParam();
	}

	/**
	 * 执行业务操作
	 *
	 * @param reqDto
	 */
	public abstract void bizValidate(RB reqDto, Map<String, Object> context);

	/**
	 * 解析数据
	 *
	 * @param reqDto
	 * @param context
	 * @return
	 */
	public abstract ResponseDto doBiz(RB reqDto, Map<String, Object> context);


	/**
	 * 业务主流程
	 * @param reqDto
	 * @return
	 */
	public ResponseDto service(RB reqDto) {

		ResponseDto response = new ResponseDto();
		//  业务校验时查询的数据放入内存，避免重复访问数据库
		Map<String, Object> context = new HashMap<>(16);

		try {
			// 1.获取到具体业务数据后，校验业务参数合法性校验
			validateParam(reqDto);

			// 2.获取到具体业务数据后，需要校验该业务是否合法
			bizValidate(reqDto, context);

			// 3.业务处理模块
			response = doBiz(reqDto, context);

		} catch (Exception e) {

			log.error("业务异常：", e);
			if (e instanceof AccountException) {
				// 业务处理失败
				response.setCode(RespCode.FAIL.code());
				response.setMsg(RespCode.FAIL.msg());
				response.setSubCode(((AccountException) e).getErrCode());
				response.setSubMsg(e.getMessage());

			}else if(e instanceof AuthValidateException) {
				// 授权权限不足
				response.setCode(RespCode.INSUFFICIENT_AUTH.code());
				response.setMsg(RespCode.INSUFFICIENT_AUTH.msg());
				response.setSubCode(((AuthValidateException) e).getErrCode());
				response.setSubMsg(e.getMessage());

			}else if(e instanceof ParamValidateMissException) {
				// 缺少必选参数
				response.setCode(RespCode.MISS_REQUIRED_PARAM.code());
				response.setMsg(RespCode.MISS_REQUIRED_PARAM.msg());
				response.setSubCode(((ParamValidateMissException) e).getErrCode());
				response.setSubMsg(e.getMessage());

			}else if(e instanceof ParamValidateIllegalException){
				// 非法参数
				response.setCode(RespCode.WRONG_PARAM.code());
				response.setMsg(RespCode.WRONG_PARAM.msg());
				response.setSubCode(((ParamValidateIllegalException) e).getErrCode());
				response.setSubMsg(e.getMessage());

			}else{
				// 未知异常
				response.setCode(RespCode.UNKNOWN_ERROR.code());
				response.setMsg(RespCode.UNKNOWN_ERROR.msg());
				response.setSubCode(RespCode.UNKNOWN_ERROR.code());
				response.setSubMsg("系统服务内部异常");
			}

		} finally {
			// 执行业务处理
			log.info("应答数据：" + JSONObject.toJSON(response));
		}

		return response;
	}

	/**
	 * 校验业务系统
	 * @param bizSysId
	 * @param context
	 * @return
	 */
	public BizSysInfo verifyBizSys(String bizSysId, Map<String, Object> context){

		R result = txnBaseFeign.findOne(bizSysId);
		if (result.getData() == null) {
			throw new AuthValidateException(AcctAuthError.INVALID_BIZSYS_ID);
		}
		BizSysInfo bizSysInfo = JSONUtil.toBean(JSONUtil.parseObj(result.getData()), BizSysInfo.class);
		if(!StringUtils.equals(bizSysInfo.getStatus(), SysStatusEnum.NORMAL.getCode())){
			throw new AuthValidateException(AcctAuthError.BIZSYS_STATE_CLOSE);
		}
		context.put("bizSysInfo", bizSysInfo);
		return bizSysInfo;
	}

	/**
	 * 校验账户系统
	 * @param accountSysId
	 * @param context
	 */
	public VAccountSystemInfo verifyAccountSystem(String accountSysId, Map<String, Object> context) {

		VAccountSystemInfo vAccountSystemInfo = vAccountSystemInfoService.getOne(
				Wrappers.<VAccountSystemInfo>lambdaQuery()
						.eq(VAccountSystemInfo::getAccountSysId, accountSysId));

		if(null == vAccountSystemInfo){
			// 外部账户系统不存在
			throw new AccountException(AcctAuthError.INVALID_ACCOUNTSYS_ID);
		}
		if(!StringUtils.equals(vAccountSystemInfo.getStatus(), SysStatusEnum.NORMAL.getCode())){
			throw new AuthValidateException(AcctAuthError.ACCOUNTSYS_STATE_CLOSE);
		}
		context.put("vAccountSystemInfo", vAccountSystemInfo);
		return vAccountSystemInfo;
	}

	/**
	 * 查询账户路由
	 * @param accountRouteId
	 * @param context
	 */
	public VAccountRouteInfo verifyAccountRoute(String accountRouteId, Map<String, Object> context) {

		VAccountRouteInfo vAccountRouteInfo = vAccountRouteInfoService.getOne(
				Wrappers.<VAccountRouteInfo>lambdaQuery().eq(VAccountRouteInfo::getAccountRouteId, accountRouteId));

		if(null == vAccountRouteInfo){
			// 账户路由不存在
			throw new AuthValidateException(AcctAuthError.ACCOUNT_ROUTE_NOT_CONFIGURED);
		}
		// 校验状态
		if(!StringUtils.equals(vAccountRouteInfo.getStatus(), SysStatusEnum.NORMAL.getCode())){
			throw new AuthValidateException(AcctAuthError.ACCOUNT_ROUTE_STATE_CLOSE);
		}

		context.put("vAccountRouteInfo", vAccountRouteInfo);
		return vAccountRouteInfo;
	}

	/**
	 * 查询账户路由编号
	 * @param bizSysInfo
	 * @param bizSysId
	 * @param bizUsrId
	 * @return
	 */
	public String queryAcctRouteId(BizSysInfo bizSysInfo, String bizSysId, String bizUsrId) {
		if(StringUtils.equals(bizSysInfo.getType(), BizTypeEnum.ONLINE.getCode())){
			// B2C场景，使用业务系统账户路由编号
			return querySysAcctRouteId(bizSysId);
		} else {
			// B2B场景，使用用户默认账户路由编号
			return queryUserAcctRouteId(bizUsrId);
		}
	}

	/**
	 * 查找业务系统配置的默认账户路由
	 * @param bizSysId
	 * @return
	 */
	public String querySysAcctRouteId(String bizSysId) {
		VAccountRouteSysDefault vAccountRouteSysDefault = vAccountRouteSysDefaultService.getById(bizSysId);
		if(null == vAccountRouteSysDefault){
			throw new AuthValidateException(AcctAuthError.DEFAULT_ACCTROUTE_NOT_CONFIGURED);
		}
		return vAccountRouteSysDefault.getAccountRouteId();
	}

	/**
	 * 查找用户配置的默认账户路由
	 * @param bizUserId
	 * @return
	 */
	public String queryUserAcctRouteId(String bizUserId) {
		VAccountRouteUsrDefault vAccountRouteUsrDefault = vAccountRouteUsrDefaultService.getById(bizUserId);
		if(null == vAccountRouteUsrDefault){
			throw new AuthValidateException(AcctAuthError.DEFAULT_ACCTROUTE_NOT_CONFIGURED);
		}
		return vAccountRouteUsrDefault.getAccountRouteId();
	}

	/**
	 * 校验电子账簿
	 * @param bizUserId
	 * @param accountSysId
	 */
	public VBalanceAcctInfo verifyBalanceAcct(String bizUserId, String accountSysId, Map<String, Object> context) {
		VBalanceAcctInfo vBalanceAcctInfo = vBalanceAcctInfoService
				.getOne(Wrappers.<VBalanceAcctInfo>lambdaQuery()
						.eq(VBalanceAcctInfo::getBizUserId, bizUserId)
						.eq(VBalanceAcctInfo::getRefSysId, accountSysId));
		if(null == vBalanceAcctInfo){
			// 未找到电子账簿
			throw new AuthValidateException(AcctAuthError.BALANCE_NOT_EXIST);
		}
		if(StringUtils.equals(vBalanceAcctInfo.getStatus(), "C")){
			// 电子账簿不可用
			throw new AuthValidateException(AcctAuthError.BALANCE_STATE_CLOSE);
		}
		context.put("vBalanceAcctInfo", vBalanceAcctInfo);
		return vBalanceAcctInfo;
	}

	/**
	 * 校验及时到账记账主流水
	 * @param reqDto
	 * @param context
	 * @return
	 */
	public VAcctLog verifyAcctLogImmediateReceipt(ImmediateReceiptIssueReqDto reqDto, Map<String, Object> context){
		// 查询交易流水
		VAcctLog vAcctLog = vAcctLogService.getOne(Wrappers.<VAcctLog>lambdaQuery()
				.eq(VAcctLog::getBizSysId, reqDto.getBizSysId())
				.eq(VAcctLog::getBizUsrId, reqDto.getBizUsrId())
				.eq(VAcctLog::getSrcTransId, reqDto.getSrcTransId()));
		if(null != vAcctLog){
			if(StringUtils.equals(vAcctLog.getStatus(), AcctStatusEnum.SUCCESS.getCode())){
				throw new AccountException(AcctBusinessError.ACCT_LOG_ALREADY_SUCCESS);
			}
			if(reqDto.getTotalAmount().compareTo(vAcctLog.getTotalAmount())!=0){
				throw new AccountException(AcctBusinessError.ACCT_TOTAL_AMMT_DIFF);
			}
		}
		// 缓存
		context.put("vAcctLog", vAcctLog);
		return vAcctLog;
	}

	public VAcctLog verifyAcctLogGuaranteeReceipt(GuaranteeReceiptIssueReqDto reqDto, Map<String, Object> context){
		// 查询交易流水
		VAcctLog vAcctLog = vAcctLogService.getOne(Wrappers.<VAcctLog>lambdaQuery()
				.eq(VAcctLog::getBizSysId, reqDto.getBizSysId())
				.eq(VAcctLog::getBizUsrId, reqDto.getBizUsrId())
				.eq(VAcctLog::getSrcTransId, reqDto.getSrcTransId()));
		if(null != vAcctLog){
			if(StringUtils.equals(vAcctLog.getStatus(), AcctStatusEnum.SUCCESS.getCode())){
				throw new AccountException(AcctBusinessError.ACCT_LOG_ALREADY_SUCCESS);
			}
			if(reqDto.getTotalAmount().compareTo(vAcctLog.getTotalAmount())!=0){
				throw new AccountException(AcctBusinessError.ACCT_TOTAL_AMMT_DIFF);
			}
			/*if(reqDto.getActualAmount().compareTo(vAcctLog.getActualAmount())!=0){
				throw new AccountException();
			}
			if(reqDto.getFeeAmount().compareTo(vAcctLog.getFeeAmount())!=0){
				throw new AccountException();
			}*/
		}
		// 缓存
		context.put("vAcctLog", vAcctLog);
		return vAcctLog;
	}



	/**
	 * 校验记账充值流水
	 * @param bizSysId
	 * @param srcTransId
	 * @param context
	 */
	public void verifyVAcctRechargeLog(String bizSysId, String srcTransId, Map<String, Object> context) {
		VAcctRechargeLog vAcctRechargeLog = vAcctRechargeLogService.getOne(Wrappers.<VAcctRechargeLog>lambdaQuery()
				.eq(VAcctRechargeLog::getBizSysId, bizSysId)
				.eq(VAcctRechargeLog::getSrcTransId, srcTransId));
		if(null == vAcctRechargeLog){
			return;
		}
		// 缓存
		context.put("vAcctRechargeLog", vAcctRechargeLog);
	}

	/**
	 * 校验是否已经完成担保确认
	 * @param reqDto
	 * @param context
	 */
	public void verifyIsConfirm(GuaranteeConfirmIssueReqDto reqDto, Map<String, Object> context) {
		// 校验担保确认流水
		VGuaranteeConfirmLog vGuaranteeConfirmLog = vGuaranteeConfirmLogService.getOne(
				Wrappers.<VGuaranteeConfirmLog>lambdaQuery()
						.eq(VGuaranteeConfirmLog::getReqConfirmId, reqDto.getReqConfirmId()));
		if(null != vGuaranteeConfirmLog){
			throw new AccountException(AcctBusinessError.REQID_IS_REPEAT);
		}

//		if(StringUtils.equals(vGuaranteeConfirmLog.getStatus(), AcctStatusEnum.SUCCESS.getCode())){
//			throw new AccountException(AcctBusinessError.GUARANTEE_CONFIRM_ALREADY_SUCCESS);
//		}
		context.put("vGuaranteeConfirmLog", vGuaranteeConfirmLog);

	}
}
