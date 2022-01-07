package com.sunyard.woopay.service.order.manager;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.dto.req.RePayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.RePayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

/**
 * @ClassName: RepayOrderManager
 * @Deescription: 还款订单相关业务
 * @Author: guangw.dang
 * @Date: 2022/1/6 17:33
 * @Version: V1.0
 **/
@Slf4j
@Service
@AllArgsConstructor
public class RepayOrderManager {

	private final OrderLogPayService orderLogPayService;

	/**
	 * 查询还款订单信息
	 *
	 * @param reqDto
	 * @return
	 */
	public R rePayOrderQueryInfo(RePayOrderQueryReqDto reqDto) {
		try {
			log.info("还款订单信息查询入参:{}", JSONUtil.toJsonStr(reqDto));
			if (StringUtils.isEmpty(reqDto.getOrderId()) && StringUtils.isEmpty(reqDto.getOutOrderId())) {
				return R.failed("平台编号和外部订单号不能同时为空！");
			}
			OrderLogPay orderLogPay = orderLogPayService.queryByOrderId(reqDto.getOrderId(), reqDto.getOutOrderId());
			if (orderLogPay == null) {
				return R.failed("未查询到订单信息！");
			}
			int childNum = orderLogPayService.getChildNum(orderLogPay.getOrderId());
			RePayOrderQueryInfoRespDto respDto = orderRespDto(orderLogPay);
			respDto.setSubOrderSize(String.valueOf(childNum));
			log.info("还款订单信息查询出参respDto:{}", respDto);
			return R.ok(respDto);
		} catch (Exception e) {
			log.error("查询订单信息，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	public RePayOrderQueryInfoRespDto orderRespDto(OrderLogPay orderLogPay) {
		RePayOrderQueryInfoRespDto resDto = new RePayOrderQueryInfoRespDto();
		BeanUtils.copyProperties(orderLogPay, resDto);
		resDto.setCreatedTime(orderLogPay.getCreatedTime().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
		resDto.setRequestTime(orderLogPay.getRequestTime().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
		return resDto;
	}
}
