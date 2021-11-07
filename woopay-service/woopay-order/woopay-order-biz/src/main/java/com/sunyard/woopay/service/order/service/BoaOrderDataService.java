package com.sunyard.woopay.service.order.service;

import com.sunyard.woopay.service.order.dto.PayOrderDto;
import com.sunyard.woopay.service.order.dto.RefundOrderDto;

import java.util.List;

public interface BoaOrderDataService {

	int countPayOrder(String boaDate, String bizSysId, String gateChnId);

	List<PayOrderDto> pageQueryPayOrder(int pageSize, int start, String boaDate, String bizSysId, String gateChnId);

	int countRefundOrder(String boaDate, String bizSysId, String gateChnId);

	List<RefundOrderDto> pageQueryRefundOrder(int pageSize, int startIndex, String boaDate, String bizSysId, String gateChnId);
}
