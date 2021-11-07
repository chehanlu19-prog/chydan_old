package com.sunyard.woopay.service.order.service.Impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.service.order.dto.PayOrderDto;
import com.sunyard.woopay.service.order.dto.RefundOrderDto;
import com.sunyard.woopay.service.order.mapper.OrdLogMapper;
import com.sunyard.woopay.service.order.mapper.RefOrdOnlineLogMapper;
import com.sunyard.woopay.service.order.po.RefOrdOnlineLog;
import com.sunyard.woopay.service.order.service.BoaOrderDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BoaOrderDataServiceImpl implements BoaOrderDataService {

	@Autowired
	private OrdLogMapper ordLogMapper;

	@Autowired
	private RefOrdOnlineLogMapper refOrdOnlineLogMapper;

	/**
	 * 统计支付订单对账总数
	 * @param boaDate
	 * @param gateChnId
	 * @return
	 */
	@Override
	public int countPayOrder(String boaDate, String bizSysId, String gateChnId) {
		return ordLogMapper.selectCount(boaDate,bizSysId, gateChnId);
	}

	/**
	 * 分页查询支付订单记录
	 * @param pageSize
	 * @param start
	 * @param boaDate
	 * @param gateChnId
	 * @return
	 */
	@Override
	public List<PayOrderDto> pageQueryPayOrder(int pageSize, int start, String boaDate, String bizSysId, String gateChnId) {
		return ordLogMapper.pageQueryPayOrder(pageSize, start, boaDate, bizSysId, gateChnId);
	}

	/**
	 * 统计退款订单对账总数
	 * @param boaDate
	 * @param gateChnId
	 * @return
	 */
	@Override
	public int countRefundOrder(String boaDate, String bizSysId, String gateChnId) {
		return refOrdOnlineLogMapper.selectCount(
				Wrappers.<RefOrdOnlineLog>lambdaQuery()
						.eq(RefOrdOnlineLog::getCrtDate, boaDate)
						.eq(RefOrdOnlineLog::getBizSysId, bizSysId)
						.eq(RefOrdOnlineLog::getGateChnId, gateChnId));
	}

	/**
	 * 分页查询退款订单记录
	 * @param pageSize
	 * @param startIndex
	 * @param boaDate
	 * @param gateChnId
	 * @return
	 */
	@Override
	public List<RefundOrderDto> pageQueryRefundOrder(int pageSize, int startIndex,
													 String boaDate, String bizSysId, String gateChnId) {
		return refOrdOnlineLogMapper.pageQueryRefundOrder(pageSize, startIndex, boaDate, bizSysId, gateChnId);
	}
}
