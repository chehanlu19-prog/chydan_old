package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.core.date.DateTime;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.token.dto.TokenCreateResult;
import com.sunyard.woopay.common.security.token.dto.TokenInfo;
import com.sunyard.woopay.common.security.token.dto.TokenUserInfo;
import com.sunyard.woopay.common.security.token.service.Impl.TokenServiceImpl;
import com.sunyard.woopay.exchange.dto.GeneralOrderReqDto;
import com.sunyard.woopay.exchange.dto.PayOrderRespDto;
import com.sunyard.woopay.exchange.dto.SceneInfoDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.redis.service.Impl.RedisServiceImpl;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.entity.BizSysInfo;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayLog;
import com.sunyard.woopay.service.order.po.OrdLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * @Description 普通支付再次唤醒订单服务
 * @Author : diao.w
 * @Date : 2021/1/22 15:30
 * @Version : 1.0
 */
@Slf4j
@Service("wakeGeneralOrderService")
public class WakeGeneralOrderServiceImpl extends AbstractCommonReqService<GeneralOrderReqDto> {


	@Autowired
	private WoopayOrderFeign orderServiceFeign;

	@Autowired
	private TokenServiceImpl tokenService;

	@Autowired
	private RedisServiceImpl redisService;

	@Autowired
	private TxnBaseFeign txnBaseFeign;

	@Value("${cashier.url}")
	private String cashierUrl_pre;

	@Value("${cashier.corpUrl}")
	private String corpCashierUrl;


