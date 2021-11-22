package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.security.token.dto.TokenCreateResult;
import com.sunyard.woopay.common.security.token.dto.TokenInfo;
import com.sunyard.woopay.common.security.token.dto.TokenUserInfo;
import com.sunyard.woopay.common.security.token.service.TokenService;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.entity.VUsrInfo;
import com.sunyard.woopay.exchange.dto.MergeOrderReqDto;
import com.sunyard.woopay.exchange.dto.SubOrderInfoDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import com.sunyard.woopay.exchange.redis.service.Impl.RedisServiceImpl;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.entity.BizSysInfo;
import com.sunyard.woopay.service.order.dto.*;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.po.OrdLog;
import com.sunyard.woopay.service.report.feign.WoopayRouteFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @Description 合单支付，首次下单
 * @Author : daoq.c
 * @Date : 2021/1/29 10:30
 * @Version : 1.0
 */
@Slf4j
@Service("mergeCreateOrderService")
public class MergeCreateOrderServiceImpl extends AbstractCommonReqService<MergeOrderReqDto> {

    @Autowired
    private WoopayOrderFeign orderServiceFeign;

    @Autowired
    private WoopayRouteFeign routeServiceFeign;

    @Autowired
	private TxnBaseFeign txnBaseFeign;

	@Autowired
	private TokenService tokenService;

	@Autowired
	private RedisServiceImpl redisService;

	@Autowired
	private IntoFeign intoFeign;

	@Value("${cashier.url}")
	private String cashierUrl_pre;


