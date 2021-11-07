package com.sunyard.woopay.service.order.manager;

import cn.hutool.core.date.DateTime;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.PayOrderBizException;
import com.sunyard.woopay.common.core.fee.FeeUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.order.dto.*;
import com.sunyard.woopay.service.order.po.*;
import com.sunyard.woopay.service.order.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 下单处理管理服务
 * @date 2021-03-04 16:21:41
 * @Version 1.0
 */
@Slf4j
@Service
public class OrderManager {

	private final OrdLogService ordLogService;

	private final MchOrdLogService mchOrdLogService;

	private final MchOrdOnlinePayLogService mchOrdOnlinePayLogService;

	private final MchOrdOnlinePayChnLogService mchOrdOnlinePayChnLogService;

	private final RefOrdLogService refOrdLogService;

	private final RefOrdOnlineLogService refOrdOnlineLogService;

	private final FeeBizSysConfService feeBizSysConfService;

	private final FeeBizUserConfService feeBizUserConfService;

	private final TradeStatisticsService tradeStatisticsService;





	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;


	public OrderManager(OrdLogService ordLogService, MchOrdLogService mchOrdLogService, MchOrdOnlinePayLogService mchOrdOnlinePayLogService, MchOrdOnlinePayChnLogService mchOrdOnlinePayChnLogService, RefOrdLogService refOrdLogService, RefOrdOnlineLogService refOrdOnlineLogService, FeeBizSysConfService feeBizSysConfService, FeeBizUserConfService feeBizUserConfService, TradeStatisticsService tradeStatisticsService) {
		this.ordLogService = ordLogService;
		this.mchOrdLogService = mchOrdLogService;
		this.mchOrdOnlinePayLogService = mchOrdOnlinePayLogService;
		this.mchOrdOnlinePayChnLogService = mchOrdOnlinePayChnLogService;
		this.refOrdLogService = refOrdLogService;
		this.refOrdOnlineLogService = refOrdOnlineLogService;
		this.feeBizSysConfService = feeBizSysConfService;
		this.feeBizUserConfService = feeBizUserConfService;
		this.tradeStatisticsService = tradeStatisticsService;
	}

	/**
	 * 普通支付订单创建
	 *
	 * @param publicOrderDto
	 * @return
	 */
	@Transactional(rollbackFor = Exception.class)
	public PayOrderRespDto create(PublicOrderDto publicOrderDto) {
		log.info("收到支付核心下单请求:{}", JSON.toJSON(publicOrderDto));

		//封装完善订单信息
		publicOrderDto = packageReqDto(publicOrderDto);

		PayOrderRespDto payOrderRespDto = new PayOrderRespDto();
		//下单数据入库
		ordLogService.save(publicOrderDto.getOrdLog());
		MchOrdLog mchOrdLog = mchOrdLogService.selectMchOrdLog(publicOrderDto.getMchOrdLog().getBizSysId(),publicOrderDto.getMchOrdLog().getMchOrdId(),publicOrderDto.getMchOrdLog().getMerchantId());
		if(mchOrdLog!=null){
			throw new PayOrderBizException("40001012", "商户请求订单号重复{"+mchOrdLog.getMchOrdId()+"}");
		}
		mchOrdLogService.save(publicOrderDto.getMchOrdLog());
		mchOrdOnlinePayLogService.save(publicOrderDto.getMchOrdOnlinePayLog());

		//组装返回的业务参数
		payOrderRespDto.setReqOrdId(publicOrderDto.getOrdLog().getReqOrdId());
		payOrderRespDto.setPayOrdId(publicOrderDto.getOrdLog().getPayOrdId());
		return payOrderRespDto;
	}


	/**
	 * 合单支付创建订单
	 *
	 * @param mergeOrderContentDto
	 * @return
	 */
	@Transactional(rollbackFor = Exception.class)
	public PayOrderRespDto createMergeOrder(MergeOrderContentDto mergeOrderContentDto) {
		//创建主订单
		OrdLog ordLog = createOrdLog(mergeOrderContentDto.getOrdLogDto());
		//创建商户订单(创建商户线上支付订单嵌入在创建每个商户订单下)
		createMchOrdLog(mergeOrderContentDto, ordLog);
		//组装返回参数
		PayOrderRespDto payOrderRespDto = pageResultDto(mergeOrderContentDto, ordLog);
		return payOrderRespDto;
	}


	/**
	 * 订单信息封装
	 *
	 * @param reqDto
	 * @return
	 */
	private PublicOrderDto packageReqDto(PublicOrderDto reqDto) {
		PublicOrderDto publicOrderDto = new PublicOrderDto();
		String reqOrdId = reqDto.getOrdLog().getReqOrdId();//主单请求订单号
		//获取订单信息
		OrdLog ordLog = reqDto.getOrdLog();
		MchOrdLog mchOrdLog = reqDto.getMchOrdLog();
		MchOrdOnlinePayLog mchOrdOnlinePayLog = reqDto.getMchOrdOnlinePayLog();

		//封装完善订单信息主键
		String ordLogId = sequence.nextNo();//主单支付订单号
		ordLog.setId(sequence.nextNo());//主键
		ordLog.setPayOrdId(ordLogId);//主单支付流水号cd
		DateTime dateTime = new DateTime();
		ordLog.setCrtTime(dateTime);
		ordLog.setUpdTime(dateTime);
		ordLog.setIsNotify(IsNotifyFlagEnum.NO.getCode());


		mchOrdLog.setId(sequence.nextNo());//商户单主键
		mchOrdLog.setMchOrdId(reqDto.getMchOrdLog().getMchOrdId());//商户请求订单号
		mchOrdLog.setMasterOrdId(ordLogId);//主单支付订单号
		mchOrdLog.setCrtTime(dateTime);
		mchOrdLog.setUpdTime(dateTime);
		mchOrdLog.setIsNotify(IsNotifyFlagEnum.NO.getCode());

		mchOrdOnlinePayLog.setId(sequence.nextNo());//商户线上支付订单表主键
		mchOrdOnlinePayLog.setMchPayOrdId(ordLogId);//商户支付订单号(使用主单支付订单号)
		mchOrdOnlinePayLog.setCrtTime(dateTime);
		mchOrdOnlinePayLog.setUpdTime(dateTime);

		publicOrderDto.setOrdLog(ordLog);
		publicOrderDto.setMchOrdLog(mchOrdLog);
		publicOrderDto.setMchOrdOnlinePayLog(mchOrdOnlinePayLog);
		return publicOrderDto;
	}


	/**
	 * 组装返回参数
	 *
	 * @param mergeOrderContentDto
	 * @return
	 */
	private PayOrderRespDto pageResultDto(MergeOrderContentDto mergeOrderContentDto, OrdLog ordLog) {
		PayOrderRespDto payOrderRespDto = new PayOrderRespDto();
		payOrderRespDto.setReqOrdId(mergeOrderContentDto.getOrdLogDto().getReqOrdId());
		payOrderRespDto.setPayOrdId(ordLog.getPayOrdId());
		return payOrderRespDto;
	}

	/**
	 * 创建主订单并入库
	 *
	 * @param ordLogDto
	 */
	private OrdLog createOrdLog(OrdLogDto ordLogDto) {
		OrdLog ordLog = pageOrdLog(ordLogDto);
		ordLogService.save(ordLog);
		return ordLog;
	}


