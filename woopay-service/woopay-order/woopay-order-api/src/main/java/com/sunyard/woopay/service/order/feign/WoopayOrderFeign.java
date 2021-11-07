package com.sunyard.woopay.service.order.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.order.dto.*;
import com.sunyard.woopay.service.order.po.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 订单feign服务
 * @date 2021-03-23 10:56:45
 * @Version 1.0
 */
@Component
@FeignClient(value = "woopay-order-biz", contextId = "99")
public interface WoopayOrderFeign {
    /**
     * 收银台初始化
     *
     * @param cashierReq
     * @return
     */
    @PostMapping("/ordLog/init.do")
    ResponseDto<CashierResp> init(@RequestBody CashierReq cashierReq);

    /**
     * 普通支付订单创建
     *
     * @param publicOrderDto
     * @return
     */
    @PostMapping("/ordLog/create.do")
    ResponseDto<PayOrderRespDto> createOrder(@RequestBody PublicOrderDto publicOrderDto);

    /**
     * 根据bizSysId + reqOrdId，查询订单是否已存在
     *
     * @param bizSysId
     * @param reqOrdId
     * @return
     */
    @PostMapping("/ordLog/findOneByReq.do")
    ResponseDto<OrdLog> findOneByReq(@RequestParam(value = "bizSysId") String bizSysId, @RequestParam(value = "reqOrdId") String reqOrdId);

    /**
     * 合单支付创建订单
     *
     * @param mergeOrderContentDto
     * @return
     */
    @PostMapping("/ordLog/merge/create.do")
    ResponseDto<PayOrderRespDto> createMergeOrder(@RequestBody MergeOrderContentDto mergeOrderContentDto);


    /**
     * 根据主订单支付订单号查询商户订单
     *
     * @param masterOrdId
     * @return
     */
    @PostMapping("/mchordlog/findMchOrdByOrdLogId.do")
    ResponseDto<List<MchOrdLog>> findMchOrdById(@RequestParam(value = "bizSysId") String bizSysId, @RequestParam(value = "masterOrdId") String masterOrdId);


    /**
     * 根据商户订单请求订单号查询商户线上支付订单
     *
     * @param bizSysId   系统编号
     * @param mchOrdId   商户请求订单号
     * @param merchantId 商户号
     * @return
     */
    @PostMapping("/mchordonlinwoopaylog/findMchOnlineById.do")
    ResponseDto<MchOrdOnlinePayLog> findMchOnlineById(@RequestParam(value = "bizSysId") String bizSysId, @RequestParam(value = "mchOrdId") String mchOrdId, @RequestParam(value = "merchantId") String merchantId);

    /**
     * 更新商户流水信息
     *
     * @param mchOrdLogList
     * @return
     */
    @PostMapping("/mchordlog/updateMchOrdLogs.do")
    ResponseDto updateMchOrdLogs(@RequestBody List<MchOrdLog> mchOrdLogList);

    /**
     * 更新商户线上支付流水
     *
     * @param chOrdOnlinePayLogList
     * @return
     */
    @PostMapping("/mchordonlinwoopaylog/updateMchOrdOnlinePayLogs.do")
    ResponseDto updateMchOrdOnlinePayLogs(@RequestBody List<MchOrdOnlinePayLog> chOrdOnlinePayLogList);

    /**
     * 创建商户线上渠道支付流水
     *
     * @param mchOrdOnlinePayChnLogList
     * @return
     */
    @PostMapping("/mchOrdOnlinePayChnLog/createMchOrdOnlinePayChnLogs.do")
    ResponseDto createMchOrdOnlinePayChnLogs(@RequestBody List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList);

    /**
     * 查询商户订单信息
     *
     * @param bizSysId
     * @param mchOrdId
     * @param sellerId
     * @return
     */
    @PostMapping("/mchordlog/selectMchOrdLog.do")
    ResponseDto<MchOrdLog> selectMchOrdLog(@RequestParam(value = "bizSysId") String bizSysId, @RequestParam(value = "mchOrdId") String mchOrdId, @RequestParam(value = "sellerId") String sellerId);

    /**
     * 查询商户线上支付流水信息
     *
     * @param bizSysId
     * @param mchPayOrdId
     * @param sellerId
     * @return
     */
    @PostMapping("/mchordonlinwoopaylog/selectMchOrdOnlinePayLog.do")
    ResponseDto<MchOrdOnlinePayLog> selectMchOrdOnlinePayLog(@RequestParam(value = "bizSysId") String bizSysId, @RequestParam(value = "mchPayOrdId") String mchPayOrdId, @RequestParam(value = "sellerId") String sellerId);