	@Override
    public void bizValidate(ApiReqDto request, MergeOrderReqDto reqContentDto, Map<String, Object> context) {
		//校验业务系统信息
		verifyBizSysId(request.getSourceId());
        // 校验订单业务
        verifyOrderLog(request.getSourceId(), reqContentDto.getReqOrdId());
        // 校验业务系统支付方式权限
        verifyBizSysMchGateConfAuth(request.getSourceId(),reqContentDto.getSceneInfoDto().getBizType(), reqContentDto.getSceneInfoDto().getAppType(), context);
        // 校验个人用户进件结果
		validateUserAuth(reqContentDto);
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

	/**
	 * 校验用户号进件状态
	 * @param reqContentDto
	 */
	private void validateUserAuth(MergeOrderReqDto reqContentDto) {
		//1. 校验付款方用户信息
//		validateUserInfo(reqContentDto.getPayerInfoDto().getPayerId(), BizUserTypeEnum.PERSON.getCode());
		//2. 校验二级商户用户信息
		Set<String> merchantIdSet = new HashSet<>();
		for(SubOrderInfoDto subOrderInfoDto:reqContentDto.getOrderInfo().getSubOrders()){
			merchantIdSet.add(subOrderInfoDto.getSellerId());
			validateUserInfo(subOrderInfoDto.getSellerId(), BizUserTypeEnum.MERCHANT.getCode());
		}
		//验证子单中收款方用户号是否重复
		if(reqContentDto.getOrderInfo().getSubOrders().size() != merchantIdSet.size()){
			throw new OrderPayDealException(OrderPayDealError.MERCHANT_ID_REPEAT_ERROR);
		}

	}

	/**
	 * 校验用户号进件状态
	 * @param userId
	 * @param userType
	 */
	private void validateUserInfo(String userId, String userType) {
		ResponseDto<VUsrInfo> vUsrInfoResponseDto =intoFeign.queryUserInfo(userId,userType);
		if(vUsrInfoResponseDto == null){
			throw new OrderPayDealException(OrderPayDealError.INTO_SERVICE_ERROR);
		}
		if(!vUsrInfoResponseDto.isSuccess()){
			throw new OrderPayDealException(vUsrInfoResponseDto.getSubCode(),vUsrInfoResponseDto.getSubMsg());
		}
		if(!UserApplyEnum.APPLY_SUCCESS.getCode().equals(vUsrInfoResponseDto.getBizContent().getApplyFlag())){
			throw new OrderPayDealException("40001047","用户号为{"+userId+"}，用户类型为{"+userType+"}的进件结果状态异常！,当前状态为：{"+vUsrInfoResponseDto.getBizContent().getApplyFlag()+"}");
		}
	}


    @Override
    public ApiRespDto doBiz(ApiReqDto request, MergeOrderReqDto reqContentDto, Map<String, Object> context) {
		log.info("合单支付订单创建业务正在处理==============================================");
        // 组装订单数据
        MergeOrderContentDto mergeOrderContent = buildMergeOrderContent(request, reqContentDto);
        log.info("合单支付，首次创建下单，请求参数：{}", JSON.toJSON(mergeOrderContent));
        // 统一下单入库处理
        ResponseDto<PayOrderRespDto> responseDto = orderServiceFeign.createMergeOrder(mergeOrderContent);
        if(responseDto == null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
        log.info("合单支付，首次创建下单，响应参数：【{}】", JSON.toJSON(responseDto));
        // 通过下单同步返回状态，作返回响应处理
        if(! responseDto.isSuccess()){
			throw new OrderPayDealException(responseDto.getSubCode(),responseDto.getSubMsg());
        }
		String token = "";
		String bizSysId = request.getSourceId();
		String reqOrdId = reqContentDto.getReqOrdId();
		TokenUserInfo tokenUserInfo = createTokenUserInfo(request,reqContentDto,mergeOrderContent.getOrdLogDto());
		TokenCreateResult result = tokenService.sign(tokenUserInfo);
		if(!result.isResult()){
			log.error("token生成异常！");
			throw new OrderPayDealException(OrderPayDealError.CREATE_TOKEN_ERROR);
		}
		String terminalType = reqContentDto.getSceneInfoDto().getTerminalType();
		String cashierUrl = pageUrl(terminalType);
		//获取token
		token = result.getToken();
		//组装存放tokenInfo信息，以便存放到redis中
		TokenInfo tokenInfo = createTokenInfo(result,tokenUserInfo);
		//将token存放到redis中
		String tokenKey = bizSysId+"|"+reqOrdId;
		redisService.set(tokenKey, tokenInfo, tokenInfo.getActiveTime());
		//返回成功拼装token
		String url = cashierUrl + "?id=" + token + "&a=" + bizSysId + "&b=" + reqOrdId;
		PayOrderRespDto payOrderRespDto = responseDto.getBizContent();
		payOrderRespDto.setCashierUrl(url);
		responseDto.setBizContent(payOrderRespDto);
		return ApiRespDto.success(responseDto);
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

	private TokenUserInfo createTokenUserInfo(ApiReqDto request, MergeOrderReqDto reqContentDto, OrdLogDto ordLog) {
		TokenUserInfo tokenUserInfo = new TokenUserInfo();
		tokenUserInfo.setBizSysId(request.getSourceId());
		tokenUserInfo.setUserId(ordLog.getBizUsrId());
		tokenUserInfo.setDeviceIp(ordLog.getTerminalIp());
		tokenUserInfo.setCreateTime(DateUtils.format(new Date(), DateUtils.STYLE_YYYYMMDDHHMMSS_24));
		tokenUserInfo.setActiveTime(Integer.parseInt(ordLog.getOverTime()));
		tokenUserInfo.setOrdLogId(ordLog.getReqOrdId());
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
     * 组装订单信息
     * @param request
     * @param reqContentDto
     * @return
     */
    private MergeOrderContentDto buildMergeOrderContent(ApiReqDto request, MergeOrderReqDto reqContentDto) {

        List<MchOrdLogDto> mchOrdLogDtos = new ArrayList<>();
        List<MchOrdOnlinePayLogDto> mchOrdOnlinePayLogDtos = new ArrayList<>();

        // 组装主单交易流水
        OrdLogDto ordLogDto = buildOrdLog(request, reqContentDto);
        // 取出商户子单数据处理
        List<SubOrderInfoDto> subOrderInfoDtos = reqContentDto.getOrderInfo().getSubOrders();

        // 处理子单数据
		//统计子单合计金额
		BigDecimal subTransAmt = BigDecimal.ZERO;
        for(SubOrderInfoDto subOrderInfoDto : subOrderInfoDtos){
            // 商户订单流水
            MchOrdLogDto mchOrdLogDto = buildMchOrdLog(ordLogDto, subOrderInfoDto);
			subTransAmt = subTransAmt.add(mchOrdLogDto.getOrdAmt());
            mchOrdLogDtos.add(mchOrdLogDto);
            // 商户线上支付流水
            MchOrdOnlinePayLogDto mchOrdOnlinePayLogDto = buildMchOrdOnlinePayLog(ordLogDto, mchOrdLogDto);
            mchOrdOnlinePayLogDtos.add(mchOrdOnlinePayLogDto);
        }
        int flag = subTransAmt.compareTo(ordLogDto.getOrdAmt());
        if(flag!=0){//如果子单合计金额不等于主单交易金额
			throw new ParamValidateIllegalException(ParamValidateError.ORD_AMT_AND_MCH_ORD_AMT_ILL_ERROR);
		}
        // 封装返回
        return new MergeOrderContentDto(ordLogDto, mchOrdLogDtos, mchOrdOnlinePayLogDtos);
    }

    /**
     * 封装主订单流水
     * @param request
     * @param reqContentDto
     * @return
     */
    private OrdLogDto buildOrdLog(ApiReqDto request, MergeOrderReqDto reqContentDto) {
        OrdLogDto ordLog = new OrdLogDto();
//        ordLog.setId(StringUtils.createId());//主键id
        ordLog.setBizSysId(request.getSourceId());//系统编号
        ordLog.setBizUsrId(reqContentDto.getPayerInfoDto().getPayerId());//付款方用户号
//		ordLog.setPayOrdId();//支付订单号
        ordLog.setReqOrdId(reqContentDto.getReqOrdId());//请求订单号
        ordLog.setBizType(reqContentDto.getSceneInfoDto().getBizType());//业务类型
        ordLog.setOrdType(OrderTypeEnum.MERGE.getCode());//支付类型: A - 合单支付 B - 普通支付
		ordLog.setSettleType(reqContentDto.getSceneInfoDto().getSettleType());//结算类型
        ordLog.setTerminalType(reqContentDto.getSceneInfoDto().getTerminalType());//终端类型
        ordLog.setTerminalIp(reqContentDto.getSceneInfoDto().getTerninalIp());//终端 Ip
        ordLog.setAppType(reqContentDto.getSceneInfoDto().getAppType());//应用类型
        ordLog.setSubject(reqContentDto.getOrderInfo().getSubject());//订单标题
        ordLog.setOrdAmt(reqContentDto.getOrderInfo().getTotalAmt());//订单总金额
		ordLog.setSysPayAmt(BigDecimal.ZERO);//系统支付金额
		ordLog.setSysDiscountAmt(BigDecimal.ZERO);//系统优惠金额
		ordLog.setChannelPayAmt(BigDecimal.ZERO);//通道支付金额
		ordLog.setChannelDiscountAmt(BigDecimal.ZERO);//通道优惠金额
		String bizFeeType = reqContentDto.getBizFeeType();
		if(StringUtils.isEmpty(bizFeeType)){
			bizFeeType = ParamResolver.getStr("FEE_TYPE");
		}
		ordLog.setFeeType(bizFeeType);//系统费项
		ordLog.setFeeAmt(BigDecimal.ZERO);//订单手续费
        ordLog.setReqDate(request.getReqDate());//请求日期
        ordLog.setReqTime(request.getReqTime());//请求时间
        ordLog.setReturnUrl(reqContentDto.getReturnUrl());//返回地址
        ordLog.setNotifyUrl(reqContentDto.getNotifyUrl());//通知地址
		ordLog.setQuitUrl(reqContentDto.getQuitUrl());//中断地址
        ordLog.setOverTime(StringUtils.isEmpty(reqContentDto.getOverTime())?"30":reqContentDto.getOverTime());//超时时间
		String payEndTime = getPayEndTime(StringUtils.isEmpty(reqContentDto.getOverTime())?"30":reqContentDto.getOverTime());
		ordLog.setPayEndTime(payEndTime);//支付截至时间 :当前时间+超时时间
        ordLog.setTxnStatus(TradeStatusEnum.INIT.getCode());//交易状态:I – 初始 W - 等待支付 S – 成功 F – 失败 C- 关闭 X – 撤销
        ordLog.setRefundCnt(0);//已退款次数
        ordLog.setRefundAmt(BigDecimal.ZERO);//已退款金额
		ordLog.setChkStatus(AcctStatusEnum.INIT.getCode());//对账状态
        ordLog.setAcctStatus(AcctStatusEnum.INIT.getCode());//虚拟记账状态 I – 未对账 S – 已对账
		ordLog.setCrtTime(new Date());
		ordLog.setUpdTime(new Date());
		ordLog.setPlatName(reqContentDto.getPlatName());
        return ordLog;
    }

    /**
     * 商户订单流水
     * @param ordLogDto
     * @param subOrderInfoDto
     * @return
     */
    private MchOrdLogDto buildMchOrdLog(OrdLogDto ordLogDto, SubOrderInfoDto subOrderInfoDto) {
        MchOrdLogDto mchOrdLog = new MchOrdLogDto();
//        mchOrdLog.setId(StringUtils.createId());//主键
		mchOrdLog.setMchOrdId(subOrderInfoDto.getMchOrdId());//商户请求订单号
        mchOrdLog.setBizSysId(ordLogDto.getBizSysId());//业务系统
        mchOrdLog.setBizUsrId(ordLogDto.getBizUsrId());//付款方用户号
		mchOrdLog.setSellerId(subOrderInfoDto.getSellerId());//收款方用户号(商户号)
//        mchOrdLog.setMasterOrdId(ordLogDto.getId());//主单流水号
        mchOrdLog.setOrdAmt(subOrderInfoDto.getOrdAmt());//订单金额
		String mchFeeType = subOrderInfoDto.getMchFeeType();
		if(StringUtils.isEmpty(mchFeeType)){
			mchFeeType = ParamResolver.getStr("FEE_TYPE");
		}
		mchOrdLog.setFeeType(mchFeeType);//商户费项
		mchOrdLog.setFeeAmt(BigDecimal.ZERO);//手续费
        mchOrdLog.setReqDate(ordLogDto.getReqDate());//请求日期
        mchOrdLog.setReqTime(ordLogDto.getReqTime());//请求时间
        mchOrdLog.setPayEndTime(ordLogDto.getPayEndTime());//支付截至时间
        mchOrdLog.setTxnStatus(TradeStatusEnum.INIT.getCode());//交易状态:I – 初始 W - 等待支付 S – 成功 F – 失败 C- 关闭 X – 撤销
        mchOrdLog.setChkStatus(AcctStatusEnum.INIT.getCode());//对账状态 I – 未对账 S – 已对账
//		mchOrdLog.setGateBankId();//网关银行
//		mchOrdLog.setGateChnId();//网关渠道
		mchOrdLog.setChnCost(BigDecimal.ZERO);//渠道成本
		mchOrdLog.setRefCnt(0);//已退款次数
		mchOrdLog.setRefAmt(BigDecimal.ZERO);//已退款金额
//		mchOrdLog.setSettlePayAcct();//付款账户
//		mchOrdLog.setSettleRecvAcct()//收款账户;
		mchOrdLog.setSettleStatus(AcctStatusEnum.INIT.getCode());//结算状态
		mchOrdLog.setAcctStatus(AcctStatusEnum.INIT.getCode());//记账状态
		mchOrdLog.setRemark(subOrderInfoDto.getRemark());//备注
//		mchOrdLog.setRespCode();//返回码
//		mchOrdLog.setRespMsg();//返回信息
        mchOrdLog.setCrtDate(DateUtils.getDate());//创建日期
		mchOrdLog.setCrtTime(new Date());//创建时间
		mchOrdLog.setUpdTime(new Date());//修改时间
		mchOrdLog.setDescription(subOrderInfoDto.getDescription());
        return mchOrdLog;
    }

    /**
     * 组装商户线上支付流水表
     * @param ordLogDto
     * @param mchOrdLogDto
     * @return
     */
    private MchOrdOnlinePayLogDto buildMchOrdOnlinePayLog(OrdLogDto ordLogDto, MchOrdLogDto mchOrdLogDto) {
        MchOrdOnlinePayLogDto mchOrdOnlinePayLog = new MchOrdOnlinePayLogDto( );
//        mchOrdOnlinePayLog.setId(StringUtils.createId());//主键id
        mchOrdOnlinePayLog.setBizSysId(ordLogDto.getBizSysId());//业务系统
		mchOrdOnlinePayLog.setMerchantId(mchOrdLogDto.getSellerId());//商户号（收款方用户号）
        mchOrdOnlinePayLog.setBizUsrId(mchOrdLogDto.getBizUsrId());//付款方用户号
        mchOrdOnlinePayLog.setOrdAmt(mchOrdLogDto.getOrdAmt());//订单金额
		mchOrdOnlinePayLog.setFeeAmt(BigDecimal.ZERO);//商户手续费
        mchOrdOnlinePayLog.setTxnStatus(TradeStatusEnum.INIT.getCode());//交易状态:I – 初始 W - 等待支付 S – 成功 F – 失败 C- 关闭 X – 撤销
        mchOrdOnlinePayLog.setChkStatus(AcctStatusEnum.INIT.getCode());//虚拟记账状态 I – 未对账 S – 已对账
//		mchOrdOnlinePayLog.setGateBankId();//网关银行
//		mchOrdOnlinePayLog.setGateChnId();//网关渠道
		mchOrdOnlinePayLog.setChnCost(BigDecimal.ZERO);//渠道成本
		mchOrdOnlinePayLog.setRefCnt(0);//已退款次数
		mchOrdOnlinePayLog.setRefAmt(BigDecimal.ZERO);//已退款金额
		mchOrdOnlinePayLog.setRemark(mchOrdLogDto.getRemark());//备注
		mchOrdOnlinePayLog.setCrtDate(DateUtils.getDate());//创建日期
		mchOrdOnlinePayLog.setCrtTime(new Date());//创建时间
		mchOrdOnlinePayLog.setUpdTime(new Date());//修改时间
        return mchOrdOnlinePayLog;
    }

	/**
	 * 获取支付截至时间T
	 * @param overTime
	 * @return
	 */
	private String getPayEndTime(String overTime) {
		Date payEnd = new Date(System.currentTimeMillis()+1000L*Integer.parseInt(overTime)*60);
		SimpleDateFormat sdf = new SimpleDateFormat(DateUtils.STYLE_YYYYMMDDHHMMSS_24);
		return sdf.format(payEnd);
	}

    /**
     * 校验订单是否已完成下单
     * @param bizSysId
     * @param reqOrdId
     */
    private void verifyOrderLog(String bizSysId, String reqOrdId){
        // 校验订单是否已存在
		log.info("请求订单服务查询主订单信息：【系统编号：{},请求订单号：{}】：" , bizSysId, reqOrdId);
		ResponseDto<OrdLog> ordLogResponseDto = orderServiceFeign.findOneByReq(bizSysId, reqOrdId);
		if(ordLogResponseDto == null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		OrdLog ordLog = ordLogResponseDto.getBizContent();
		if ( null != ordLog ) {//订单号已存在
			log.info("收到订单服务返回的主订单信息【{}】：" , JSON.toJSON(ordLog));
			throw new OrderPayDealException(OrderPayDealError.REQ_ORDID_IS_REPEAT);
		}
    }

    /**
     * 查询业务系统支付方式权限
     * @param bizSysId
     * @param appType
     * @param context
     */
    private void verifyBizSysMchGateConfAuth(String bizSysId,String bizType, String appType, Map<String, Object> context) {
		log.info("查询业务系统支付方式权限请求参数：【系统编号：{},业务类型：{},应用类型：{}】" , bizSysId,bizType, appType);
		ResponseDto<List<Map<String,String>>> responseDto = routeServiceFeign.findAllPayAuth(bizSysId,bizType, appType);
		if(responseDto == null){
			throw new OrderPayDealException(OrderPayDealError.ROUTE_SERVICE_ERROR);
		}
		log.info("查询业务系统支付方式权限响应结果：【{}】" , JSON.toJSON(responseDto));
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