	/**
	 * 组装主单信息
	 *
	 * @param ordLogDto
	 * @return
	 */
	private OrdLog pageOrdLog(OrdLogDto ordLogDto) {
		String ordLogId = sequence.nextNo();//主单支付订单号
		OrdLog ordLog = new OrdLog();
		ordLog.setId(sequence.nextNo());//主键id
		ordLog.setBizSysId(ordLogDto.getBizSysId());//系统编号
		ordLog.setBizUsrId(ordLogDto.getBizUsrId());//付款方用户号
		ordLog.setPayOrdId(ordLogId);//支付订单号
		String reqOrdId = ordLogDto.getReqOrdId();//主单请求订单号
		ordLog.setReqOrdId(reqOrdId);//请求订单号
		ordLog.setBizType(ordLogDto.getBizType());//业务类型
		ordLog.setOrdType(OrderTypeEnum.MERGE.getCode());//支付类型: A - 合单支付 B - 普通支付
		ordLog.setSettleType(ordLogDto.getSettleType());//结算类型
		ordLog.setTerminalType(ordLogDto.getTerminalType());//终端类型
		ordLog.setTerminalIp(ordLogDto.getTerminalIp());//终端 Ip
		ordLog.setAppType(ordLogDto.getAppType());//应用类型
		ordLog.setOrdSource(ordLogDto.getOrdSource());//订单来源
		ordLog.setSubject(ordLogDto.getSubject());//订单标题
		ordLog.setOrdAmt(ordLogDto.getOrdAmt());//订单总金额
		ordLog.setSysPayAmt(ordLogDto.getSysPayAmt());//系统支付金额
		ordLog.setSysDiscountAmt(ordLogDto.getSysDiscountAmt());//系统优惠金额
		ordLog.setChannelPayAmt(ordLogDto.getChannelPayAmt());//通道支付金额
		ordLog.setChannelDiscountAmt(ordLogDto.getChannelDiscountAmt());//通道优惠金额
		ordLog.setFeeType(ordLogDto.getFeeType());//系统费项
		ordLog.setFeeAmt(ordLogDto.getFeeAmt());//订单手续费
		ordLog.setTxnDate(ordLogDto.getReqDate());//请求日期
		ordLog.setTxnTime(ordLogDto.getReqTime());//请求时间
		ordLog.setReturnUrl(ordLogDto.getReturnUrl());//返回地址
		ordLog.setNotifyUrl(ordLogDto.getNotifyUrl());//通知地址
		ordLog.setQuitUrl(ordLogDto.getQuitUrl());//中断地址
		ordLog.setOverTime(ordLogDto.getOverTime());//超时时间
		ordLog.setPayEndTime(ordLogDto.getPayEndTime());//支付截至时间 :当前时间+超时时间
		ordLog.setTxnStatus(ordLogDto.getTxnStatus());//交易状态:I – 初始 W - 等待支付 S – 成功 F – 失败 C- 关闭 X – 撤销
		ordLog.setRefCnt(ordLogDto.getRefundCnt());//已退款次数
		ordLog.setRefAmt(ordLogDto.getRefundAmt());//已退款金额
		ordLog.setChkStatus(ordLogDto.getChkStatus());//对账状态
		ordLog.setChkDate(ordLogDto.getChkDate());//对账日期
		ordLog.setAcctStatus(ordLogDto.getAcctStatus());//虚拟记账状态 I – 未对账 S – 已对账
		ordLog.setAcctDate(ordLogDto.getAcctDate());//记账日期
		ordLog.setGateBankId(ordLogDto.getGateBankId());//网关银行
		ordLog.setRemark(ordLogDto.getRemark());//备注
		String crtDate = DateUtils.getDate();
		String[] crtDateList = {crtDate};
		ordLog.setCrtDate(crtDateList);//创建日期
		DateTime dateTime = new DateTime();
		ordLog.setCrtTime(dateTime);//创建时间
		ordLog.setUpdTime(dateTime);//修改时间
		ordLog.setIsNotify(IsNotifyFlagEnum.NO.getCode());
		ordLog.setPlatName(ordLogDto.getPlatName());
		return ordLog;
	}

	/**
	 * 创建商户订单并入库
	 *
	 * @param mergeOrderContentDto
	 */
	private void createMchOrdLog(MergeOrderContentDto mergeOrderContentDto, OrdLog ordLog) {
		List<MchOrdLog> mchOrdLogs = pageMchOrdLog(mergeOrderContentDto.getMchOrdLogDtos(), mergeOrderContentDto.getMchOrdOnlinePayLogDtos(), ordLog);
		mchOrdLogService.saveBatch(mchOrdLogs);
	}

	/**
	 * 组装商户订单数据
	 *
	 * @param mchOrdLogDtos
	 * @return
	 */
	private List<MchOrdLog> pageMchOrdLog(List<MchOrdLogDto> mchOrdLogDtos, List<MchOrdOnlinePayLogDto> mchOrdOnlinePayLogDtos, OrdLog ordLog) {
		//因为商户订单和商户线上支付订单是一对一的关系，在核心拼装其请求参数时，是按顺序组装的，故mchOrdLogDtos.size()==mchOrdOnlinePayLogDtos.size();
		List<MchOrdLog> mchOrdLogs = new ArrayList<>();
		for (int i = 0; i < mchOrdLogDtos.size(); i++) {
			MchOrdLogDto mchOrdLogDto = mchOrdLogDtos.get(i);
			MchOrdLog mchOrdLog = new MchOrdLog();
			mchOrdLog.setId(sequence.nextNo());//主键
			mchOrdLog.setBizSysId(mchOrdLogDto.getBizSysId());//业务系统
			mchOrdLog.setBizUsrId(mchOrdLogDto.getBizUsrId());//付款方用户号
			mchOrdLog.setMerchantId(mchOrdLogDto.getSellerId());//收款方用户号（商户号）
			mchOrdLog.setMasterOrdId(ordLog.getPayOrdId());//主单流水号
			mchOrdLog.setMasterReqOrdId(ordLog.getReqOrdId());//主单请求订单号
			mchOrdLog.setMchOrdId(mchOrdLogDto.getMchOrdId());//商户请求订单号
			mchOrdLog.setOrdAmt(mchOrdLogDto.getOrdAmt());//订单金额
			mchOrdLog.setFeeType(mchOrdLogDto.getFeeType());//费项
			mchOrdLog.setFeeAmt(mchOrdLogDto.getFeeAmt());//手续费
			mchOrdLog.setTxnDate(mchOrdLogDto.getReqDate());//请求日期
			mchOrdLog.setTxnTime(mchOrdLogDto.getReqTime());//请求时间
			mchOrdLog.setPayEndTime(mchOrdLogDto.getPayEndTime());//支付截至时间
			mchOrdLog.setTxnStatus(mchOrdLogDto.getTxnStatus());//交易状态:I – 初始 W - 等待支付 S – 成功 F – 失败 C- 关闭 X – 撤销
			mchOrdLog.setChkStatus(mchOrdLogDto.getChkStatus());//虚拟记账状态 I – 未对账 S – 已对账
			mchOrdLog.setChkDate(mchOrdLogDto.getChkDate());//对账日期
			mchOrdLog.setGateBankId(mchOrdLogDto.getGateBankId());//网关银行
			mchOrdLog.setGateChnId(mchOrdLogDto.getGateChnId());//网关渠道
			mchOrdLog.setChnCost(mchOrdLogDto.getChnCost());//渠道成本
			mchOrdLog.setRefCnt(mchOrdLogDto.getRefCnt());//已退款次数
			mchOrdLog.setRefAmt(mchOrdLogDto.getRefAmt());//已退款金额
//			mchOrdLog.setSettlePayAcct(mchOrdLogDto.getBizUsrId());//付款账户
//			mchOrdLog.setSettleRecvAcct(mchOrdLogDto.getSellerId());//收款账户
			mchOrdLog.setSettleStatus(mchOrdLogDto.getSettleStatus());//结算状态
			mchOrdLog.setAcctStatus(mchOrdLogDto.getAcctStatus());//记账状态
			mchOrdLog.setRemark(mchOrdLogDto.getRemark());//备注
			mchOrdLog.setRespCode(mchOrdLogDto.getRespCode());//返回码
			mchOrdLog.setRespMsg(mchOrdLogDto.getRespMsg());//返回描述
			mchOrdLog.setCrtDate(mchOrdLogDto.getCrtDate());//创建日期
			mchOrdLog.setCrtTime(ordLog.getCrtTime());//创建时间
			mchOrdLog.setUpdTime(ordLog.getUpdTime());//修改时间
			mchOrdLog.setIsNotify(IsNotifyFlagEnum.NO.getCode());//是否已发送通知
			mchOrdLog.setDescription(mchOrdLogDto.getDescription());
			mchOrdLogs.add(mchOrdLog);
			MchOrdLog mchOrdLog1 = mchOrdLogService.selectMchOrdLog(mchOrdLogDto.getBizSysId(),mchOrdLogDto.getMchOrdId(),mchOrdLogDto.getSellerId());
			if(mchOrdLog1!=null){
				throw new PayOrderBizException("40001012", "商户请求订单号重复{"+mchOrdLogDto.getMchOrdId()+"}");
			}
			//创建商户线上支付订单
			createMchOrdOnlinePayLog(mchOrdOnlinePayLogDtos.get(i), mchOrdLogDto.getMchOrdId(),ordLog);
		}
		return mchOrdLogs;
	}

