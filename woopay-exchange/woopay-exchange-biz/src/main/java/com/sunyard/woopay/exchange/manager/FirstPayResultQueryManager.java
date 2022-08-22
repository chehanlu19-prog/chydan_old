package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.FirstPayResultQueryReq;
import com.kuye.chydan.service.order.dto.resp.FirstPayResultQueryRes;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.exchange.dto.FirstPayResultQueryReqDto;
import com.sunyard.woopay.exchange.dto.FirstPayResultQueryResDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description:首款支付结果查询
 * @author: ali.lv
 * @create: 2022/8/16 5:22 下午
 **/
@Slf4j
@Service
public class FirstPayResultQueryManager {

	@Autowired(required = false)
	private ChydanOrderFeign chydanOrderFeign;

	public NewApiRespDto firstPayResultQuery(FirstPayResultQueryReqDto req){
		//校验参数
		req.validateParam();
		FirstPayResultQueryResDto firstPayResultQueryResDto = new FirstPayResultQueryResDto();
		//查询订单信息
		R resDto = chydanOrderFeign.firstPayResultQuery(FirstPayResultQueryReq.build(req.getOrderId()));
		if(resDto.isFail()){
			firstPayResultQueryResDto.setResult(BizDealError.ORDER_QUERY_ERROR.getCode());
			firstPayResultQueryResDto.setResultMsg(resDto.getMsg());
			return NewApiRespDto.success(NewResponseDto.successResp(firstPayResultQueryResDto));
		}
		FirstPayResultQueryRes firstPayResultQueryRes  = ConvertUtils.convertData(resDto.getData(),FirstPayResultQueryRes.class);
		BeanUtils.copyProperties(firstPayResultQueryRes,firstPayResultQueryResDto);
		log.info("首款支付结果查询出参{}",firstPayResultQueryResDto);
		return NewApiRespDto.success(NewResponseDto.successResp(firstPayResultQueryResDto));
	}

}
