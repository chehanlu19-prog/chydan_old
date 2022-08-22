package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.service.core.api.feign.ChydanCoreFeign;
import com.kuye.chydan.service.core.dto.req.CustNameQueryDto;
import com.kuye.chydan.service.core.dto.resp.CustNameResultDto;
import com.kuye.chydan.service.order.dto.req.SubscribeNotiyReqDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.exchange.dto.SubscribeList;
import com.sunyard.woopay.exchange.dto.SubscribeReqDto;
import com.sunyard.woopay.exchange.dto.SubscribeRespDto;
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
	private ChydanOrderFeign chydanOrderFeign;

	@Autowired(required = false)
	private ChydanCoreFeign coreFeign;


	/**
	 * 订阅通知
	 * @param subscribeDto
	 * @return
	 */
	public ApiRespDto subscribe(SubscribeReqDto subscribeDto){
		/*try {*/
		SubscribeRespDto subscribeRespDto = new SubscribeRespDto();
		//subscribeDto.validateParam();
		List<SubscribeList> subscribeDtoList = subscribeDto.getSubscribeList();
		for(SubscribeList subscribe:subscribeDtoList){
			//subscribe.validateParam();
			if(!"1".equals(subscribe.getSubscribeType()) && !"2".equals(subscribe.getSubscribeType())){
				throw new OrderPayDealException(OrderPayDealError.SUBSCRIBE_FAILD_PARAM_ERROR.getCode(),OrderPayDealError.SUBSCRIBE_FAILD_PARAM_ERROR.getMsg());
			}
			if(!"1".equals(subscribe.getOperationType()) && !"2".equals(subscribe.getOperationType())){
				throw new OrderPayDealException(OrderPayDealError.SUBSCRIBE_FAILD_PARAM_ERROR.getCode(),OrderPayDealError.SUBSCRIBE_FAILD_PARAM_ERROR.getMsg());
			}
			//判断用户是否存在
			com.kuye.chydan.common.core.constant.R<CustNameResultDto> r1 = coreFeign.queryCustNameById(CustNameQueryDto.build(subscribe.getCustomerId()));
			if(null == r1.getData()){
				throw new OrderPayDealException(OrderPayDealError.CUSTOMER_INFO_NOT_FUNDER.getCode(),OrderPayDealError.CUSTOMER_INFO_NOT_FUNDER.getMsg());
			}
		}
		//去信贷中心保存订阅通知
		SubscribeReqDto subscribeReqDto = BeanUtils.copyProperties(subscribeDto, SubscribeReqDto.class);
		subscribeReqDto.setSubscribeList(subscribeDtoList);
		SubscribeNotiyReqDto reqDto = new SubscribeNotiyReqDto();
		BeanUtils.copyProperties(subscribeReqDto,reqDto);
		log.info("订阅通知信贷入参{}"+subscribeReqDto);
		R r = chydanOrderFeign.subscribe(reqDto);
		log.info("订阅通知信贷出参{}"+r.getData());
		if (r.isFail()) {
			throw new OrderPayDealException(OrderPayDealError.SUBSCRIBE_FAILD.getCode(),r.getMsg());
		}
		subscribeRespDto.setResult("S");
		subscribeRespDto.setResultMsg("操作成功");
		return ApiRespDto.success(ResponseDto.successResp(subscribeRespDto));
		/*} catch (Exception e) {
			log.error("订阅通知异常失败！！！", e);
			return ApiRespDto.fail(RespCode.FAIL.value(), e.getMessage());
		}*/
	}

}