    /**
     * 查询退款订单流水
     *
     * @param bizSysId
     * @param bizUsrId
     * @param orgPayOrdId
     * @return
     */
    @PostMapping("/refordlog/selectRefOrdLogs.do")
    ResponseDto<List<RefOrdLog>> selectRefOrdLogs(@RequestParam(value = "bizSysId") String bizSysId, @RequestParam(value = "bizUsrId") String bizUsrId, @RequestParam(value = "mchOrdId") String mchOrdId, @RequestParam(value = "orgPayOrdId") String orgPayOrdId, @RequestParam(value = "status") String status);

    /**
     * 创建退款主订单流水
     *
     * @param refOrdLog
     * @return
     */
    @PostMapping("/refordlog/insertRefOrdLog.do")
    ResponseDto insertRefOrdLog(@RequestBody RefOrdLog refOrdLog);

    /**
     * 创建退款主订单流水
     *
     * @param refOrdOnlineLog
     * @return
     */
    @PostMapping("/refordonlinelog/insertRefOrdOnlineLog.do")
    ResponseDto insertRefOrdOnlineLog(@RequestBody RefOrdOnlineLog refOrdOnlineLog);

	/**
	 * 创建退款主订单流水和线上退款流水
	 * @param refMap
	 * @return
	 */
	@PostMapping("/refordlog/createRefOrders.do")
	ResponseDto createRefOrders(@RequestBody Map<String,Object> refMap);

    /**
     * 根据请求订单号或支付订单号查询主订单信息
     *
     * @param bizSysId
     * @param reqOrdId
     * @param payOrdId
     * @return
     */
    @PostMapping("/ordLog/selectOrdLog.do")
    ResponseDto<OrdLog> selectOrdLog(@RequestParam(name = "bizSysId") String bizSysId, @RequestParam(name = "reqOrdId") String reqOrdId, @RequestParam(name = "payOrdId") String payOrdId);

    /**
     * 根据商户请求订单号或商户支付订单号查询商户线上支付订单
     *
     * @param bizSysId
     * @param sellerId
     * @param mchOrdId
     * @param mchPayOrdId
     * @return
     */
    @PostMapping("/mchordonlinwoopaylog/selectMchOrdOnlinePayLogByReqOrPay.do")
    ResponseDto<MchOrdOnlinePayLog> selectMchOrdOnlinePayLogByReqOrPay(@RequestParam(name = "bizSysId") String bizSysId, @RequestParam(name = "sellerId") String sellerId, @RequestParam(name = "mchOrdId") String mchOrdId, @RequestParam(name = "mchPayOrdId") String mchPayOrdId);

    /**
     * 根据请求退款订单号或退款业务订单号查询对应的退款订单信息
     *
     * @param bizSysId
     * @param sellerId
     * @param reqRefOrdId
     * @param refOrdId
     * @return
     */
    @PostMapping("/refordlog/selectRefOrdLog.do")
    ResponseDto<RefOrdLog> selectRefOrdLog(@RequestParam(name = "bizSysId") String bizSysId, @RequestParam(name = "sellerId") String sellerId, @RequestParam(name = "reqRefOrdId", required = false) String reqRefOrdId, @RequestParam(name = "refOrdId", required = false) String refOrdId);

    /**
     * 更新订单信息
     *
     * @param ordLog
     * @return
     */
    @PostMapping("/ordLog/updateOrder.do")
    ResponseDto updateOrder(@RequestBody OrdLog ordLog);


    /**
     * 根据bizSysId + reqOrdId，查询订单是否已存在
     *
     * @param bizSysId
     * @param masterReqOrdId
     * @return
     */
    @RequestMapping("/ordLog/findOneByReq.do")
    ResponseDto<OrdLog> selectOrdLogByReq(@RequestParam(value = "bizSysId") String bizSysId, @RequestParam(value = "reqOrdId") String masterReqOrdId);

    /**
     * 根据商户订单请求订单号查询商户线上支付订单
     *
     * @param bizSysId
     * @param mchOrdId
     * @param merchantId
     * @return
     */
    @RequestMapping("/ordLog/findOneByReq.do")
    ResponseDto<MchOrdOnlinePayLog> selectMchOrdOnlinePayLogByMchOrdId(@RequestParam(value = "bizSysId") String bizSysId, @RequestParam(value = "mchOrdId") String mchOrdId, @RequestParam(value = "merchantId") String merchantId);


