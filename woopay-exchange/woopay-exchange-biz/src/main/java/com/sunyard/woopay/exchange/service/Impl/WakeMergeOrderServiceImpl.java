package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.BizSysTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.SysStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.TerminalTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.TradeStatusEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.token.dto.TokenCreateResult;
import com.sunyard.woopay.common.security.token.dto.TokenInfo;
import com.sunyard.woopay.common.security.token.dto.TokenUserInfo;
import com.sunyard.woopay.common.security.token.service.Impl.TokenServiceImpl;
import com.sunyard.woopay.exchange.dto.MergeOrderReqDto;
import com.sunyard.woopay.exchange.dto.PayOrderRespDto;
import com.sunyard.woopay.exchange.dto.SceneInfoDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.redis.service.Impl.RedisServiceImpl;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.entity.BizSysInfo;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.OrdLog;
import com.sunyard.woopay.service.report.feign.WoopayRouteFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @Description 合单支付重新下单
 * @Author : daoq.c
 * @Date : 2021/1/29 10:30
 * @Version : 1.0
 */
@Slf4j
@Service("wakeMergeOrderService")
public class WakeMergeOrderServiceImpl extends AbstractCommonReqService<MergeOrderReqDto> {


	@Autowired
	private WoopayOrderFeign orderServiceFeign;

	@Autowired
	private TxnBaseFeign txnBaseFeign;

	@Autowired
	private TokenServiceImpl tokenService;

	@Autowired
	private RedisServiceImpl redisService;

	@Autowired
	private WoopayRouteFeign routeServiceFeign;

	@Value("${cashier.url}")
	private String cashierUrl_pre;

	@Override
    public void bizValidate(ApiReqDto request, MergeOrderReqDto reqContentDto, Map<String, Object> context) {
		//1.校验业务系统信息
		verifyBizSysId(request.getSourceId());
		//2.验证请求订单号是否存在并核实订单基本信息
		validateOrdIsexist(request,reqContentDto,context);
		//3.校验订单网关业务权限
		verifyBizSysMchGateConfAuth(request.getSourceId(),reqContentDto.getSceneInfoDto().getBizType(), reqContentDto.getSceneInfoDto().getAppType(), context);
    }

	/**
	 * 业务系统校验
	 * @param bizSysId
	 */
	private void verifyBizSysId(String bizSysId) {
		R result = txnBaseFeign.searchBizSysInfo(bizSysId);
		if(result.getData() == null){
			throw new OrderPayDealException(OrderPayDealError.BIZSYSID_NO_ERROR);
		}
		BizSysInfo bizSysInfo = JSONUtil.toBean(JSONUtil.parseObj(result.getData()), BizSysInfo.class);
		if(!SysStatusEnum.NORMAL.getCode().equals(bizSysInfo.getStatus())){
			throw new OrderPayDealException(OrderPayDealError.BIZSYSID_STATUS_ERROR);
		}
		if(BizSysTypeEnum.DirectLink.getCode().equals(bizSysInfo.getType())){
			throw new OrderPayDealException(OrderPayDealError.DIRECTLINK_BIZSYSID_TYPE_ERROR);
		}else if(BizSysTypeEnum.SupplyChain.getCode().equals(bizSysInfo.getType())){
			throw new OrderPayDealException(OrderPayDealError.SUPPLYCHAIN_BIZSYSID_TYPE_ERROR);
		}
	}

