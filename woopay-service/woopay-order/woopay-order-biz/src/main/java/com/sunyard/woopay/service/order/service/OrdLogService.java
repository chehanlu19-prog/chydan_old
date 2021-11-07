package com.sunyard.woopay.service.order.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.exchange.dto.PublicOrderRespDto;
import com.sunyard.woopay.service.order.dto.CashierReq;
import com.sunyard.woopay.service.order.dto.CashierResp;
import com.sunyard.woopay.service.order.dto.PublicOrderDto;
import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.OrdLog;

import java.util.List;

/**
 * @Description 订单相关服务
 * @Author : diao.w
 * @Date : 2021/1/25 14:58
 * @Version : 1.0
 */
public interface OrdLogService extends IService<OrdLog> {


	ResponseDto<OrdLog> findOrderByReqOrderId(String bizSysId,String reqOrdId);

	Page<OrdLog> listAll(Page page, QueryWrapper queryWrapper);

	boolean removeById(String id);

	ResponseDto<PublicOrderRespDto> updateOrderPayEndTime(PublicOrderDto publicOrderDto);

	ResponseDto<CashierResp> init(CashierReq cashierReq);

    ResponseDto<Integer> updateOrderStatus(String id, String txnStatus,String gateBankId);


    ResponseDto<List<MchOrdLog>> findMchOrdById(String masterOrdId);


	int insert(OrdLog ordLog);

	OrdLog selectOrdLog(String bizSysId, String reqOrdId, String payOrdId);

    List<OrdLog> selectOrdLogsByTxnStatus(String status);

	OrdLog selectOrdLogByChnReqOrdId(String chnReqPayOrdId);

    int updateOrderSendMessageFlag(OrdLog ordLog);

    R updateChkResult(List<OrdLog> ordLogs);
}