	/**
	 * 创建商户线上支付订单并入库
	 *
	 * @param mchOrdOnlinePayLogDto
	 * @param mchOrdId
	 * @param ordLog
	 */
	private void createMchOrdOnlinePayLog(MchOrdOnlinePayLogDto mchOrdOnlinePayLogDto, String mchOrdId,OrdLog ordLog) {
		MchOrdOnlinePayLog mchOrdOnlinePayLog = pageMchOrdOnlinePayLog(mchOrdOnlinePayLogDto, mchOrdId,ordLog);
		mchOrdOnlinePayLogService.save(mchOrdOnlinePayLog);
	}

	/**
	 * 组装商户线上支付订单数据
	 *
	 * @param mchOrdOnlinePayLogDto
	 * @param mchOrdId
	 * @param ordLog
	 * @return
	 */
	private MchOrdOnlinePayLog pageMchOrdOnlinePayLog(MchOrdOnlinePayLogDto mchOrdOnlinePayLogDto, String mchOrdId,OrdLog ordLog) {
		MchOrdOnlinePayLog mchOrdOnlinePayLog = new MchOrdOnlinePayLog();
		mchOrdOnlinePayLog.setId(sequence.nextNo());//主键id
		mchOrdOnlinePayLog.setBizSysId(mchOrdOnlinePayLogDto.getBizSysId());//业务系统
		mchOrdOnlinePayLog.setBizUsrId(mchOrdOnlinePayLogDto.getBizUsrId());//付款方用户号（商户号）
		mchOrdOnlinePayLog.setMerchantId(mchOrdOnlinePayLogDto.getMerchantId());//收款方用户号（商户号）
		mchOrdOnlinePayLog.setMchOrdId(mchOrdId);//商户请求订单号
		mchOrdOnlinePayLog.setMchPayOrdId(ordLog.getPayOrdId());//商户线上支付订单号
		mchOrdOnlinePayLog.setOrdAmt(mchOrdOnlinePayLogDto.getOrdAmt());//订单金额
		mchOrdOnlinePayLog.setFeeAmt(mchOrdOnlinePayLogDto.getFeeAmt());//商户手续费
		mchOrdOnlinePayLog.setTxnStatus(mchOrdOnlinePayLogDto.getTxnStatus());//交易状态:I – 初始 W - 等待支付 S – 成功 F – 失败 C- 关闭 X – 撤销
		mchOrdOnlinePayLog.setChkStatus(mchOrdOnlinePayLogDto.getChkStatus());//虚拟记账状态 I – 未对账 S – 已对账
		mchOrdOnlinePayLog.setChkDate(mchOrdOnlinePayLogDto.getChkDate());//对账日期
		mchOrdOnlinePayLog.setGateBankId(mchOrdOnlinePayLogDto.getGateBankId());//网关银行
		mchOrdOnlinePayLog.setGateChnId(mchOrdOnlinePayLogDto.getGateChnId());//网关渠道
		mchOrdOnlinePayLog.setChnCost(mchOrdOnlinePayLogDto.getChnCost());//渠道成本
		mchOrdOnlinePayLog.setRefCnt(mchOrdOnlinePayLogDto.getRefCnt());//已退款次数
		mchOrdOnlinePayLog.setRefAmt(mchOrdOnlinePayLogDto.getRefAmt());//已退款金额
		mchOrdOnlinePayLog.setRemark(mchOrdOnlinePayLogDto.getRemark());//备注
		mchOrdOnlinePayLog.setCrtDate(mchOrdOnlinePayLogDto.getCrtDate());//创建日期
		mchOrdOnlinePayLog.setCrtTime(ordLog.getCrtTime());//创建时间
		mchOrdOnlinePayLog.setUpdTime(ordLog.getUpdTime());//修改时间
		return mchOrdOnlinePayLog;
	}


	/**
	 * 订单结果同步更新后续流程
	 *
	 * @param orderStatusDealDto
	 * @return
	 */
	@Transactional(rollbackFor = Exception.class)
	public ResponseDto dealPayResultStatus(OrderStatusDealDto orderStatusDealDto) {
		//查询主订单
		OrdLog ordLog = ordLogService.selectOrdLog(orderStatusDealDto.getBizSysId(), orderStatusDealDto.getReqOrdId(), orderStatusDealDto.getPayOrdId());
		//获取当前更新时间
		DateTime updateTime = new DateTime();
		ordLog.setUpdTime(updateTime);
		//1.更新主订单信息
		boolean result1 = updateOrdLog(ordLog, orderStatusDealDto);
		log.info("主订单信息更新结果：{}",result1);
		boolean result2 = false;
		boolean result3 = false;
		boolean result4 = false;
		//支付结果处理
		if (AsyncFunctionFlagEnum.PAY.getCode().equals(orderStatusDealDto.getFunctionFlag())) {
			AllOrderSDto allOrderSDto = pageAllOrderSDto(orderStatusDealDto);
			List<MchOrdLog> mchOrdLogList = pageUpdateMchOrdLogList(allOrderSDto.getOrdLog(),allOrderSDto.getMchOrdLogList(),orderStatusDealDto);
			List<MchOrdOnlinePayLog> mchOrdOnlinePayLogList = pageUpdateMchOrdOnlinePayLogList(allOrderSDto.getOrdLog(),allOrderSDto.getMchOrdOnlinePayLogList(),orderStatusDealDto);
			List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList = pageUpdateMchOrdOnlinePayChnLogList(allOrderSDto.getOrdLog(),allOrderSDto.getMchOrdOnlinePayChnLogList(),orderStatusDealDto);
			result2 = mchOrdLogService.updateBatchById(mchOrdLogList);
			result3 = mchOrdOnlinePayLogService.updateBatchById(mchOrdOnlinePayLogList);
			result4 = mchOrdOnlinePayChnLogService.updateBatchById(mchOrdOnlinePayChnLogList);
		//退款结果处理(以单条商户)
		} else if (AsyncFunctionFlagEnum.REFUNDACCT.getCode().equals(orderStatusDealDto.getFunctionFlag())) {
            //查询商户线上支付订单信息
			MchOrdOnlinePayLog mchOrdOnlinePayLog = mchOrdOnlinePayLogService.findMchOnlineByMchOrdId(orderStatusDealDto.getBizSysId(), orderStatusDealDto.getMchOrdId(), orderStatusDealDto.getMerChantId());
			if(mchOrdOnlinePayLog == null){
				log.error("商户线上支付订单信息不存在！");
				throw PayOrderBizException.MCH_PAY_ORDER_NO_ERROR;
			}
			//查询商户订单信息
			MchOrdLog mchOrdLog = mchOrdLogService.selectMchOrdLog(orderStatusDealDto.getBizSysId(), orderStatusDealDto.getMchOrdId(), orderStatusDealDto.getMerChantId());
			if(mchOrdLog == null){
				log.error("商户订单信息不存在！");
				throw PayOrderBizException.MCH_ORDER_NO_ERROR;
			}
			//根据线上商户支付订单查询线上渠道支付订单信息
			MchOrdOnlinePayChnLog mchOrdOnlinePayChnLog = mchOrdOnlinePayChnLogService.findMchOrdOnlinePayChnLogByMchOrdPayId(orderStatusDealDto.getBizSysId(), orderStatusDealDto.getMchOrdId(), orderStatusDealDto.getMerChantId(),mchOrdOnlinePayLog.getGateChnId(),ordLog.getChnReqPayOrdId());
			if(mchOrdOnlinePayChnLog == null){
				log.error("商户线上渠道支付订单信息不存在！");
				throw PayOrderBizException.MCH_PAY_CHN_ORDER_NO_ERROR;
			}
//			//查询并更新该条退款流水信息
//			RefOrdLog refOrdLog = refOrdLogService.selectRefOrdLogByRefOrdId(orderStatusDealDto.getRefOrdId());
			RefOrdLog refOrdLog = JSONUtil.toBean(JSONUtil.parseObj(orderStatusDealDto.getRefOrdLog()), RefOrdLog.class);
			refOrdLog.setUpdTime(LocalDateTime.now());
			refOrdLogService.updateById(refOrdLog);

            //查询并更新该条线上退款流水信息
			RefOrdOnlineLog refOrdOnlineLog = refOrdOnlineLogService.selectRefOrdOnlineLogByRefOrdId(orderStatusDealDto.getRefOrdId());
			refOrdOnlineLog.setTxnStatus(orderStatusDealDto.getRefTxnStatus());
			refOrdOnlineLog.setUpdTime(LocalDateTime.now());
			refOrdOnlineLog.setAcctDate(refOrdLog.getAcctDate());
			refOrdOnlineLog.setAcctSeqId(refOrdLog.getAcctSeqId());
			refOrdOnlineLog.setRespCode(refOrdLog.getRespCode());
			refOrdOnlineLog.setRespMsg(refOrdLog.getRespMsg());
			refOrdOnlineLog.setBankSeqId(orderStatusDealDto.getBackSeqId());
			refOrdOnlineLog.setBankDate(orderStatusDealDto.getBackTime());
			refOrdOnlineLogService.updateById(refOrdOnlineLog);

			//更新商户订单信息
			result2 = updateMchOrdLog(mchOrdLog, orderStatusDealDto);
			log.info("商户订单信息更新结果：{}",result2);
			//3.更新商户线上支付订单信息
			result3 = updateMchOrdOnlinePayLog(mchOrdOnlinePayLog, orderStatusDealDto);
			log.info("商户线上支付订单信息更新结果：{}",result3);
			//4.更新商户线上渠道支付订单信息
			result4 = updateMchOrdOnlinePayChnLog(mchOrdOnlinePayChnLog, orderStatusDealDto);
			log.info("商户线上渠道支付订单信息更新结果：{}",result4);
		}
		log.info(".........订单信息更新完毕.........");
		if (result1 && result2 && result3 && result4) {
			return ResponseDto.successResp(true);
		} else {
			return ResponseDto.successResp(false);
		}
	}