	private void validateOrdIsexist(ApiReqDto request, MergeOrderReqDto reqContentDto,Map<String, Object> context) {
    	//1.查询主订单信息
		log.debug("请求订单服务查询主订单信息：【系统编号：{},请求订单号：{}】" , request.getSourceId(),reqContentDto.getReqOrdId());
		ResponseDto<OrdLog> responseDto = orderServiceFeign.findOneByReq(request.getSourceId(), reqContentDto.getReqOrdId());
		if(responseDto == null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		log.debug("收到订单服务返回的主订单信息【{}】：" , JSONObject.toJSON(responseDto));
		if (!responseDto.isSuccess()) {
			throw new OrderPayDealException(responseDto.getSubCode(),  responseDto.getSubMsg());
		}
		OrdLog ordLog = responseDto.getBizContent();
		if (null == ordLog) {//订单不存在
			throw new OrderPayDealException(OrderPayDealError.ORDER_LOG_NO_ERROR);
		}
		//2.校验主单是否在支付有效时间内
		if(DateUtils.getDateTime().compareTo(ordLog.getPayEndTime())>=0){//订单已超时
			throw new OrderPayDealException(OrderPayDealError.ORDER_END_PAY_TIME_ERROR);
		}
		//3.校验订单状态(不为待支付和支付中状态不允许唤醒)
		if(!(TradeStatusEnum.INIT.getCode().equals(ordLog.getTxnStatus()) || TradeStatusEnum.WAIT.getCode().equals(ordLog.getTxnStatus()))){
			throw new OrderPayDealException(OrderPayDealError.ORDER_LOG_TXN_STATUS_ERROR);
		}
		//3.校验请求信息与订单信息一致性
		validateOrdLogParam(ordLog,reqContentDto);
		//4.判断是否需要更新订单场景信息
		if(!(ordLog.getAppType().equals(reqContentDto.getSceneInfoDto().getAppType()) &&
				ordLog.getTerminalType().equals(reqContentDto.getSceneInfoDto().getTerminalType()))){
			ordLog = buildOrdLog(ordLog,reqContentDto.getSceneInfoDto());
			if(!updateOrdersSceneInfoDto(ordLog)){
				throw new OrderPayDealException(OrderPayDealError.ORDER_SCENE_INFO_UPDATE_ERROR);
			}
		}

		//将订单创建时间暂存到context中;
		context.put("ordLog",ordLog);
		context.put("createTime",DateUtils.toDateTimeStr( ordLog.getCrtTime()));

	}

	/**
	 * 组装更新订单场景信息dto
	 * @param ordLog
	 * @param sceneInfoDto
	 * @return
	 */
	private OrdLog buildOrdLog(OrdLog ordLog, SceneInfoDto sceneInfoDto) {
		ordLog.setBizType(sceneInfoDto.getBizType());
		ordLog.setAppType(sceneInfoDto.getAppType());
		ordLog.setTerminalType(sceneInfoDto.getTerminalType());
		ordLog.setTerminalIp(sceneInfoDto.getTerninalIp());
		ordLog.setSettleType(sceneInfoDto.getSettleType());
		return ordLog;
	}

	/**
	 * 更新场景信息
	 * @param ordLog
	 * @return
	 */
	private boolean updateOrdersSceneInfoDto(OrdLog ordLog) {
		ResponseDto responseDto = orderServiceFeign.updateOrder(ordLog);
		if(responseDto == null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		Boolean result = (Boolean) responseDto.getBizContent();
		return result;
	}

	private void validateOrdLogParam(OrdLog ordLog, MergeOrderReqDto reqContentDto) {
    	if(reqContentDto.getOrderInfo().getTotalAmt().compareTo(ordLog.getOrdAmt())!=0){//请求金额与订单金额不一致
			throw new OrderPayDealException(OrderPayDealError.DIF_ORDER_AMT_ERROR);
		}
    	//获取商户订单数量
		List<MchOrdLog> mchOrdLogs = orderServiceFeign.findMchOrdById(ordLog.getBizSysId(),ordLog.getPayOrdId()).getBizContent();

		if(reqContentDto.getOrderInfo().getSubOrders().size()!=mchOrdLogs.size()){//校验商户订单数量是否一致
			throw new OrderPayDealException(OrderPayDealError.ORDER_SUB_DIFF_ERROR);
		}
    	if(!reqContentDto.getPayerInfoDto().getPayerId().equals(ordLog.getBizUsrId())){//支付用户不一致
			throw new OrderPayDealException(OrderPayDealError.ORDER_PAY_USER_ERROR);
		}
    	//支持订单场景信息变更并唤醒原订单
//    	if(!reqContentDto.getSceneInfoDto().getAppType().equals(ordLog.getAppType())){//应用类型不一致
//			throw new OrderPayDealException(OrderPayDealError.ORDER_APP_TYPE_ERROR);
//		}
//    	if(!reqContentDto.getSceneInfoDto().getBizType().equals(ordLog.getBizType())){//业务类型不一致
//			throw new OrderPayDealException(OrderPayDealError.ORDER_BIZ_TYPE_ERROR);
//		}

	}

	@Override
    public ApiRespDto doBiz(ApiReqDto request, MergeOrderReqDto reqContentDto, Map<String, Object> context) {
    	log.debug("合单支付订单唤醒业务正在处理==============================================");
    	OrdLog ordLog = (OrdLog) context.get("ordLog");
		//调用订单服务更新订单信息
		ResponseDto<PayOrderRespDto> response = wakeAndUpdateOrder(request,reqContentDto,ordLog);
		if(!response.isSuccess()){
			//封装失败结果
			return ApiRespDto.fail(response);
		}
		TokenUserInfo tokenUserInfo = createTokenUserInfo(request,reqContentDto,context);
		TokenCreateResult result = tokenService.sign(tokenUserInfo);
		String token = "";
		String bizSysId = request.getSourceId();
		String reqOrdId = reqContentDto.getReqOrdId();
		//获取token
		token = result.getToken();
		//组装存放tokenInfo信息，以便存放到redis中
		TokenInfo tokenInfo = createTokenInfo(result,tokenUserInfo);
		//将token存放到redis中
		String tokenKey = bizSysId+"|"+reqOrdId;
		//先删除原订单token信息
		if(redisService.delete(tokenKey)){
			redisService.set(tokenKey, tokenInfo, tokenInfo.getActiveTime());
		}
		//返回成功拼装token
		String terminalType = reqContentDto.getSceneInfoDto().getTerminalType();
		String cashierUrl = pageUrl(terminalType);
		String url = cashierUrl + "?id="+token+"&a="+bizSysId+"&b="+reqOrdId;
		PayOrderRespDto payOrderRespDto = response.getBizContent( );
		payOrderRespDto.setCashierUrl( url );
		response.setBizContent( payOrderRespDto );
		return ApiRespDto.success( response );
    }

	private TokenUserInfo createTokenUserInfo(ApiReqDto request, MergeOrderReqDto reqContentDto, Map<String, Object> context) {
		TokenUserInfo tokenUserInfo = new TokenUserInfo();
		tokenUserInfo.setBizSysId(request.getSourceId());
		tokenUserInfo.setUserId(reqContentDto.getPayerInfoDto().getPayerId());
		tokenUserInfo.setDeviceIp(reqContentDto.getSceneInfoDto().getTerninalIp());
		tokenUserInfo.setCreateTime(context.get("createTime").toString());
		tokenUserInfo.setActiveTime(Integer.parseInt(reqContentDto.getOverTime()));
		tokenUserInfo.setOrdLogId(reqContentDto.getReqOrdId());
		tokenUserInfo.setAppType(reqContentDto.getSceneInfoDto().getAppType());
		tokenUserInfo.setTerminalType(reqContentDto.getSceneInfoDto().getTerminalType());
		return tokenUserInfo;
	}

	private TokenInfo createTokenInfo(TokenCreateResult result ,TokenUserInfo tokenUserInfo) {
		TokenInfo tokenInfo = new TokenInfo();
		tokenInfo.setActiveTime(tokenUserInfo.getActiveTime());
		tokenInfo.setExpireTime(result.getTokenInfo().getExpireTime());
		tokenInfo.setBizSysId(tokenUserInfo.getBizSysId());
		tokenInfo.setCreateTime(tokenUserInfo.getCreateTime());
		tokenInfo.setOrdLogId(tokenUserInfo.getOrdLogId());
		tokenInfo.setUserId(tokenUserInfo.getUserId());
		tokenInfo.setToken(result.getToken());
		return tokenInfo;
	}

	/**
	 * 组装收银台url
	 * @param terminalType
	 * @return
	 */
	private String pageUrl(String terminalType) {
		String url_suffix = "";
		switch (TerminalTypeEnum.get(terminalType)){
			case PC:
				url_suffix = "/#/pages/pay/pc/cashier";
				break;
			case MB :
				url_suffix = "/#/pages/pay/app/cashier";
				break;
			case IPAD:
				url_suffix = "/#/pages/pay/ipad/cashier";
				break;
			default :
				break;
		}
		return cashierUrl_pre+url_suffix;
	}

	private ResponseDto<PayOrderRespDto> wakeAndUpdateOrder(ApiReqDto request,MergeOrderReqDto reqContentDto,OrdLog ordLog) {
		PayOrderRespDto payOrderRespDto = new PayOrderRespDto();
		//根据主订单号查询商户订单(然后校验商户订单数组与请求参数一致性)
//		List<MchOrdLog> mchOrdLogs = orderServiceFeign.findMchOrdById(ordLog.getBizSysId(),ordLog.getPayOrdId()).getBizContent();



//		//根据商户订单查询商户线上支付流水
//		List<MchOrdOnlinePayLog> mchOrdOnlinePayLogs = new ArrayList<>();
//		MchOrdOnlinePayLog mchOrdOnlinePayLog = new MchOrdOnlinePayLog();
//		for(MchOrdLog mchOrdLog : mchOrdLogs){
//			mchOrdOnlinePayLog = orderServiceFeign.findMchOnlineById(mchOrdLog.getBizSysId(),mchOrdLog.getMchOrdId(),mchOrdLog.getMerchantId()).getBizContent();
//			mchOrdOnlinePayLogs.add(mchOrdOnlinePayLog);
//		}
//		//更新主订单
//		ordLog = updateOrdLog(ordLog);
//		//更新商户订单
//		mchOrdLog = updateMchOrdLog(mchOrdLog);
//		//更新商户线上支付流水
//		mchOrdOnlinePayLog = updateMchOrdOnlinePayLog(mchOrdOnlinePayLog);
		//拼装返回结果
		payOrderRespDto.setPayOrdId(ordLog.getId());
		payOrderRespDto.setReqOrdId(reqContentDto.getReqOrdId());
		return ResponseDto.successResp(payOrderRespDto);
	}

	/**
	 * 查询业务系统支付方式权限
	 * @param bizSysId
	 * @param appType
	 * @param context
	 */
	private void verifyBizSysMchGateConfAuth(String bizSysId, String bizType,String appType, Map<String, Object> context) {
		log.info("请求路由服务查询系统支付权限信息：【系统编号：{},业务类型：{},应用类型：{}】" , bizSysId, bizType, appType);
		ResponseDto<List<Map<String,String>>> responseDto = routeServiceFeign.findAllPayAuth(bizSysId, bizType, appType);
		log.info("收到路由服务返回的系统支付权限信息：【{}】：" , JSONObject.toJSON(responseDto));
		if(! responseDto.isSuccess()){
			// 查找异常
			throw new OrderPayDealException(OrderPayDealError.PAY_AUTH_QUERY_ERROR);
		}
		List<Map<String,String>> bizSysMchGateConfDtos = responseDto.getBizContent();
		if(bizSysMchGateConfDtos.size()<=0){
			//不存在支付方式权限
			throw new OrderPayDealException(OrderPayDealError.PAY_AUTH_QUERY_NO_ERROR);
		}
		context.put("bizSysMchGateConfs", bizSysMchGateConfDtos);
	}
}
