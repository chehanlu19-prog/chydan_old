package com.sunyard.woopay.service.core.manager;

import cn.hutool.json.JSONUtil;
import com.codingapi.tx.annotation.TxTransaction;
import com.kuye.chydan.service.core.dto.req.CustomerLoginDto;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.OrderLinkCustomerReq;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ResultCode;
import com.sunyard.woopay.service.core.service.CoreCustomerInfService;
import com.sunyard.woopay.service.core.service.CoreCustomerLoginInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/6/13 15:01
 */

@Service
@Slf4j
public class CustomerManager {

	@Autowired
	private CoreCustomerLoginInfoService customerService;

	@Autowired
	private CoreCustomerInfService coreCustomerInfService;

	@Autowired(required = false)
	private ChydanOrderFeign woopayOrderFeign;


	/**
	 * 用户登录， 记录用户登录信息。
	 * 根据用户编号查询用户基本信息，如果为空，则插入一条记录。
	 * 如果订单号存在，就更新订单信息，主要是将customerId 更新到订单中。
	 *
	 * @param dto
	 * @return
	 */
	@TxTransaction
	@Transactional(rollbackFor = Exception.class)
	public R customerLogin(CustomerLoginDto dto) {
		try {
			if (StringUtils.isEmpty(dto.getOrderId())
					|| StringUtils.isEmpty(dto.getCustomerId())) {
				return R.failed(ResultCode.MISS_PARAM.getCode(), "订单号/用户号不能为空！");
			}
			OrderLinkCustomerReq orderReqDto = new OrderLinkCustomerReq();
			orderReqDto.setOrderId(dto.getOrderId());
			orderReqDto.setCustomerId(dto.getCustomerId());
			orderReqDto.setCustomerName(dto.getCustomerName());
			orderReqDto.setPhoneNumber(dto.getPhoneNumber());
			log.info("订单设置用户id入参：{}", JSONUtil.toJsonStr(orderReqDto));
			woopayOrderFeign.customerOrder(orderReqDto, SecurityConstants.FROM);

			return R.ok();
		} catch (Exception e) {
			log.error("订单用户关联关系异常：{}", e.getMessage());
			return R.failed(ResultCode.FAIL.getCode(), ResultCode.FAIL.getMsg());
		}
	}

}