	/**
	 * 根据复合唯一索引查询商户线上支付渠道流水
	 *
	 * @param bizSysId
	 * @param mchOrdId
	 * @param merchantId
	 * @param merchantId
	 * @param merchantId
	 * @return
	 */
    @RequestMapping("/mchOrdOnlinePayChnLog/findMchOrdOnlinePayChnLogByMchOrdPayId.do")
    ResponseDto<MchOrdOnlinePayChnLog> findMchOrdOnlinePayChnLogByMchOrdPayId(@RequestParam(value = "bizSysId")String bizSysId,
																   @RequestParam(value = "mchOrdId")String mchOrdId,
																   @RequestParam(value = "merchantId")String merchantId,
																   @RequestParam(value = "gateChnId") String gateChnId,
																   @RequestParam(value = "chnReqPayOrdId") String chnReqPayOrdId);

    /**
     * 更新主订单信息
     *
     * @param ordLog
     * @return
     */
    @RequestMapping("/ordLog/updateOrder.do")
    ResponseDto updateOrdLog(@RequestBody OrdLog ordLog);


    /**
     * 更新商户订单信息
     *
     * @param mchOrdLog
     * @return
     */
    @RequestMapping("/mchordlog/updateMchOrdLog.do")
    ResponseDto updatemchOrdLog(@RequestBody MchOrdLog mchOrdLog);


    /**
     * 更新商户线上支付订单信息
     *
     * @param mchOrdOnlinePayLog
     * @return
     */
    @RequestMapping("/mchordonlinwoopaylog/updateMchOrdOnlinePayLog.do")
    ResponseDto updateMchOrdOnlinePayLog(@RequestBody MchOrdOnlinePayLog mchOrdOnlinePayLog);

    /**
     * 更新商户线上渠道支付流水
     *
     * @param mchOrdOnlinePayChnLog
     * @return
     */
    @RequestMapping("/mchOrdOnlinePayChnLog/updateMchOrdOnlinePayChnLog.do")
    ResponseDto updateMchOrdOnlinePayChnLog(@RequestBody MchOrdOnlinePayChnLog mchOrdOnlinePayChnLog);