	/**
	 * 更新同笔主单下的所有商户线上渠道支付订单
	 * @param ordLog
	 * @param mchOrdOnlinePayChnLogList
	 * @param orderStatusDealDto
	 * @return
	 */
	private List<MchOrdOnlinePayChnLog> pageUpdateMchOrdOnlinePayChnLogList(OrdLog ordLog,List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList, OrderStatusDealDto orderStatusDealDto) {
	    List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogs = new ArrayList<>();
	    for(MchOrdOnlinePayChnLog mchOrdOnlinePayChnLog : mchOrdOnlinePayChnLogList){
	    	if(StringUtils.isNotEmpty(orderStatusDealDto.getBackTime())){
				mchOrdOnlinePayChnLog.setBankDate(orderStatusDealDto.getBackTime());
			}
			if(StringUtils.isNotEmpty(orderStatusDealDto.getBackSeqId())){
				mchOrdOnlinePayChnLog.setBankSeqId(orderStatusDealDto.getBackSeqId());
			}
	    	mchOrdOnlinePayChnLog.setTxnStatus(orderStatusDealDto.getTxnStatus());
	    	mchOrdOnlinePayChnLog.setUpdTime(ordLog.getUpdTime());
			mchOrdOnlinePayChnLogs.add(mchOrdOnlinePayChnLog);
		}
	    return mchOrdOnlinePayChnLogs;
	}

	/**
	 * 更新同笔主单下的所有商户线上支付订单
	 * @param ordLog
	 * @param mchOrdOnlinePayLogList
	 * @param orderStatusDealDto
	 * @return
	 */
	private List<MchOrdOnlinePayLog> pageUpdateMchOrdOnlinePayLogList(OrdLog ordLog,List<MchOrdOnlinePayLog> mchOrdOnlinePayLogList, OrderStatusDealDto orderStatusDealDto) {
	    List<MchOrdOnlinePayLog> mchOrdOnlinePayLogs = new ArrayList<>();
	    for(MchOrdOnlinePayLog mchOrdOnlinePayLog : mchOrdOnlinePayLogList){
	    	mchOrdOnlinePayLog.setTxnStatus(orderStatusDealDto.getTxnStatus());
	    	mchOrdOnlinePayLog.setUpdTime(ordLog.getUpdTime());
	    	mchOrdOnlinePayLog.setAcctSeqId(orderStatusDealDto.getAcctSeqId());
	    	mchOrdOnlinePayLog.setAcctDate(orderStatusDealDto.getAcctDate());
			mchOrdOnlinePayLogs.add(mchOrdOnlinePayLog);
		}
	    return mchOrdOnlinePayLogs;
	}

	/**
	 * 更新同笔主单下的所有商户订单状态
	 * @param ordLog
	 * @param mchOrdLogList
	 * @param orderStatusDealDto
	 * @return
	 */
	private List<MchOrdLog> pageUpdateMchOrdLogList(OrdLog ordLog,List<MchOrdLog> mchOrdLogList, OrderStatusDealDto orderStatusDealDto) {
		List<MchOrdLog> mchOrdLogs = new ArrayList<>();
		for(MchOrdLog mchOrdLog :mchOrdLogList){
			mchOrdLog.setTxnStatus(orderStatusDealDto.getTxnStatus());
			mchOrdLog.setUpdTime(ordLog.getUpdTime());
			mchOrdLog.setTxnDate(DateUtils.getDate());
			mchOrdLog.setTxnTime(DateUtils.getTime());
			mchOrdLogs.add(mchOrdLog);
		}
		return mchOrdLogs;
	}


	/**
	 * 更新单条商户线上支付渠道订单信息
	 * @param mchOrdOnlinePayChnLog
	 * @param orderStatusDealDto
	 * @return
	 */
	private boolean updateMchOrdOnlinePayChnLog(MchOrdOnlinePayChnLog mchOrdOnlinePayChnLog, OrderStatusDealDto orderStatusDealDto) {
		log.info("更新前的商户线上渠道支付订单信息是：{},orderStatusDealDto中的信息是:{}",JSONUtil.toJsonStr(mchOrdOnlinePayChnLog),JSONUtil.toJsonStr(orderStatusDealDto));
		mchOrdOnlinePayChnLog.setUpdTime(new Date());
		if (orderStatusDealDto.getBackSeqId() != null) {
			mchOrdOnlinePayChnLog.setBankSeqId(orderStatusDealDto.getBackSeqId());
			mchOrdOnlinePayChnLog.setBankDate(orderStatusDealDto.getBackTime());
		}
		if(AsyncFunctionFlagEnum.REFUNDACCT.getCode().equals(orderStatusDealDto.getFunctionFlag())){
			//退款后交易状态暂不做处理，保持成功状态
			mchOrdOnlinePayChnLog.setTxnStatus(TradeStatusEnum.SUCCESS.getCode());
		}else{
			mchOrdOnlinePayChnLog.setTxnStatus(orderStatusDealDto.getTxnStatus());
		}
		log.info("即将更新的商户线上渠道支付订单信息是：{}",JSONUtil.toJsonStr(mchOrdOnlinePayChnLog));
		return mchOrdOnlinePayChnLogService.updateById(mchOrdOnlinePayChnLog);
	}

