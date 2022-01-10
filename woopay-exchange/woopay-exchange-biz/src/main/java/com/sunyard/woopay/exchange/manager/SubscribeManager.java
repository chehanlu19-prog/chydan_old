package com.sunyard.woopay.exchange.manager;

import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.SubscribeList;
import com.sunyard.woopay.credit.dto.req.SubscribeReqDto;
import com.sunyard.woopay.exchange.dto.SubscribeDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description:
 * @author: ali.lv
 * @create: 2022/1/7 3:03 下午
 **/
@Slf4j
@Service
public class SubscribeManager {

	@Autowired(required = false)
	private IntoFeign intoFeign;


	/**
	 * 订阅通知
	 * @param subscribeDto
	 * @return
	 */
	public ApiRespDto subscribe(SubscribeDto subscribeDto){
		try {
			subscribeDto.validateParam();
			List<SubscribeList> subscribeDtoList = subscribeDto.getSubscribeList();
			//去信贷中心保存订阅通知
			SubscribeReqDto subscribeReqDto = BeanUtils.copyProperties(subscribeDto,SubscribeReqDto.class);
			subscribeReqDto.setSubscribeList(subscribeDtoList);
			log.info("订阅通知信贷入参{}"+subscribeReqDto);
			R r = intoFeign.subscribe(subscribeReqDto);
			log.info("订阅通知信贷出参{}"+r.getData());
			if (r.isFail()) {
				throw new OrderPayDealException(OrderPayDealError.SUBSCRIBE_FAILD.getCode(),r.getMsg());
			}
			return ApiRespDto.success();
		} catch (Exception e) {
			log.error("订阅通知异常失败！！！", e);
			return ApiRespDto.fail(RespCode.FAIL.value(), e.getMessage());
		}
	}

}
