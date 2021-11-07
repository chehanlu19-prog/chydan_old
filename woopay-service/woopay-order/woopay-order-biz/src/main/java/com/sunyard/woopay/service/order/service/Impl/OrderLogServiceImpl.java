package com.sunyard.woopay.service.order.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.order.dto.CashierReq;
import com.sunyard.woopay.service.order.dto.CashierResp;
import com.sunyard.woopay.service.order.dto.PublicOrderDto;
import com.sunyard.woopay.service.order.mapper.MchOrdLogMapper;
import com.sunyard.woopay.service.order.mapper.MchOrdOnlinePayLogMapper;
import com.sunyard.woopay.service.order.mapper.OrdLogMapper;
import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.OrdLog;
import com.sunyard.woopay.service.order.service.OrdLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * @Description
 * @Author : diao.w
 * @Date : 2021/1/25 14:59
 * @Version : 1.0
 */
@Service
public class OrderLogServiceImpl  extends ServiceImpl<OrdLogMapper, OrdLog> implements OrdLogService {

	private static final Logger log = LoggerFactory.getLogger(OrderLogServiceImpl.class);

	/**
	 * 主订单流水
	 */
	@Autowired
	private OrdLogMapper ordLogMapper;

	/**
	 * 商户订单流水
	 */
	@Autowired
	private MchOrdLogMapper mchOrdLogMapper;



	/**
	 * 商户线上支付流水
	 */
	@Autowired
	private MchOrdOnlinePayLogMapper mchOrdOnlinePayLogMapper;


	@Override
	public int insert(OrdLog ordLog) {

		return baseMapper.insert(ordLog);
	}

	/**
	 * 根据请求订单号查询主订单信息
	 * @param reqOrdId
	 * @return
	 */
	@Override
	public ResponseDto<OrdLog> findOrderByReqOrderId(String bizSysId,String reqOrdId) {
//        OrdLog ordLog = ordLogMapper.selectOrdLogByReqOrdId(bizSysId,reqOrdId);
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id",bizSysId);
		queryWrapper.eq("req_ord_id",reqOrdId);
		OrdLog ordLog = baseMapper.selectOne(queryWrapper);
		return ResponseDto.successResp(ordLog);
	}

	/**
	 * 更新最后支付时间
	 * @param publicOrderDto
	 * @return
	 */
	@Override
	public ResponseDto updateOrderPayEndTime(PublicOrderDto publicOrderDto) {
		return null;
	}



	@Override
	public Page<OrdLog> listAll(Page page, QueryWrapper queryWrapper){
		return ordLogMapper.selectPage(page,queryWrapper);
	}

	@Override
	public boolean removeById(String id){
		return ordLogMapper.removeById(id);
	}


	@Override
	public ResponseDto<CashierResp> init(CashierReq cashierReq) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id",cashierReq.getBizSysId());
		queryWrapper.eq("req_ord_id",cashierReq.getOrdLogId());
		OrdLog ordLog = baseMapper.selectOne(queryWrapper);
		CashierResp cashierDtoResult = createCashierResult(ordLog);
		return ResponseDto.successResp(cashierDtoResult);
	}

	@Override
	public ResponseDto<Integer> updateOrderStatus(String id, String txnStatus,String gateBankId) {
		OrdLog ordLog = ordLogMapper.selectByPrimaryKey(id);
		ordLog.setGateBankId(gateBankId);
		ordLog.setTxnStatus(txnStatus);
		ordLog.setUpdTime(new Date());
		//更新主订单
		int result = ordLogMapper.updateByPrimaryKey(ordLog);
		if(result ==1){//更新商户订单表
			MchOrdLog mchOrdLog = mchOrdLogMapper.selectByTab(ordLog.getId()).get(0);
			mchOrdLog.setGateBankId(gateBankId);
			mchOrdLog.setTxnStatus(txnStatus);
			mchOrdLog.setUpdTime(new Date());
			mchOrdLogMapper.updateById(mchOrdLog);
			//更新商户线上支付流水表
//			MchOrdOnlinePayLog mchOrdOnlinePayLog= mchOrdOnlinePayLogMapper.updateOrderByMchOrdId(mchOrdLog.getId(),txnStatus,gateBankId);
		}
		return ResponseDto.successResp(1);
	}



	/**
	 * 根据主订单号查询商户订单
	 * @param masterOrdId
	 * @return
	 */
	@Override
	public ResponseDto<List<MchOrdLog>> findMchOrdById(String masterOrdId) {
		return ResponseDto.successResp(mchOrdLogMapper.selectByTab(masterOrdId));
	}

	/**
	 * 组装收银台响应结果
	 * @param ordLog
	 * @return
	 */
	private CashierResp createCashierResult(OrdLog ordLog) {
		CashierResp cashierResp = new CashierResp();
		cashierResp.setAppType(ordLog.getAppType());
		cashierResp.setOrdLogId(ordLog.getPayOrdId());
		cashierResp.setOverTime(ordLog.getOverTime());
		cashierResp.setSubject(ordLog.getSubject());
		cashierResp.setTotalAmt(ordLog.getOrdAmt().setScale(2, BigDecimal.ROUND_UP));
		cashierResp.setExpirTime(ordLog.getPayEndTime());
		cashierResp.setSurplusTime(getSurplusTime(ordLog.getPayEndTime()));
		cashierResp.setAppType(ordLog.getAppType());
		cashierResp.setBizType(ordLog.getBizType());
		cashierResp.setReturnUrl(ordLog.getReturnUrl());
		cashierResp.setQuitUrl(ordLog.getQuitUrl());
		return cashierResp;
	}


	private int getSurplusTime(String payEndTime) {
		Long surplusTime = 0L;
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
			Date endTime = sdf.parse(payEndTime);
			Date nowTime = new Date();
			surplusTime = endTime.getTime()- nowTime.getTime();
		}catch (Exception e){
			log.error("时间转化异常！",e);
		}
		return surplusTime.intValue();
	}

	@Override
	public OrdLog selectOrdLog(String bizSysId, String reqOrdId, String payOrdId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		if(StringUtils.isNotEmpty(bizSysId)){
			queryWrapper.eq("biz_sys_id",bizSysId);
		}
		if(StringUtils.isNotEmpty(reqOrdId)){
			queryWrapper.eq("req_ord_id",reqOrdId);
		}else{
			queryWrapper.eq("pay_ord_id",payOrdId);
		}
		return baseMapper.selectOne(queryWrapper);
	}


	/**
	 * 根据订单支付状态查询订单列表
	 * @param status
	 * @return
	 */
	@Override
	public List<OrdLog> selectOrdLogsByTxnStatus(String status) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("txn_status",status);
		queryWrapper.ne("gate_bank_id","");
		return baseMapper.selectList(queryWrapper);
	}

	/**
	 * 根据渠道请求支付订单号查询主订单信息
	 * @param chnReqPayOrdId
	 * @return
	 */
	@Override
	public OrdLog selectOrdLogByChnReqOrdId(String chnReqPayOrdId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("chn_req_pay_ord_id",chnReqPayOrdId);
		return baseMapper.selectOne(queryWrapper);
	}

	/**
	 * 更新主订单支付结果通知标志
	 * @param ordLog
	 * @return
	 */
	@Override
	public int updateOrderSendMessageFlag(OrdLog ordLog) {
		OrdLog ordLog0 = baseMapper.selectById(ordLog.getId());
		ordLog0.setIsNotify(ordLog.getIsNotify());
		return baseMapper.updateById(ordLog0);
	}

	@Override
	public R updateChkResult(List<OrdLog> ordLogs) {
		// TODO 更新对账结果

		return null;
	}
}