	/**
	 * 更新单条商户线上支付订单信息
	 * @param mchOrdOnlinePayLog
	 * @param orderStatusDealDto
	 * @return
	 */
	private boolean updateMchOrdOnlinePayLog(MchOrdOnlinePayLog mchOrdOnlinePayLog, OrderStatusDealDto orderStatusDealDto) {
		log.info("更新前的商户线上支付订单信息是：{},orderStatusDealDto中的信息是:{}",JSONUtil.toJsonStr(mchOrdOnlinePayLog),JSONUtil.toJsonStr(orderStatusDealDto));
		mchOrdOnlinePayLog.setUpdTime(new Date());
		if(AsyncFunctionFlagEnum.REFUNDACCT.getCode().equals(orderStatusDealDto.getFunctionFlag())){
			if(StringUtils.isNotEmpty(orderStatusDealDto.getAcctSeqId())){
				mchOrdOnlinePayLog.setAcctSeqId(orderStatusDealDto.getAcctSeqId());
				mchOrdOnlinePayLog.setAcctDate(orderStatusDealDto.getAcctDate());
			}
			if(orderStatusDealDto.getUpdateRefCntFlag()){
				//退款次数
				mchOrdOnlinePayLog.setRefCnt(mchOrdOnlinePayLog.getRefCnt() + 1);
				BigDecimal refAmt = mchOrdOnlinePayLog.getRefAmt().add(orderStatusDealDto.getRefAmt());
				//退款金额
				mchOrdOnlinePayLog.setRefAmt(refAmt);
                //如果退款金额等于原商户单金额，订单状态更新为全部退款
				if(mchOrdOnlinePayLog.getRefAmt().compareTo(mchOrdOnlinePayLog.getOrdAmt()) == 0){
					mchOrdOnlinePayLog.setTxnStatus(TradeStatusEnum.FULL_REF.getCode());
				}else{
					mchOrdOnlinePayLog.setTxnStatus(TradeStatusEnum.PART_REF.getCode());
				}
			}
		}else{
			mchOrdOnlinePayLog.setTxnStatus(orderStatusDealDto.getTxnStatus());
			mchOrdOnlinePayLog.setAcctSeqId(orderStatusDealDto.getAcctSeqId());
			mchOrdOnlinePayLog.setAcctDate(orderStatusDealDto.getAcctDate());
		}
		log.info("即将更新的商户线上支付订单信息是：{}",JSONUtil.toJsonStr(mchOrdOnlinePayLog));
		return mchOrdOnlinePayLogService.updateById(mchOrdOnlinePayLog);
	}

	/**
	 * 更新单条商户订单信息
	 * @param mchOrdLog
	 * @param orderStatusDealDto
	 * @return
	 */
	private boolean updateMchOrdLog(MchOrdLog mchOrdLog, OrderStatusDealDto orderStatusDealDto) {
		log.info("更新前的商户订单信息是：{},orderStatusDealDto中的信息是:{}",JSONUtil.toJsonStr(mchOrdLog),JSONUtil.toJsonStr(orderStatusDealDto));
		if(AsyncFunctionFlagEnum.REFUNDACCT.getCode().equals(orderStatusDealDto.getFunctionFlag()) && orderStatusDealDto.getUpdateRefCntFlag()){
			mchOrdLog.setRefCnt(mchOrdLog.getRefCnt() + 1);//退款次数
			BigDecimal refAmt = mchOrdLog.getRefAmt().add(orderStatusDealDto.getRefAmt());
			mchOrdLog.setRefAmt(refAmt);//退款金额
			if(mchOrdLog.getRefAmt().compareTo(mchOrdLog.getOrdAmt()) == 0){//如果退款金额等于原商户单金额，订单状态更新为全部退款
				mchOrdLog.setTxnStatus(TradeStatusEnum.FULL_REF.getCode());
			}else{
				mchOrdLog.setTxnStatus(TradeStatusEnum.PART_REF.getCode());
			}
		}else if(AsyncFunctionFlagEnum.PAYACCT.getCode().equals(orderStatusDealDto.getFunctionFlag())){
			mchOrdLog.setAcctStatus(orderStatusDealDto.getAcctStatus());
			mchOrdLog.setTxnStatus(orderStatusDealDto.getTxnStatus());
		}
		//更新时间
		mchOrdLog.setUpdTime(new Date());
		log.info("即将更新的商户订单信息是：{}",JSONUtil.toJsonStr(mchOrdLog));
		return mchOrdLogService.updateById(mchOrdLog);
	}

	/**
	 * 更新主单信息
	 * @param ordLog
	 * @param orderStatusDealDto
	 * @return
	 */
	private boolean updateOrdLog(OrdLog ordLog, OrderStatusDealDto orderStatusDealDto) {
		log.info("更新前的主订单信息是：{},orderStatusDealDto中的信息是:{}",JSONUtil.toJsonStr(ordLog),JSONUtil.toJsonStr(orderStatusDealDto));
		if (AsyncFunctionFlagEnum.REFUNDACCT.getCode().equals(orderStatusDealDto.getFunctionFlag()) && RefStatusEnum.SUCCESS.getCode().equals(orderStatusDealDto.getRefTxnStatus()) && orderStatusDealDto.getUpdateRefCntFlag()) {
			ordLog.setRefCnt(ordLog.getRefCnt() + 1);//退款次数
			BigDecimal refAmt = ordLog.getRefAmt().add(orderStatusDealDto.getRefAmt());
			ordLog.setRefAmt(refAmt);//退款金额
			if(ordLog.getRefAmt().compareTo(ordLog.getOrdAmt()) == 0){//如果退款金额等于原主单金额，订单状态更新为全部退款
				ordLog.setTxnStatus(TradeStatusEnum.FULL_REF.getCode());
			}else{
				ordLog.setTxnStatus(TradeStatusEnum.PART_REF.getCode());
			}
		}else if(AsyncFunctionFlagEnum.PAY.getCode().equals(orderStatusDealDto.getFunctionFlag())){
			ordLog.setTxnStatus(orderStatusDealDto.getTxnStatus());
			ordLog.setTxnDate(DateUtils.getDate());
			ordLog.setTxnTime(DateUtils.getTime());
		}
		log.info("即将更新的主订单信息是：{}",JSONUtil.toJsonStr(ordLog));
		return ordLogService.updateById(ordLog);
	}

	/**
	 * 查询商户支付订单基本信息集
	 *
	 * @param orderStatusDealDto
	 * @return
	 */
	public ResponseDto<AllOrderSDto> searchPublicOrders(OrderStatusDealDto orderStatusDealDto) {
		AllOrderSDto allOrderSDto = null;
		try {
			if(AsyncFunctionFlagEnum.PAY.getCode().equals(orderStatusDealDto.getFunctionFlag())){//组装支付订单集
				allOrderSDto = pageAllOrderSDto(orderStatusDealDto);
			}else if(AsyncFunctionFlagEnum.REFUND.getCode().equals(orderStatusDealDto.getFunctionFlag()) || AsyncFunctionFlagEnum.REFUNDACCT.getCode().equals(orderStatusDealDto.getFunctionFlag())){
				allOrderSDto = pageRefundOrderSDto(orderStatusDealDto);//组装退款订单集
			}
		} catch (PayOrderBizException e) {
			log.error("订单信息查询失败，错误码：{},错误信息：{}", e.getCode(),e.getMsg());
			return ResponseDto.failureResp(e.getCode(), e.getMsg());
		}
//		log.info("订单信息查询成功！");
		return ResponseDto.successResp(allOrderSDto);
	}

