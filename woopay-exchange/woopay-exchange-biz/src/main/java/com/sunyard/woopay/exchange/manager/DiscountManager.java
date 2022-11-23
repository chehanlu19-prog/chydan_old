package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.order.dto.req.discount.DiscountListDto;
import com.kuye.chydan.service.order.dto.req.discount.PayDiscountReqDto;
import com.kuye.chydan.service.order.dto.req.discount.RepayDiscountReqDto;
import com.kuye.chydan.service.order.dto.resp.discount.PayDiscountRes;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.exchange.dto.discount.*;
import com.sunyard.woopay.exchange.util.CopyUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;

/**
 * @description:营销调整
 * @author: ali.lv
 * @create: 2022/8/25 3:23 下午
 **/
@Slf4j
@Service
public class DiscountManager {

	@Autowired(required = false)
	private ChydanOrderFeign chydanOrderFeign;

	/**
	 * 首款营销调整
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto payDiscount(DiscountReqDto reqDto){
		reqDto.validateParam();
		PayDiscountResDto payDiscountResDto = new PayDiscountResDto();
		//参数校验
		NewResponseDto newResponseDto = new NewResponseDto();
		PayDiscountReqDto payDiscountReqDto = new PayDiscountReqDto();
		payDiscountReqDto.setOrderId(reqDto.getOrderId());
		HashSet<String> discountDtoSet = new HashSet<>();
		for(DiscountDto discountDto : reqDto.getDiscountList()){
			discountDto.validateParam();
			if(new BigDecimal(discountDto.getDiscountAmt()).compareTo(new BigDecimal(0))<=0){
				newResponseDto.setCode(BizDealError.ADJUST_AMOUNT_ILLEGEL.getCode());
				newResponseDto.setMsg(BizDealError.ADJUST_AMOUNT_ILLEGEL.getMsg());
				return NewApiRespDto.fail(newResponseDto);
			}
			discountDtoSet.add(discountDto.getDiscountType());
		}
		if(discountDtoSet.size() != reqDto.getDiscountList().size()){
			newResponseDto.setCode(BizDealError.CONPOU_VORCHE_ONLY_USE_ONE.getCode());
			newResponseDto.setMsg(BizDealError.CONPOU_VORCHE_ONLY_USE_ONE.getMsg());
			return NewApiRespDto.fail(newResponseDto);
		}
		List<DiscountListDto> discountListDtos = CopyUtil.copyList(reqDto.getDiscountList(),DiscountListDto::new);
		payDiscountReqDto.setDiscountList(discountListDtos);
		SingleResponse<PayDiscountRes> response = chydanOrderFeign.payDiscount(payDiscountReqDto);
		if(!response.isSuccess()){
			if(null != response.getData()){
				PayDiscountRes payDiscountRes = response.getData();
				newResponseDto.setCode(BizDealError.ORDER_MKT_USERD.getCode());
				newResponseDto.setMsg(BizDealError.ORDER_MKT_USERD.getMsg());
				List<DiscountRespListDto> discountRespListDtos = CopyUtil.copyList(payDiscountRes.getDiscountList(),DiscountRespListDto::new);
				payDiscountResDto.setDiscountList(discountRespListDtos);
				return NewApiRespDto.success(NewResponseDto.successResp(payDiscountResDto));
			}else{
				newResponseDto.setCode(response.getErrCode());
				newResponseDto.setMsg(response.getErrMessage());
				return NewApiRespDto.fail(newResponseDto);
			}
		}
		PayDiscountRes payDiscountRes = response.getData();
		List<DiscountRespListDto> discountRespListDtos = CopyUtil.copyList(payDiscountRes.getDiscountList(),DiscountRespListDto::new);
		payDiscountResDto.setDiscountList(discountRespListDtos);
		return NewApiRespDto.success(NewResponseDto.successResp(payDiscountResDto));
	}

	/**
	 * 尾款营销调整
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto repayDiscount(RepayDiscountReq reqDto){
		reqDto.validateParam();
		PayDiscountResDto payDiscountResDto = new PayDiscountResDto();
		//参数校验
		NewResponseDto newResponseDto = new NewResponseDto();
		RepayDiscountReqDto repayDiscountReqDto = new RepayDiscountReqDto();
		repayDiscountReqDto.setRepayOrderId(reqDto.getRepayOrderId());
		if(reqDto.getDiscountList().size()>1){
			newResponseDto.setCode(BizDealError.ONLYONE_ADJUSTED_USED.getCode());
			newResponseDto.setMsg(BizDealError.ONLYONE_ADJUSTED_USED.getMsg());
			return NewApiRespDto.fail(newResponseDto);
		}
		for(DiscountDto discountDto : reqDto.getDiscountList()){
			discountDto.validateParam();
			if(new BigDecimal(discountDto.getDiscountAmt()).compareTo(new BigDecimal(0))<=0){
				newResponseDto.setCode(BizDealError.ADJUST_AMOUNT_ILLEGEL.getCode());
				newResponseDto.setMsg(BizDealError.ADJUST_AMOUNT_ILLEGEL.getMsg());
				return NewApiRespDto.fail(newResponseDto);
			}
			if("vouche".equals(discountDto.getDiscountType())){
				newResponseDto.setCode(BizDealError.REPAY_ADJUST_NOT_USE_VOUCHE.getCode());
				newResponseDto.setMsg(BizDealError.REPAY_ADJUST_NOT_USE_VOUCHE.getMsg());
				return NewApiRespDto.fail(newResponseDto);
			}
		}
		List<DiscountListDto> discountListDtos = CopyUtil.copyList(reqDto.getDiscountList(),DiscountListDto::new);
		repayDiscountReqDto.setDiscountList(discountListDtos);
		SingleResponse<PayDiscountRes> response = chydanOrderFeign.repayDiscount(repayDiscountReqDto);
		if(!response.isSuccess()){
			if(null != response.getData()){
				PayDiscountRes payDiscountRes = response.getData();
				newResponseDto.setCode(BizDealError.ORDER_MKT_USERD.getCode());
				newResponseDto.setMsg(BizDealError.ORDER_MKT_USERD.getMsg());
				List<DiscountRespListDto> discountRespListDtos = CopyUtil.copyList(payDiscountRes.getDiscountList(),DiscountRespListDto::new);
				payDiscountResDto.setDiscountList(discountRespListDtos);
				return NewApiRespDto.success(NewResponseDto.successResp(payDiscountResDto));
			}else{
				newResponseDto.setCode(response.getErrCode());
				newResponseDto.setMsg(response.getErrMessage());
				return NewApiRespDto.fail(newResponseDto);
			}
		}
		PayDiscountRes payDiscountRes = response.getData();
		List<DiscountRespListDto> discountRespListDtos = CopyUtil.copyList(payDiscountRes.getDiscountList(),DiscountRespListDto::new);
		payDiscountResDto.setDiscountList(discountRespListDtos);
		return NewApiRespDto.success(NewResponseDto.successResp(payDiscountResDto));
	}
}