	@Override
	public void bizValidate(ApiReqDto request, GeneralOrderReqDto reqContentDto, Map<String, Object> context) {
		//校验业务系统信息
		verifyBizSysId(request.getBizSysId(),reqContentDto,context);
		//验证请求订单号是否存在
		log.info("请求订单服务查询主订单信息：【系统编号：{},请求订单号：{}】" , request.getBizSysId(),reqContentDto.getReqOrdId());
		ResponseDto<OrdLog> responseDto = orderServiceFeign.findOneByReq(request.getBizSysId(),reqContentDto.getReqOrdId());
		if(responseDto == null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		log.info("收到订单服务返回的主订单信息【{}】：" , JSONObject.toJSON(responseDto));
		if (!responseDto.isSuccess()) {
			throw new OrderPayDealException(responseDto.getSubCode(),  responseDto.getSubMsg());
		}
		OrdLog ordLog = responseDto.getBizContent();
		if (null == ordLog) {//订单不存在
			throw new OrderPayDealException(OrderPayDealError.ORDER_LOG_NO_ERROR);
		}
		//更新订单场景信息(请求信息与原订单的场景信息不一致则更新场景信息)
		if(!(ordLog.getAppType().equals(reqContentDto.getSceneInfoDto().getAppType()) &&
				ordLog.getTerminalType().equals(reqContentDto.getSceneInfoDto().getTerminalType()))){
			ordLog = buildOrdLog(ordLog,reqContentDto.getSceneInfoDto());
			if(!updateOrdersSceneInfoDto(ordLog)){
				throw new OrderPayDealException(OrderPayDealError.ORDER_SCENE_INFO_UPDATE_ERROR);
			}
		}
		//校验订单基本信息
		//1. 订单金额校验(校验主订单金额与请求订单金额是否一致)
		if (ordLog.getOrdAmt().compareTo(reqContentDto.getGeneralOrderInfoDto().getTotalAmt())!=0) {
			throw new OrderPayDealException(OrderPayDealError.DIF_ORDER_AMT_ERROR);
		}
		//2. 订单付款人用户号校验
		if(!ordLog.getBizUsrId().equals(reqContentDto.getPayerInfoDto().getPayerId())){
			throw new OrderPayDealException(OrderPayDealError.ORDER_PAY_USER_ERROR);
		}
		//3. 订单超时时间校验
		if(  ordLog.getPayEndTime().compareTo(DateUtils.getDateTime())<0){
			throw new OrderPayDealException(OrderPayDealError.ORDER_END_PAY_TIME_ERROR);
		}
		//4. 订单状态校验
        if(!(TradeStatusEnum.INIT.getCode().equals(ordLog.getTxnStatus()) || TradeStatusEnum.WAIT.getCode().equals(ordLog.getTxnStatus()))){
			throw new OrderPayDealException(OrderPayDealError.ORDER_LOG_TXN_STATUS_ERROR);
		}
		//5. 校验超时时间与请求超时时间是否一致
		if(!ordLog.getOverTime().equals(reqContentDto.getOverTime())){
			throw new OrderPayDealException(OrderPayDealError.ORD_DIF_OVERTIME_ERROR);
		}

        //将订单创建时间暂存到context中;
		context.put("createTime",DateUtils.toDateTimeStr( ordLog.getCrtTime()));
		context.put("ordLog",ordLog);
	}

	private Boolean updateOrdersSceneInfoDto(OrdLog ordLog) {
		ResponseDto responseDto = orderServiceFeign.updateOrder(ordLog);
		if(responseDto == null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		Boolean result = (Boolean) responseDto.getBizContent();
		return result;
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
	 * 业务系统校验
	 * @param bizSysId
	 */
	private void verifyBizSysId(String bizSysId,GeneralOrderReqDto reqContentDto,Map<String, Object> context) {
		R result = txnBaseFeign.searchBizSysInfo(bizSysId);
		if(result.getData() == null){
			throw new OrderPayDealException(OrderPayDealError.BIZSYSID_NO_ERROR);
		}
		BizSysInfo bizSysInfo = JSONUtil.toBean(JSONUtil.parseObj(result.getData()), BizSysInfo.class);
		String bizSysType = bizSysInfo.getType();
		context.put("bizSysType",bizSysType);
		if(!SysStatusEnum.NORMAL.getCode().equals(bizSysInfo.getStatus())){
			throw new OrderPayDealException(OrderPayDealError.BIZSYSID_STATUS_ERROR);
		}
	}


	@Override
	public ApiRespDto doBiz(ApiReqDto request, GeneralOrderReqDto reqContentDto, Map<String, Object> context) {
		log.info("普通支付订单唤醒业务正在处理==============================================");
		OrdLog ordLog = (OrdLog) context.get("ordLog");
		//通过主订单查询并封装订单包（主订单，商户订单，商户线上订单）
		//调用订单服务更新订单信息
		ResponseDto<PayOrderRespDto> response = wakeAndUpdateOrder(reqContentDto,ordLog);
		if(!response.isSuccess()){
			return ApiRespDto.fail(response);
		}
		TokenUserInfo tokenUserInfo = createTokenUserInfo(request,reqContentDto,context);
		TokenCreateResult result = tokenService.sign(tokenUserInfo);
		String token = "";
		String bizSysId = request.getBizSysId();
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
		String terminalType = reqContentDto.getSceneInfoDto().getTerminalType();
		//返回成功拼装token
		String bizSysType = (String) context.get("bizSysType");
		String cashierUrl = "";
		if(BizSysTypeEnum.SupplyChain.getCode().equals(bizSysType)){
			//供应链企业B2B支付
			cashierUrl = corpCashierUrl+"/pages/pay/pc/corpCashier";
		}else{
			cashierUrl = pageUrl(terminalType);
		}
		String url = cashierUrl + "?id="+token+"&a="+bizSysId+"&b="+reqOrdId;
		PayOrderRespDto payOrderRespDto = response.getBizContent( );
		payOrderRespDto.setCashierUrl( url );
		response.setBizContent( payOrderRespDto );
		return ApiRespDto.success( response );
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

	private TokenUserInfo createTokenUserInfo(ApiReqDto request,GeneralOrderReqDto reqContentDto,Map<String, Object> context) {
		TokenUserInfo tokenUserInfo = new TokenUserInfo();
		tokenUserInfo.setBizSysId(request.getBizSysId());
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
	 * 唤醒订单(普通支付查询各订单是否存在，无需更新)
	 *
	 * @param
	 * @return
	 */
	private ResponseDto<PayOrderRespDto> wakeAndUpdateOrder(GeneralOrderReqDto reqContentDto,OrdLog ordLog) {
		PayOrderRespDto payOrderRespDto = new PayOrderRespDto();
		//根据主订单号查询商户订单(普通支付订单只有有一条流水)
		log.debug("请求订单服务查询商户订单信息：【系统编号：{},支付订单号：{}】" , ordLog.getBizSysId(),ordLog.getPayOrdId());
        MchOrdLog mchOrdLog = orderServiceFeign.findMchOrdById(ordLog.getBizSysId(),ordLog.getPayOrdId()).getBizContent().get(0);
        if(mchOrdLog == null){
			throw new OrderPayDealException(OrderPayDealError.MCH_ORDER_NO_ERROR);
		}
		log.debug("收到订单服务返回的商户订单信息【{}】：" , JSONObject.toJSON(mchOrdLog));
		//检验商户订单基本信息与请求参数一致性
		validateMchOrdAndReq(mchOrdLog,reqContentDto,ordLog);
        //根据商户订单查询商户线上支付流水
//		MchOrdOnlinePayLog mchOrdOnlinePayLog = orderServiceFeign.findMchOnlineById(mchOrdLog.getBizSysId(),mchOrdLog.getMchOrdId(),mchOrdLog.getMerchantId()).getBizContent();
//		//更新主订单
//		ordLog = updateOrdLog(ordLog);
//		//更新商户订单
//		mchOrdLog = updateMchOrdLog(mchOrdLog);
//		//更新商户线上支付流水
//		mchOrdOnlinePayLog = updateMchOrdOnlinePayLog(mchOrdOnlinePayLog);
		//拼装返回结果
		payOrderRespDto.setPayOrdId(ordLog.getPayOrdId());
		payOrderRespDto.setReqOrdId(reqContentDto.getReqOrdId());
		return ResponseDto.successResp(payOrderRespDto);
	}

	private void validateMchOrdAndReq(MchOrdLog mchOrdLog, GeneralOrderReqDto reqContentDto,OrdLog ordLog) {
		//收款方用户号校验
		if(!StringUtils.equals(mchOrdLog.getMerchantId(),reqContentDto.getGeneralOrderInfoDto().getSellerId())){
			throw new OrderPayDealException(OrderPayDealError.ORD_DIF_MERCHANTID_ERROR);
		}
		//商户请求订单号校验
		if(!StringUtils.equals(mchOrdLog.getMchOrdId(),reqContentDto.getGeneralOrderInfoDto().getMchOrdId())){
			throw new OrderPayDealException(OrderPayDealError.ORD_DIF_MCHORDID_ERROR);
		}
		//订单标题校验
		if(!StringUtils.equals(ordLog.getSubject(),reqContentDto.getGeneralOrderInfoDto().getSubject())){
			throw new OrderPayDealException(OrderPayDealError.ORD_DIF_SUBJECT_ERROR);
		}
		//商户单金额校验
		if (mchOrdLog.getOrdAmt().compareTo(reqContentDto.getGeneralOrderInfoDto().getTotalAmt())!=0) {
			throw new OrderPayDealException(OrderPayDealError.DIF_ORDER_AMT_ERROR);
		}
	}


	/**
	 * 封装主订单流水
	 * @param bizSysId
	 * @param reqContentDto
	 * @param payEndTime
	 * @return
	 */
	private OrdLog getOrdLog( String bizSysId , GeneralOrderReqDto reqContentDto ,String payEndTime) {
		OrdLog ordLog = new OrdLog( );
//		ordLog.setId(  );//主键id
		ordLog.setBizSysId( bizSysId );//系统编号
		ordLog.setBizUsrId( reqContentDto.getPayerInfoDto( ).getPayerId( ) );//付款方用户号
//		ordLog.setPayOrdId(  );//支付订单号
		ordLog.setReqOrdId( reqContentDto.getReqOrdId( ) );//请求订单号
		ordLog.setBizType( reqContentDto.getSceneInfoDto( ).getBizType( ) );//业务类型
		ordLog.setOrdType(OrderTypeEnum.GENERAL.getCode());//支付类型: A - 合单支付 B - 普通支付
		ordLog.setTerminalType( reqContentDto.getSceneInfoDto( ).getTerminalType( ) );//终端类型
		ordLog.setTerminalIp( reqContentDto.getSceneInfoDto( ).getTerninalIp( ) );//终端 Ip
		ordLog.setAppType( reqContentDto.getSceneInfoDto( ).getAppType( ) );//应用类型
//		ordLog.setOrdSource();//订单来源
		ordLog.setSubject( reqContentDto.getGeneralOrderInfoDto( ).getSubject( ) );//订单标题
		ordLog.setOrdAmt( reqContentDto.getGeneralOrderInfoDto( ).getTotalAmt( ) );//订单总金额
//		ordLog.setSysPayAmt();//系统支付金额
//		ordLog.setSysDiscountAmt();//系统优惠金额
//		ordLog.setChannelPayAmt();//通道支付金额
//		ordLog.setChannelDiscountAmt();//通道优惠金额
//		ordLog.setFeeAmt();//订单手续费
		ordLog.setTxnDate( DateUtils.getDate( ) );//请求日期
		ordLog.setTxnTime( DateUtils.getTime( ) );//请求时间
		ordLog.setReturnUrl( reqContentDto.getReturnUrl( ) );//返回地址
		ordLog.setNotifyUrl( reqContentDto.getNotifyUrl( ) );//通知地址
//		ordLog.setQuitUrl();//中断地址
		ordLog.setOverTime( reqContentDto.getOverTime( ) );//超时时间
		ordLog.setPayEndTime(payEndTime);//支付截至时间 :当前时间+超时时间
		ordLog.setTxnStatus( TradeStatusEnum.INIT.getCode() );//交易状态:I – 初始 W - 等待支付 S – 成功 F – 失败 C- 关闭 X – 撤销
		ordLog.setRefCnt(0);//已退款次数
		ordLog.setRefAmt( BigDecimal.ZERO);//已退款金额
//		ordLog.setChkStatus();//对账状态
//		ordLog.setChkDate();//对账日期
		ordLog.setAcctStatus(AcctStatusEnum.INIT.getCode());//虚拟记账状态 I – 未对账 S – 已对账
//		ordLog.setAcctDate();//记账日期
//		ordLog.setGateBankId();//网关银行
		ordLog.setRemark( reqContentDto.getGeneralOrderInfoDto( ).getRemark( ) );//备注
		String crtDate = DateUtils.getDate();
		String [] crtDateList = {crtDate};
		ordLog.setCrtDate( crtDateList);//创建日期
		DateTime dateTime = new DateTime();
		ordLog.setCrtTime( dateTime );//创建时间
		ordLog.setUpdTime(dateTime);//修改时间
		return ordLog;
	}


	private MchOrdLog getMchOrdLog(String bizSysId , GeneralOrderReqDto generalOrderReqDto ,String payEndTime ) {
		MchOrdLog mchOrdLog = new MchOrdLog( );
//		mchOrdLog.setId(  );//主键
		mchOrdLog.setBizSysId( bizSysId );//业务系统
		mchOrdLog.setBizUsrId( generalOrderReqDto.getPayerInfoDto( ).getPayerId( ) );//付款方用户号
//		mchOrdLog.setOrdId(  );//主单流水号
		mchOrdLog.setOrdAmt( generalOrderReqDto.getGeneralOrderInfoDto( ).getTotalAmt( ) );//订单金额
//		mchOrdLog.setFeeAmt();//手续费
		mchOrdLog.setTxnDate( DateUtils.getDate( ) );//请求日期
		mchOrdLog.setTxnTime( DateUtils.getTime( ) );//请求时间
		mchOrdLog.setPayEndTime( payEndTime );//支付截至时间
		mchOrdLog.setTxnStatus( TradeStatusEnum.INIT.getCode() );//交易状态:I – 初始 W - 等待支付 S – 成功 F – 失败 C- 关闭 X – 撤销
		mchOrdLog.setChkStatus( AcctStatusEnum.INIT.getCode() );//虚拟记账状态 I – 未对账 S – 已对账
//		mchOrdLog.setChkDate();//对账日期
//		mchOrdLog.setGateBankId();//网关银行
//		mchOrdLog.setGateChnId();//网关渠道
//		mchOrdLog.setChnCost();//渠道成本
//		mchOrdLog.setRefCnt();//已退款次数
//		mchOrdLog.setRefAmt();//已退款金额
		mchOrdLog.setSettlePayAcct( generalOrderReqDto.getPayerInfoDto().getPayerId() );//付款账户
		mchOrdLog.setSettleRecvAcct( generalOrderReqDto.getGeneralOrderInfoDto().getSellerId() );//收款账户
//		mchOrdLog.setSettleStatus();//结算状态
		mchOrdLog.setAcctStatus(AcctStatusEnum.INIT.getCode());//记账状态
//		mchOrdLog.setRemark();//备注
//		mchOrdLog.setRespCode();//返回码
//		mchOrdLog.setRespMsg();//返回描述
		mchOrdLog.setCrtDate( DateUtils.getDate( ) );//创建日期
		mchOrdLog.setCrtTime( new Date( ) );//创建时间
//		mchOrdLog.setUpdTime();//修改时间
		return mchOrdLog;
	}

	private MchOrdOnlinePayLog getMchOrdOnlinePayLog(String bizSysId , GeneralOrderReqDto generalOrderReqDto ) {
		MchOrdOnlinePayLog mchOrdOnlinePayLog = new MchOrdOnlinePayLog( );
//		mchOrdOnlinePayLog.setId();//主键id
		mchOrdOnlinePayLog.setBizSysId(bizSysId);//业务系统
		mchOrdOnlinePayLog.setBizUsrId( generalOrderReqDto.getPayerInfoDto( ).getPayerId( ) );//付款方用户号
//		mchOrdOnlinePayLog.setMchOrdId(  );//商户流水号
		mchOrdOnlinePayLog.setOrdAmt( generalOrderReqDto.getGeneralOrderInfoDto( ).getTotalAmt( ) );//订单金额
//		mchOrdOnlinePayLog.setFeeAmt();//商户手续费
		mchOrdOnlinePayLog.setTxnStatus( "I" );//交易状态:I – 初始 W - 等待支付 S – 成功 F – 失败 C- 关闭 X – 撤销
		mchOrdOnlinePayLog.setChkStatus( "I" );//虚拟记账状态 I – 未对账 S – 已对账
//		mchOrdOnlinePayLog.setChkDate();//对账日期
//		mchOrdOnlinePayLog.setGateBankId();//网关银行
//		mchOrdOnlinePayLog.setGateChnId();//网关渠道
//		mchOrdOnlinePayLog.setChnCost();//渠道成本
//		mchOrdOnlinePayLog.setRefCnt();//已退款次数
//		mchOrdOnlinePayLog.setRefAmt();//已退款金额
//		mchOrdOnlinePayLog.setRemark();//备注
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

}