	/**
	 *  查询退款订单集信息
	 * @param orderStatusDealDto
	 * @return
	 */
	private AllOrderSDto pageRefundOrderSDto(OrderStatusDealDto orderStatusDealDto) {
		AllOrderSDto allOrderSDto = new AllOrderSDto();
		String bizSysId = orderStatusDealDto.getBizSysId();
		String reqOrdId = orderStatusDealDto.getReqOrdId();
		String payOrdId = orderStatusDealDto.getPayOrdId();
		OrdLog ordLog = ordLogService.selectOrdLog(bizSysId, reqOrdId, payOrdId);
		if (ordLog == null) {
			throw PayOrderBizException.ORDER_LOG_NO_ERROR;
		}
		List<MchOrdLog> mchOrdLogList = new ArrayList<>();
		List<MchOrdOnlinePayLog> mchOrdOnlinePayLogList = new ArrayList<>();
		//查询商户线上支付订单信息
		MchOrdOnlinePayLog mchOrdOnlinePayLog = mchOrdOnlinePayLogService.findMchOnlineByMchOrdId(orderStatusDealDto.getBizSysId(),orderStatusDealDto.getMchOrdId(),orderStatusDealDto.getMerChantId());
		if(mchOrdOnlinePayLog == null){
			throw PayOrderBizException.MCH_PAY_ORDER_NO_ERROR;
		}
		//查询商户订单信息
		MchOrdLog mchOrdLog = mchOrdLogService.selectMchOrdLog(orderStatusDealDto.getBizSysId(), orderStatusDealDto.getMchOrdId(), orderStatusDealDto.getMerChantId());
		if(mchOrdLog == null){
			throw PayOrderBizException.MCH_ORDER_NO_ERROR;
		}
		//根据线上商户支付订单查询线上渠道支付订单信息
		MchOrdOnlinePayChnLog mchOrdOnlinePayChnLog = mchOrdOnlinePayChnLogService.findMchOrdOnlinePayChnLogByMchOrdPayId(orderStatusDealDto.getBizSysId(), orderStatusDealDto.getMchOrdId(), orderStatusDealDto.getMerChantId(),mchOrdOnlinePayLog.getGateChnId(),ordLog.getChnReqPayOrdId());
		if(mchOrdOnlinePayChnLog == null){
			throw PayOrderBizException.MCH_PAY_CHN_ORDER_NO_ERROR;
		}
		mchOrdLogList.add(mchOrdLog);
		List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList = mchOrdOnlinePayChnLogService.findNewMchOrdOnlinePayChnLogsByChnReqPayOrdId(orderStatusDealDto.getBizSysId(),ordLog.getChnReqPayOrdId(),mchOrdLog.getGateChnId());
		allOrderSDto.setOrdLog(ordLog);
		allOrderSDto.setMchOrdLogList(mchOrdLogList);
		allOrderSDto.setMchOrdOnlinePayLogList(mchOrdOnlinePayLogList);
		allOrderSDto.setMchOrdOnlinePayChnLogList(mchOrdOnlinePayChnLogList);
		return allOrderSDto;
	}

	/**
	 * 查询支付所有订单集
	 *
	 * @param orderStatusDealDto
	 * @return
	 */
	private AllOrderSDto pageAllOrderSDto(OrderStatusDealDto orderStatusDealDto) {
		AllOrderSDto allOrderSDto = new AllOrderSDto();
		String bizSysId = orderStatusDealDto.getBizSysId();
		String reqOrdId = orderStatusDealDto.getReqOrdId();
		String payOrdId = orderStatusDealDto.getPayOrdId();
		OrdLog ordLog = ordLogService.selectOrdLog(bizSysId, reqOrdId, payOrdId);
		if (ordLog == null) {
			throw PayOrderBizException.ORDER_LOG_NO_ERROR;
		}
		List<MchOrdLog> mchOrdLogList = mchOrdLogService.selectMchOrdList(bizSysId, payOrdId);
		if (mchOrdLogList == null || mchOrdLogList.size() == 0) {
			throw PayOrderBizException.MCH_ORDER_NO_ERROR;
		}
		List<MchOrdOnlinePayLog> mchOrdOnlinePayLogList = new ArrayList<>();
//		List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList = new ArrayList<>();
		for (MchOrdLog mchOrdLog : mchOrdLogList) {
			MchOrdOnlinePayLog mchOrdOnlinePayLog = mchOrdOnlinePayLogService.findMchOnlineByMchOrdId(bizSysId, mchOrdLog.getMchOrdId(), mchOrdLog.getMerchantId());
			if (mchOrdOnlinePayLog == null) {
				throw PayOrderBizException.MCH_PAY_ORDER_NO_ERROR;
			}
			mchOrdOnlinePayLogList.add(mchOrdOnlinePayLog);
//			MchOrdOnlinePayChnLog mchOrdOnlinePayChnLog = mchOrdOnlinePayChnLogService.findMchOrdOnlinePayChnLogByMchOrdPayId(mchOrdLog.getBizSysId(), mchOrdLog.getMchOrdId(), mchOrdLog.getMerchantId(), mchOrdLog.getGateChnId());
//			if (mchOrdOnlinePayLog == null) {
//				throw PayOrderBizException.MCH_PAY_CHN_ORDER_NO_ERROR;
//			}
//			mchOrdOnlinePayChnLogList.add(mchOrdOnlinePayChnLog);

		}
		List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList = mchOrdOnlinePayChnLogService.findNewMchOrdOnlinePayChnLogsByChnReqPayOrdId(ordLog.getBizSysId(),ordLog.getChnReqPayOrdId(),null);
		allOrderSDto.setOrdLog(ordLog);
		allOrderSDto.setMchOrdLogList(mchOrdLogList);
		allOrderSDto.setMchOrdOnlinePayLogList(mchOrdOnlinePayLogList);
		allOrderSDto.setMchOrdOnlinePayChnLogList(mchOrdOnlinePayChnLogList);
		return allOrderSDto;
	}


	/**
	 * 查询并更新当前超时而未更新订单状态的订单
	 * @return
	 */
	@Transactional(rollbackFor = Exception.class)
	public ResponseDto selectAndUpdateOverTimeOrders() {
		//1.获取当前所有交易状态为初始状态和支付中状态的订单
		QueryWrapper queryWrapper = new QueryWrapper();
		List<String> txnStatus = new ArrayList<>();
		txnStatus.add(TradeStatusEnum.INIT.getCode());
		txnStatus.add(TradeStatusEnum.WAIT.getCode());
		queryWrapper.in("txn_status",txnStatus);
		List<OrdLog> ordLogList = ordLogService.list(queryWrapper);
		if(ordLogList.size()==0){
			log.info("未扫描到超时未关闭的订单！！");
			return ResponseDto.successResp(true);
		}
		List<OrdLog> ordLogs = new ArrayList<>();
		List<MchOrdLog> mchOrdLogs = new ArrayList<>();
		List<MchOrdOnlinePayLog> mchOrdOnlinePayLogs = new ArrayList<>();
		List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogs = new ArrayList<>();
		for(OrdLog ordLog:ordLogList){
			List<MchOrdLog> mchOrdLogList = new ArrayList<>();
			List<MchOrdOnlinePayLog> mchOrdOnlinePayLogList = new ArrayList<>();
			List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList = new ArrayList<>();
			//将所有已超时订单放在一个新的订单数组中
			if(ordLog.getPayEndTime().compareTo(DateUtils.getDateTime())<=0){
				//更改订单状态为关闭
				ordLog.setTxnStatus(TradeStatusEnum.CLOSE.getCode());
				ordLog.setUpdTime(new DateTime());
				ordLogs.add(ordLog);
				//查询当前主订单下的所有商户订单列表
				mchOrdLogList= mchOrdLogService.selectByTab(ordLog.getPayOrdId());
				//更改订单状态为关闭
				mchOrdLogList = dealMchOrdLogList(mchOrdLogList,TradeStatusEnum.CLOSE.getCode());
				mchOrdOnlinePayLogList = mchOrdOnlinePayLogService.selectMchOrdOnlinePayLogListByPayOrdId(ordLog.getPayOrdId());
				//更改订单状态为关闭
				mchOrdOnlinePayLogList = dealMchOrdOnlinePayLogList(mchOrdOnlinePayLogList,TradeStatusEnum.CLOSE.getCode());
				mchOrdOnlinePayChnLogList = mchOrdOnlinePayChnLogService.selectMchOrdOnlinePayChnLogListByPayOrdId(ordLog.getPayOrdId());
				//更改订单状态为关闭
				mchOrdOnlinePayChnLogList = dealMchOrdOnlinePayChnLogList(mchOrdOnlinePayChnLogList,TradeStatusEnum.CLOSE.getCode());
			}
			mchOrdLogs.addAll(mchOrdLogList);
			mchOrdOnlinePayLogs.addAll(mchOrdOnlinePayLogList);
			mchOrdOnlinePayChnLogs.addAll(mchOrdOnlinePayChnLogList);
		}
		return ResponseDto.successResp(updateOrdersStatus(ordLogs,mchOrdLogs,mchOrdOnlinePayLogs,mchOrdOnlinePayChnLogs));
	}

