package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.common.core.constant.Rresult;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.core.api.feign.ChydanNewCoreFeign;
import com.kuye.chydan.service.core.dto.customer.req.CustQueryReqDto;
import com.kuye.chydan.service.core.dto.customer.resp.CustQueryRespDto;
import com.kuye.chydan.service.order.dto.req.SubscribeNotiyReqDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.exchange.dto.SubscribeList;
import com.sunyard.woopay.exchange.dto.SubscribeReqDto;
import com.sunyard.woopay.exchange.dto.SubscribeRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.util.CopyUtil;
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
	private ChydanOrderFeign chydanOrderFeign;

	@Autowired(required = false)
	private ChydanNewCoreFeign chydanNewCoreFeign;

	/**
	 * 订阅通知
	 * @param subscribeDto
	 * @return
	 */
	public NewApiRespDto subscribe(SubscribeReqDto subscribeDto){
		SubscribeRespDto subscribeRespDto = new SubscribeRespDto();
		List<SubscribeList> subscribeDtoList = subscribeDto.getSubscribeList();
		for(SubscribeList subscribe:subscribeDtoList){
			if(!"1".equals(subscribe.getSubscribeType()) && !"2".equals(subscribe.getSubscribeType())){
				throw new OrderPayDealException(OrderPayDealError.SUBSCRIBE_FAILD_PARAM_ERROR.getCode(),OrderPayDealError.SUBSCRIBE_FAILD_PARAM_ERROR.getMsg());
			}
			if(!"1".equals(subscribe.getOperationType()) && !"2".equals(subscribe.getOperationType())){
				throw new OrderPayDealException(OrderPayDealError.SUBSCRIBE_FAILD_PARAM_ERROR.getCode(),OrderPayDealError.SUBSCRIBE_FAILD_PARAM_ERROR.getMsg());
			}
			//判断用户是否存在
			CustQueryReqDto custQueryReqDto = new CustQueryReqDto();
			custQueryReqDto.setCustomerId(subscribe.getCustomerId());
			Rresult<CustQueryRespDto> r1 = chydanNewCoreFeign.getCust(custQueryReqDto, SecurityConstants.FROM_IN);
			if(r1.isFail() || null == r1.getData()){
				throw new OrderPayDealException(OrderPayDealError.CUSTOMER_INFO_NOT_FUNDER.getCode(),OrderPayDealError.CUSTOMER_INFO_NOT_FUNDER.getMsg());
			}
		}
		//去信贷中心保存订阅通知
		SubscribeNotiyReqDto subscribeReqDto = BeanUtils.copyProperties(subscribeDto, SubscribeNotiyReqDto.class);
		List<com.kuye.chydan.service.order.dto.common.SubscribeList> list = CopyUtil.copyList(subscribeDtoList, com.kuye.chydan.service.order.dto.common.SubscribeList::new);
		subscribeReqDto.setSubscribeList(list);
		log.info("订阅通知信贷入参{}"+subscribeReqDto);
		SingleResponse r = chydanOrderFeign.subscribe(subscribeReqDto);
		log.info("订阅通知信贷出参{}"+r.getData());
		if (!r.isSuccess()) {
			throw new OrderPayDealException(OrderPayDealError.SUBSCRIBE_FAILD.getCode(),r.getErrMessage());
		}
		subscribeRespDto.setResult("S");
		subscribeRespDto.setResultMsg("操作成功");
		return NewApiRespDto.success(NewResponseDto.successResp(subscribeRespDto));
	}
}