    /**
     * 处理支付结果订单状态
     *
     * @param orderStatusDealDto
     * @return
     */
    @PostMapping("/ordLog/dealPayResultStatus.do")
    ResponseDto dealPayResultStatus(@RequestBody OrderStatusDealDto orderStatusDealDto,@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 查询支付订单基本信息
	 *
	 * @param orderStatusDealDto
	 * @return
	 */
	@RequestMapping("/ordLog/searchPublicOrders.do")
	ResponseDto<AllOrderSDto> searchPublicOrders(@RequestBody OrderStatusDealDto orderStatusDealDto,@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据请求退款订单号查询退款订单信息
	 * @param bizSysId
	 * @param reqRefOrdId
	 * @param bizUsrId
	 * @return
	 */
	@RequestMapping("/refordlog/selectRefundLogByReqRef.do")
	ResponseDto<RefOrdLog> selectRefundLogByReqRef(@RequestParam(value = "bizSysId")String bizSysId, @RequestParam(value = "reqRefOrdId")String reqRefOrdId,@RequestParam(value = "bizUsrId") String bizUsrId);

	/**
	 * 查询所有已超时而未更新订单状态的订单
	 * @return
	 */
	@RequestMapping("/ordLog/selectAndUpdateOverTimeOrders.do")
	ResponseDto selectAndUpdateOverTimeOrders(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据退款业务流水号查询退款流水
	 * @param refOrdId
	 * @param from
	 * @return
	 */
	@RequestMapping("/refordlog/selectRefOrdLogByRefOrdId.do")
	ResponseDto<RefOrdLog> selectRefOrdLogByRefOrdId(@RequestParam(value = "refOrdId")String refOrdId,@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 更新退款流水中的记账状态
	 * @param refOrdLog
	 * @param from
	 * @return
	 */
	@RequestMapping("/refordlog/updateRefundOrdersAcctStatus.do")
	ResponseDto updateRefundOrdersAcctStatus(@RequestBody RefOrdLog refOrdLog,@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 计算并统计订单相关手续费
	 * @param ordLog
	 * @param costRate
	 * @return
	 */
	@RequestMapping("/ordLog/dealOrdersFeeAmt.do")
    ResponseDto dealOrdersFeeAmt(@RequestBody OrdLog ordLog, @RequestParam(value = "costRate")String costRate);

	/**
	 * 更新主订单信息
	 * @param ordLog
	 * @return
	 */
	@PostMapping("/ordLog/updateOrderSendMessageFlag.do")
    ResponseDto updateOrderSendMessageFlag(@RequestBody OrdLog ordLog,@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 查询指定状态的订单列表
	 * @param status
	 * @return
	 */
	@RequestMapping("/ordLog/selectOrdLogsByTxnStatus.do")
    ResponseDto<List<OrdLog>> selectOrdLogsByTxnStatus(@RequestParam("status") String status);

	/**
	 * 更新商户订单中的记账状态
	 * @param orderStatusDealDto
	 * @param from
	 * @return
	 */
	@RequestMapping("/ordLog/updateOrdersAcctStatus.do")
    ResponseDto updateOrdersAcctStatus(@RequestBody OrderStatusDealDto orderStatusDealDto,@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据确认结算请求流水号查询担保交易确认流水
	 * @param reqConfirmId
	 * @return
	 */
	@RequestMapping("/guaranteeconfirmlog/selectGuaranteeLogByReq.do")
    ResponseDto<GuaranteeConfirmLog> selectGuaranteeLogByReq(@RequestParam("reqConfirmId") String reqConfirmId);

	/**
	 * 创建担保确认交易流水
	 * @param guaranteeConfirmLog
	 * @return
	 */
	@RequestMapping("/guaranteeconfirmlog/saveGuaranteeConfirmLog.do")
	ResponseDto saveGuaranteeConfirmLog(@RequestBody GuaranteeConfirmLog guaranteeConfirmLog);

	/**
	 * 根据日期统计交易报表
	 * @param lastDay
	 * @return
	 */
	@RequestMapping("/tradestatistics/createReport.do")
	ResponseDto dealTradeStatistics(@RequestParam("lastDay") String lastDay);

	/**
	 * 更新商户订单信息
	 * @param mchOrdLog
	 * @return
	 */
	@PostMapping("/mchordlog/updateMchOrderSendMessageFlag.do")
	ResponseDto updateMchOrderSendMessageFlag(@RequestBody MchOrdLog mchOrdLog,@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 查询退款订单流水
	 * @param bizSysId
	 * @param merChantId
	 * @param reqRefOrdId
	 * @param from
	 * @return
	 */
	@RequestMapping("/refordlog/selectRefOrdLogByReqRefOrdId.do")
	ResponseDto<RefOrdLog> selectRefOrdLogByReqRefOrdId(@RequestParam("bizSysId") String bizSysId,@RequestParam("merChantId") String merChantId,@RequestParam("reqRefOrdId") String reqRefOrdId, @RequestHeader(SecurityConstants.FROM) String from);


	/**
	 * 根据最新更新时间查询商户线上渠道支付流水
	 *
	 * @param bizSysId
	 * @param chnReqPayOrdId
	 * @param gateChnId
	 * @return
	 */
	@RequestMapping("/mchOrdOnlinePayChnLog/findNewMchOrdOnlinePayChnLogsByChnReqPayOrdId.do")
	ResponseDto<List<MchOrdOnlinePayChnLog>> findNewMchOrdOnlinePayChnLogsByChnReqPayOrdId(@RequestParam(value = "bizSysId") String bizSysId, @RequestParam(value = "chnReqPayOrdId") String chnReqPayOrdId,@RequestParam(value = "gateChnId") String gateChnId);


	/**
	 * 根据主订单信息查询商户单中的网关渠道编号
	 * @param bizSysId
	 * @param mchPayOrdId
	 * @return
	 */
	@RequestMapping("/mchordlog/selectMchOrdLogGateChnIdByMasterOrdId.do")
	ResponseDto<String> selectMchOrdLogGateChnIdByMasterOrdId(@RequestParam(value = "bizSysId") String bizSysId, @RequestParam(value = "mchPayOrdId") String mchPayOrdId);

	/**
	 * 批量更新商户线上渠道支付订单
	 * @param mchOrdOnlinePayChnLogList
	 * @return
	 */
	@RequestMapping("/mchOrdOnlinePayChnLog/updateMchOrdOnlinePayChnLogs.do")
	ResponseDto updateMchOrdOnlinePayChnLogs( @RequestBody List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList);

	/**
	 * 根据渠道请求支付订单号查询主订单信息
	 * @param chnReqPayOrdId
	 * @return
	 */
	@RequestMapping("/ordLog/selectOrdLogByChnReqOrdId.do")
	ResponseDto<OrdLog> selectOrdLogByChnReqOrdId(@RequestParam(value = "chnReqPayOrdId") String chnReqPayOrdId);

	/**
	 * 更新退款订单信息
	 * @param refOrdLog
	 * @return
	 */
	@RequestMapping("/refordlog/updateRefOrders.do")
	ResponseDto updateRefOrders(@RequestBody RefOrdLog refOrdLog ,@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据退款交易状态查询退款订单流水列表
	 * @param txnStatus
	 * @param acctStatus
	 * @param from
	 * @return
	 */
	@RequestMapping("/refordlog/queryRefOrdersByStatus.do")
	ResponseDto<List<RefOrdLog>> queryRefOrdersByStatus(@RequestParam(value = "txnStatus") String txnStatus,@RequestParam(value = "acctStatus") String acctStatus,@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 更新记账失败情况下的退款流水信息
	 * @param refOrdLog
	 * @param from
	 * @return
	 */
	@RequestMapping("/refordlog/updateErrRefOrders.do")
	ResponseDto updateErrRefOrders(@RequestBody RefOrdLog refOrdLog,@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 获取业务系统提现手续费配置
	 * @param bizSysId
	 * @param feeType A-交易、B-提现
	 * @param from
	 * @return
	 */
	@RequestMapping("/feebizsysconf/findFeeBizSysConf.do")
	R findFeeBizSysConf(@RequestParam(value = "bizSysId") String bizSysId,
						@RequestParam(value = "type") String type,
						@RequestParam(value = "feeType") String feeType,
						@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据退款记账状态查询退款订单流水列表
	 * @param acctStatus
	 * @param from
	 * @return
	 */
	@RequestMapping("/refordlog/queryRefOrdersByAcctStatus.do")
	ResponseDto<List<RefOrdLog>> queryRefOrdersByAcctStatus(@RequestParam(value = "acctStatus") String acctStatus,@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 更新对账结果
	 * @param refOrdLog
	 * @param from
	 * @return
	 */
	@RequestMapping("/refordlog/updateChkResult.do")
	R updateRefOrdLog(@RequestBody List<RefOrdLog> refOrdLog, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 更新对账结果
	 * @param OrdLog
	 * @param from
	 * @return
	 */
	@RequestMapping("/ordlog/updateChkResult.do")
	R updateOrdLog(@RequestBody List<OrdLog> OrdLog, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 获取对账日业务系统下产生交易的所有收款商户
	 * @param bizSysId
	 * @param txnDate
	 * @param from
	 * @return
	 */
	@PostMapping("/mchordlog/queryMerchant.do")
	R queryMerchant(@RequestParam(value="bizSysId") String bizSysId, @RequestParam(value="txnDate") String txnDate, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 统计商户订单数据量
	 * @param bizSysId
	 * @param merchantId
	 * @param txnDate
	 * @param from
	 * @return
	 */
	@RequestMapping("/mchordlog/countPayOrder.do")
	R countPayOrder(@RequestParam(value="bizSysId") String bizSysId, @RequestParam(value="merchantId") String merchantId, @RequestParam(value="txnDate") String txnDate, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 分页查询商户订单
	 * @param pageSize
	 * @param startIndex
	 * @param bizSysId
	 * @param txnDate
	 * @param merchantId
	 * @param from
	 * @return
	 */
	@RequestMapping("/mchordlog/pageQueryPayOrder.do")
	R pageQueryPayOrder(@RequestParam("pageSize") int pageSize, @RequestParam("startIndex") int startIndex,
						@RequestParam(value="bizSysId") String bizSysId, @RequestParam(value="merchantId") String merchantId, @RequestParam(value="txnDate") String txnDate, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 统计商户订单数据量
	 * @param bizSysId
	 * @param merchantId
	 * @param txnDate
	 * @param from
	 * @return
	 */
	@RequestMapping("/refordlog/countRefundOrder.do")
	R countRefundOrder(@RequestParam(value="bizSysId") String bizSysId, @RequestParam(value="merchantId") String merchantId, @RequestParam(value="txnDate") String txnDate, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 分页查询商户订单
	 * @param pageSize
	 * @param startIndex
	 * @param bizSysId
	 * @param txnDate
	 * @param merchantId
	 * @param from
	 * @return
	 */
	@RequestMapping("/refordlog/pageQueryRefundOrder.do")
	R pageQueryRefundOrder(@RequestParam("pageSize") int pageSize, @RequestParam("startIndex") int startIndex,
						   @RequestParam(value="bizSysId") String bizSysId, @RequestParam(value="merchantId") String merchantId, @RequestParam(value="txnDate") String txnDate, @RequestHeader(SecurityConstants.FROM) String from);

}