	private List<MchOrdOnlinePayChnLog> dealMchOrdOnlinePayChnLogList(List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList, String status) {
		List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogs = new ArrayList<>();
		for(MchOrdOnlinePayChnLog mchOrdOnlinePayChnLog:mchOrdOnlinePayChnLogList){
			mchOrdOnlinePayChnLog.setTxnStatus(status);
			mchOrdOnlinePayChnLog.setUpdTime(new DateTime());
			mchOrdOnlinePayChnLogs.add(mchOrdOnlinePayChnLog);
		}
		return mchOrdOnlinePayChnLogs;
	}

	private List<MchOrdOnlinePayLog> dealMchOrdOnlinePayLogList(List<MchOrdOnlinePayLog> mchOrdOnlinePayLogList, String status) {
		List<MchOrdOnlinePayLog> mchOrdOnlinePayLogs=new ArrayList<>();
		for(MchOrdOnlinePayLog mchOrdOnlinePayLog:mchOrdOnlinePayLogList){
			mchOrdOnlinePayLog.setTxnStatus(status);
			mchOrdOnlinePayLog.setUpdTime(new DateTime());
			mchOrdOnlinePayLogs.add(mchOrdOnlinePayLog);
		}
		return mchOrdOnlinePayLogs;
	}

	private List<MchOrdLog> dealMchOrdLogList(List<MchOrdLog> mchOrdLogList, String status) {
		List<MchOrdLog> mchOrdLogs = new ArrayList<>();
		for(MchOrdLog mchOrdLog :mchOrdLogList){
			mchOrdLog.setTxnStatus(status);
			mchOrdLog.setUpdTime(new DateTime());
			mchOrdLogs.add(mchOrdLog);
		}
		return mchOrdLogs;
	}

	/**
	 * 将所有关联订单流水交易状态更新为关闭状态
	 * @param ordLogs
	 * @param mchOrdLogs
	 * @param mchOrdOnlinePayLogs
	 * @param mchOrdOnlinePayChnLogs
	 * @return
	 */
	private boolean updateOrdersStatus(List<OrdLog> ordLogs, List<MchOrdLog> mchOrdLogs, List<MchOrdOnlinePayLog> mchOrdOnlinePayLogs, List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogs) {
	     boolean result1 = ordLogService.updateBatchById(ordLogs);
	     boolean result2 = mchOrdLogService.updateBatchById(mchOrdLogs);
		 boolean result3 = mchOrdOnlinePayLogService.updateBatchById(mchOrdOnlinePayLogs);
		 boolean result4 = mchOrdOnlinePayChnLogService.updateBatchById(mchOrdOnlinePayChnLogs);
		 return result1 & result2 & result3 & result4;
	}


	/**
	 * 更新退款订单中的记账状态
	 * @param refOrdLog
	 * @return
	 */
	@Transactional(rollbackFor = Exception.class)
	public ResponseDto updateRefundOrdersAcctStatus(RefOrdLog refOrdLog) {
		//根据退款订单流水查询线上退款流水
		RefOrdOnlineLog refOrdOnlineLog = refOrdOnlineLogService.selectRefOrdOnlineLogByRefOrdId(refOrdLog.getRefOrdId());
		refOrdOnlineLog.setAcctStatus(refOrdLog.getAcctStatus());
		refOrdOnlineLog.setAcctSeqId(refOrdLog.getAcctSeqId());
		refOrdOnlineLog.setAcctDate(refOrdLog.getAcctDate());
		boolean result1 = refOrdLogService.updateById(refOrdLog);
		boolean result2 = refOrdOnlineLogService.updateById(refOrdOnlineLog);
		return ResponseDto.successResp(result1&&result2);
	}

	/**
	 * 计算并统计订单相关手续费
	 * @param ordLog
	 * @param costRate
	 * @return
	 */
	@Transactional(rollbackFor = Exception.class)
	public boolean dealOrdersFeeAmt(OrdLog ordLog, String costRate) {

		//1.计算并记录主订单中的相关手续费
		BigDecimal channelFeeAmt = FeeUtils.getFeeAmt(costRate,ordLog.getOrdAmt());
		BigDecimal platFeeAmt = BigDecimal.ZERO;
		BigDecimal mchActualAmtAll = BigDecimal.ZERO;

		//2.根据主单查询当前单下所有商户单信息
		List<MchOrdLog> mchOrdLogList = mchOrdLogService.selectMchOrdList(ordLog.getBizSysId(),ordLog.getPayOrdId());

		BigDecimal channelFeeTemp = BigDecimal.ZERO;
		FeeBizSysConf feeBizSysConf = null;
		for(int i=0;i<mchOrdLogList.size();i++){
			MchOrdLog mchOrdLog = mchOrdLogList.get(i);
			MchOrdOnlinePayLog mchOrdOnlinePayLog = mchOrdOnlinePayLogService.selectMchOrdOnlinePayLog(mchOrdLog.getBizSysId(),mchOrdLog.getMasterOrdId(),mchOrdLog.getMerchantId());
			//各商户对应的平台手续费
			MchOrdOnlinePayChnLog mchOrdOnlinePayChnLog = mchOrdOnlinePayChnLogService.findMchOrdOnlinePayChnLogByMchOrdPayId(mchOrdLog.getBizSysId(),mchOrdLog.getMchOrdId(),mchOrdLog.getMerchantId(),mchOrdLog.getGateChnId(),ordLog.getChnReqPayOrdId());
			BigDecimal mchPlatFeeAmt = BigDecimal.ZERO;
			BigDecimal mchChannelFeeAmt = BigDecimal.ZERO;
			FeeBizUserConf feeBizUserConf = feeBizUserConfService.selectFeeConfByUserId(mchOrdLog.getMerchantId(),mchOrdLog.getBizSysId(), FeeTypeEnum.TRANSACTION.getType(),mchOrdLog.getFeeType());
			BigDecimal mchActualAmt = BigDecimal.ZERO;
			//各商户渠道手续费计算
			if(i == mchOrdLogList.size()-1){
				//最后一个商户渠道手续费
				mchChannelFeeAmt = channelFeeAmt.subtract(channelFeeTemp);
			}else{
				mchChannelFeeAmt = FeeUtils.getFeeAmt(costRate,mchOrdLog.getOrdAmt());
			}
			//各商户平台手续费计算
			if(null ==feeBizUserConf || StringUtils.isEmpty(feeBizUserConf.getFormula())){
				if(feeBizSysConf!=null){
					mchPlatFeeAmt = FeeUtils.getFeeAmt(feeBizSysConf.getFormula(),mchOrdLog.getOrdAmt());
				}else{
					feeBizSysConf = feeBizSysConfService.findFeeConf(mchOrdLog.getBizSysId(), FeeTypeEnum.TRANSACTION.getType(),ordLog.getFeeType());
					if(null ==feeBizSysConf || StringUtils.isEmpty(feeBizSysConf.getFormula())){
						throw new PayOrderBizException("40001051","系统费率配置不存在！");
					}
					mchPlatFeeAmt = FeeUtils.getFeeAmt(feeBizSysConf.getFormula(),mchOrdLog.getOrdAmt());
				}
			}else{
				mchPlatFeeAmt = FeeUtils.getFeeAmt(feeBizUserConf.getFormula(),mchOrdLog.getOrdAmt());
			}
			//最后一个商户之前所有商户渠道手续费合计
			channelFeeTemp = channelFeeTemp.add(mchChannelFeeAmt);
			//平台手续费合计
			platFeeAmt = platFeeAmt.add(mchPlatFeeAmt);
			//各商户实际到账金额

			mchActualAmt = mchOrdLog.getOrdAmt().subtract(mchPlatFeeAmt).subtract(mchChannelFeeAmt);
			//商户实际到账金额合计
			mchActualAmtAll = mchActualAmtAll.add(mchActualAmt);

			mchOrdLog.setChannelFeeAmt(mchChannelFeeAmt);
			mchOrdLog.setPlatFeeAmt(mchPlatFeeAmt);
			mchOrdLog.setMchActualAmt(mchActualAmt);
			mchOrdLogService.updateById(mchOrdLog);

			mchOrdOnlinePayLog.setChannelFeeAmt(mchChannelFeeAmt);//渠道手续费
			mchOrdOnlinePayLog.setPlatFeeAmt(mchPlatFeeAmt);//平台手续费
			mchOrdOnlinePayLog.setMchActualAmt(mchActualAmt);//商户实际到账金额
			mchOrdOnlinePayLogService.updateById(mchOrdOnlinePayLog);

			mchOrdOnlinePayChnLog.setChannelFeeAmt(mchChannelFeeAmt);//渠道手续费
			mchOrdOnlinePayChnLog.setPlatFeeAmt(mchPlatFeeAmt);//平台手续费
			mchOrdOnlinePayChnLog.setMchActualAmt(mchActualAmt);//商户实际到账金额
			mchOrdOnlinePayChnLogService.updateById(mchOrdOnlinePayChnLog);
		}

		ordLog.setChannelFeeAmt(channelFeeAmt);//渠道手续费总计
		ordLog.setPlatFeeAmt(platFeeAmt);//平台手续费总计
		ordLog.setMchActualAmt(mchActualAmtAll);//商户实际到账金额总计
		return ordLogService.updateById(ordLog);
	}

	/**
	 * 创建退款订单流水和线上退款订单流水
	 * @param refMap
	 * @return
	 */
	@Transactional(rollbackFor = Exception.class)
	public boolean createRefOrders(Map<String,Object> refMap) {
		RefOrdLog refOrdLog = ConvertUtils.convertData(refMap.get("refOrdLog"),RefOrdLog.class);
		//退款订单创建时间
		LocalDateTime nowTime = LocalDateTime.now();
		refOrdLog.setCrtTime(nowTime);//创建时间
		refOrdLog.setUpdTime(nowTime);//修改时间
		RefOrdOnlineLog refOrdOnlineLog = ConvertUtils.convertData(refMap.get("refOrdOnlineLog"),RefOrdOnlineLog.class);
		refOrdOnlineLog.setCrtTime(refOrdLog.getCrtTime());
		refOrdOnlineLog.setUpdTime(refOrdLog.getUpdTime());
		return refOrdLogService.insert(refOrdLog) && refOrdOnlineLogService.insert(refOrdOnlineLog);
	}

	/**
	 * 更新订单记账状态
	 * @param orderStatusDealDto
	 * @return
	 */
	public boolean updateOrdersAcctStatus(OrderStatusDealDto orderStatusDealDto) {
		MchOrdLog mchOrdLog = mchOrdLogService.selectMchOrdLog(orderStatusDealDto.getBizSysId(),orderStatusDealDto.getMchOrdId(),orderStatusDealDto.getMerChantId());
		if(mchOrdLog == null){
			throw new PayOrderBizException("40001051","商户订单信息不存在！");
		}
		boolean updateResult = updateMchOrdLog(mchOrdLog,orderStatusDealDto);
		if(!updateResult){
			return false;
		}
		List<MchOrdLog> mchOrdLogList = mchOrdLogService.findMchOrdByMasterOrdId(mchOrdLog.getBizSysId(),mchOrdLog.getMasterOrdId());
		int count = 0;
		for(MchOrdLog mchOrdLog1 : mchOrdLogList){
			if(AcctStatusEnum.SUCCESS.getCode().equals(mchOrdLog1.getAcctStatus())){
				++count;
			}
		}
		if(count == mchOrdLogList.size()){
			OrdLog ordLog = ordLogService.findOrderByReqOrderId(orderStatusDealDto.getBizSysId(),orderStatusDealDto.getReqOrdId()).getBizContent();
			ordLog.setAcctStatus(orderStatusDealDto.getAcctStatus());
			ordLog.setAcctDate(orderStatusDealDto.getAcctDate());
			ordLogService.updateById(ordLog);
		}
		return true;
	}

	/**
	 * 根据日期统计交易报表
	 * @param lastDay
	 * @return
	 */
    public boolean dealTradeStatistics(String lastDay) {
    	//1.从系统层面统计交易数据
		try {
			List<TradeStatistics> tradeStatisticsList = mchOrdLogService.selectTradeStatisticsByDate(lastDay);
			if(tradeStatisticsList == null || tradeStatisticsList.size() == 0 ){
				return true;
			}
			for(TradeStatistics tradeStatistics : tradeStatisticsList){

				if(tradeStatistics == null){
					return true;
				}
				tradeStatistics = pageTradeStatistics(tradeStatistics,lastDay);
				//2.将统计数据入库
				if(tradeStatistics == null){
					log.debug("交易日期为{}不存在交易！",lastDay);
					return true;
				}
				log.debug("交易日期为{}的所有交易统计完毕！",lastDay);
				tradeStatisticsService.save(tradeStatistics);
			}
		}catch (Exception e){
			log.error("交易统计错误，错误原因：",e);
		}
		return true;
	}

	/**
	 * 组装统计数据
	 * @param tradeStatistics
	 * @param lastDay
	 * @return
	 */
	private TradeStatistics pageTradeStatistics(TradeStatistics tradeStatistics,String lastDay) {
		tradeStatistics.setId(sequence.nextNo());
		tradeStatistics.setTradeDate(lastDay);
		tradeStatistics.setStatisticsTime(LocalDateTime.now());
		return tradeStatistics;
	}

	@Transactional(rollbackFor = Exception.class)
    public Boolean updateRefOrders(RefOrdLog refOrdLog) {
		RefOrdOnlineLog refOrdOnlineLog = refOrdOnlineLogService.selectRefOrdOnlineLogByRefOrdId(refOrdLog.getRefOrdId());
		refOrdOnlineLog.setTxnStatus(refOrdLog.getTxnStatus());
		refOrdOnlineLog.setAcctStatus(refOrdLog.getAcctStatus());
		refOrdLogService.updateById(refOrdLog);
		refOrdOnlineLogService.updateById(refOrdOnlineLog);
		return true;
    }
	@Transactional(rollbackFor = Exception.class)
	public Boolean updateErrRefOrders(RefOrdLog refOrdLog) {
		RefOrdOnlineLog refOrdOnlineLog = refOrdOnlineLogService.selectRefOrdOnlineLogByRefOrdId(refOrdLog.getRefOrdId());
		refOrdOnlineLog.setAcctStatus(refOrdLog.getAcctStatus());
		refOrdOnlineLog.setTxnStatus(refOrdLog.getTxnStatus());
		refOrdOnlineLog.setAcctDate(refOrdLog.getAcctDate());
		refOrdOnlineLog.setAcctSeqId(refOrdLog.getAcctSeqId());
		refOrdOnlineLog.setRespCode(refOrdLog.getRespCode());
		refOrdOnlineLog.setRespMsg(refOrdLog.getRespMsg());
		LocalDateTime updateTime = LocalDateTime.now();
		refOrdLog.setUpdTime(updateTime);
		refOrdOnlineLog.setUpdTime(updateTime);
		refOrdLogService.updateById(refOrdLog);
		return refOrdOnlineLogService.updateById(refOrdOnlineLog);
	}
}