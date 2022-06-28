package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.data.po.ElecBookPo;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.manager.AdjustManage;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.BookQueryReqDto;
import com.sunyard.woopay.service.account.dto.resp.BookQueryRespDto;
import com.sunyard.woopay.service.order.dto.req.AdjustCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.AdjustDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * @Description 支付订单调整
 * @Author : zyf
 * @Date : 2021/11/26 17:20
 * @Version : 1.0
 */
@Slf4j
@Service("orderAdjustService")
public class OrderAdjustServiceImpl extends AbstractCommonReqService<OrderAdjustReqDto> {

	@Autowired(required = false)
	private WoopayOrderFeign woopayOrderFeign;

	@Autowired(required = false)
	private AccountServiceFeign accountServiceFeign;

	@Autowired
	private AdjustManage adjustManage;

	@Override
	public void bizValidate(ApiReqDto request, OrderAdjustReqDto reqContentDto, Map<String, Object> context) {

	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, OrderAdjustReqDto reqContentDto, Map<String, Object> context) {
		OrderAdjustRespDto orderAdjustRespDto = new OrderAdjustRespDto();
		//校验支付订单信息
		R result= validateOrderInfo(reqContentDto);
		if(result.isFail()){
			return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(String.valueOf(result.getCode()), result.getMsg())));
		}
		PayOrderQueryInfoRespDto orderLogPayDto = (PayOrderQueryInfoRespDto)result.getData();
		// TODO 校验订单调整信息
		ResponseDto responseDto=adjustManage.execute(reqContentDto);
		if(responseDto.getCode().equals(RespCode.SUCCESS.code())){
			MkAdjustRespDto mkAdjustRespDto=(MkAdjustRespDto) responseDto.getBizContent();
			if(!mkAdjustRespDto.getResult().equals("S")){
				return ApiRespDto.success(responseDto);
			}
		}else {
			responseDto.setSubCode("40001");
			responseDto.setSubMsg("支付营销处理异常");
			return ApiRespDto.success(responseDto);
		}

		Map<String,BigDecimal> map = new HashMap<>();//构建一个<机构号、营销总金额>的map，检查营销账户是否充足
		List<OrderAdjustDto> orderAdjustList = reqContentDto.getAdjustList();
		List<ActualAdjustDto> actualAdjustDtoList = new ArrayList<>();
		BigDecimal allAmtSum = new BigDecimal(0);//调整列表中调整支付总金额的总和
		for(OrderAdjustDto adjustDto : orderAdjustList){
			//校验订单调整信息
			R<ElecBookPo> r = accountServiceFeign.findOne(adjustDto.getOutAcctNo(), AcctBookTypeEnum.MKT_BOOK.getCode(), SecurityConstants.FROM_IN);
			if(r.isFail() || r.getData()==null){
				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.ACCT_OUT_NO_NO_ERROR.getCode(), BizDealError.ACCT_OUT_NO_NO_ERROR.getMsg())));
			}
			if(new BigDecimal(adjustDto.getAdjustAmt()).compareTo(new BigDecimal(0))<=0){
				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.ADJUST_AMOUNT_ILLEGEL.getCode(), BizDealError.ADJUST_AMOUNT_ILLEGEL.getMsg())));
			}
			if(r.getData().getBlngSrcTp().equals(BlngSrcTpEnum.MERCHANT.getCode()) && !r.getData().getBlngSrcId().equals(orderLogPayDto.getMerchantId())){
				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.ACCT_OUT_NO_MCH_ERROR.getCode(), BizDealError.ACCT_OUT_NO_MCH_ERROR.getMsg())));
			}
			if(!r.getData().getBlngSrcTp().equals(BlngSrcTpEnum.MERCHANT.getCode()) && !r.getData().getBlngSrcTp().equals(BlngSrcTpEnum.PLATFORM.getCode())){
				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.ACCT_OUT_NOT_ILLEGEL.getCode(), BizDealError.ACCT_OUT_NOT_ILLEGEL.getMsg())));
			}
			if(map.containsKey(r.getData().getBlngSrcId())){
				BigDecimal amt = map.get(r.getData().getBlngSrcId());
				map.put(r.getData().getBlngSrcId(),amt.add(new BigDecimal(adjustDto.getAdjustAmt())));
				//return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.ACCT_OUT_TOO_MUCH_ILLEGEL.getCode(), BizDealError.ACCT_OUT_TOO_MUCH_ILLEGEL.getMsg())));
			}else {
				map.put(r.getData().getBlngSrcId(),new BigDecimal(adjustDto.getAdjustAmt()));
			}
		/*	if(map.size()>2){
				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.ADJUST_TOO_MANY.getCode(), BizDealError.ADJUST_TOO_MANY.getMsg())));
			}*/
			//生成营销总金额和实际营销调整信息
			allAmtSum = allAmtSum.add(new BigDecimal(adjustDto.getAdjustAmt()));
			ActualAdjustDto actualAdjustDto = new ActualAdjustDto();
			actualAdjustDto.setAdjustMktId(adjustDto.getAdjustMktId());
			actualAdjustDto.setAdjustMktAmt(new BigDecimal(adjustDto.getAdjustAmt()));
			actualAdjustDto.setOutAcctNo(adjustDto.getOutAcctNo());
			actualAdjustDto.setBlngSrcTp(r.getData().getBlngSrcTp());
			actualAdjustDto.setBlngSrcId(r.getData().getBlngSrcId());
			actualAdjustDtoList.add(actualAdjustDto);
		}

		//当订单总金额减去营销总金额小于0.04时，按出资比例调整营销金额，确保支付订单可分期
		if(orderLogPayDto.getOrderSumAmt().subtract(allAmtSum).compareTo(new BigDecimal(0.04)) == -1){
			BigDecimal actualAllAdjustAmt = orderLogPayDto.getOrderSumAmt().subtract(new BigDecimal(0.04)).setScale(2,BigDecimal.ROUND_HALF_UP);
			if(actualAdjustDtoList.size()==1){
				ActualAdjustDto actualAdjustDto = actualAdjustDtoList.get(0);
				actualAdjustDto.setActualAdjustAmt(actualAllAdjustAmt);
			}
			/*if(actualAdjustDtoList.size()>=2){
				BigDecimal mAmt = new BigDecimal(0);//商户出资金额
				BigDecimal pAmt = new BigDecimal(0);//平台出资金额
				for(ActualAdjustDto actualAdjustDto : actualAdjustDtoList){
					if(actualAdjustDto.getBlngSrcTp().equals(BlngSrcTpEnum.MERCHANT.getCode())){
						mAmt = mAmt.add(actualAdjustDto.getAdjustMktAmt());
					}else {
						pAmt = pAmt.add(actualAdjustDto.getAdjustMktAmt());
					}
				}*/
	/*			mAmt = mAmt.multiply(actualAllAdjustAmt).divide(mAmt.add(pAmt),2, BigDecimal.ROUND_DOWN);
				pAmt = actualAllAdjustAmt.subtract(mAmt);*/
			/*	for(ActualAdjustDto actualAdjustDto : actualAdjustDtoList){
					if(actualAdjustDto.getBlngSrcTp().equals(BlngSrcTpEnum.MERCHANT.getCode())){
						actualAdjustDto.setActualAdjustAmt(mAmt);
					}else {
						actualAdjustDto.setActualAdjustAmt(pAmt);
					}
				}
			}*/
			if(actualAdjustDtoList.size()>=2){
				actualAdjustDtoList.sort(Comparator.comparing(ActualAdjustDto::getAdjustMktAmt).reversed());
				BigDecimal adjustAmt = BigDecimal.ZERO;
				BigDecimal overAmt = BigDecimal.ZERO;
				for(ActualAdjustDto actualAdjustDto : actualAdjustDtoList){
					if(actualAdjustDto.getAdjustMktAmt().compareTo(actualAllAdjustAmt)==1){
						return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("", "单笔营销金额不能超过订单总金额！")));
					}

					if(actualAllAdjustAmt.subtract(overAmt).compareTo(BigDecimal.ZERO)<1){
						return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("", "订单总金额已优惠为最低金额，该营销券无法使用！")));
					}
					if(actualAdjustDto.getAdjustMktAmt().compareTo(actualAllAdjustAmt.subtract(overAmt))< 1){
						adjustAmt = actualAdjustDto.getAdjustMktAmt();
					}else{
						adjustAmt = actualAllAdjustAmt.subtract(overAmt);
					}
					overAmt = overAmt.add(adjustAmt);
					actualAdjustDto.setActualAdjustAmt(adjustAmt);
				}
			}
		}else {
			for(ActualAdjustDto actualAdjustDto : actualAdjustDtoList){
				actualAdjustDto.setActualAdjustAmt(actualAdjustDto.getAdjustMktAmt());
			}
		}


		//检查营销账户是否充足
		for (Map.Entry<String, BigDecimal> entry : map.entrySet()) {
			log.info("查询该机构的营销账簿信息");
			BookQueryReqDto bookQueryReqDto = new BookQueryReqDto();
			bookQueryReqDto.setBlngSrcId(entry.getKey());
			bookQueryReqDto.setBookType(AcctBookTypeEnum.MKT_BOOK.getCode());
			R<BookQueryRespDto> bookQueryRespDtoR = accountServiceFeign.findElecBook(bookQueryReqDto, SecurityConstants.FROM_IN);
			if(bookQueryRespDtoR.isFail()){
				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.ACCT_OUT_NO_NO_ERROR.getCode(), BizDealError.ACCT_OUT_NO_NO_ERROR.getMsg())));
			}
			if(!bookQueryRespDtoR.getData().getStatus().equals(AcctBookStatusEnum.NORMAL.getCode())){
				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.ACCT_NO_STATUS_ERROR.getCode(), BizDealError.ACCT_NO_STATUS_ERROR.getMsg())));
			}
//			if(bookQueryRespDtoR.getData().getUsableAmt().compareTo(entry.getValue())==-1){
//				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.ACCT_ELEC_USABLED_AMT_ERROR.getCode(), BizDealError.ACCT_ELEC_USABLED_AMT_ERROR.getMsg())));
//			}
			//TODO 改为调整营销账簿冻结余额
			if(bookQueryRespDtoR.getData().getFreezeAmt().compareTo(entry.getValue())==-1){
				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.ACCT_ELEC_USABLED_AMT_ERROR.getCode(), BizDealError.ACCT_ELEC_USABLED_AMT_ERROR.getMsg())));
			}
		}

		//去订单中心记录订单调整信息
		AdjustCreateReqDto reqDto = new AdjustCreateReqDto();
		List<AdjustDto> list = new ArrayList<>();
		for(ActualAdjustDto actualAdjustDto : actualAdjustDtoList){
			AdjustDto adjustDto = new AdjustDto();
			adjustDto.setAdjustSource("00");//调整流水源-00营销活动
			adjustDto.setAdjustMktId(actualAdjustDto.getAdjustMktId());
			adjustDto.setAdjustAmt(actualAdjustDto.getActualAdjustAmt());
			adjustDto.setAdjustMktAmt(String.valueOf(actualAdjustDto.getAdjustMktAmt()));//调整流水调整值--营销券的金额
			adjustDto.setOutAcctNo(actualAdjustDto.getOutAcctNo());
			adjustDto.setAdjustDrctn("0");//调整方向：0-减
			list.add(adjustDto);
		}
		reqDto.setOrderId(reqContentDto.getOrderId());
		reqDto.setAdjustList(list);
		R r = woopayOrderFeign.payAdjustCreate(reqDto);
		//生成返回信息
		if(r.isFail()){
			orderAdjustRespDto.setResult("F");
			orderAdjustRespDto.setResultMsg(r.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(orderAdjustRespDto));
		}
		orderAdjustRespDto.setResult("S");
		orderAdjustRespDto.setResultMsg("已调整");
		return ApiRespDto.success(ResponseDto.successResp(orderAdjustRespDto));

	}


	/**
	 * 校验支付订单信息
	 */
	private R validateOrderInfo(OrderAdjustReqDto reqContentDto) {
		//查询订单中心的订单信息，校验订单状态为未支付
		log.info("请求订单服务查询支付订单信息：【平台订单号{}】", reqContentDto.getOrderId());
		//查询表中的订单信息
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOrderId(reqContentDto.getOrderId());
		R r = woopayOrderFeign.payOrderQueryInfo(payOrderQueryReqDto);
		log.info("订单服务查询结果：【{}】", r);
		if(r.isFail()){
			return R.failed(BizDealError.ORDER_QUERY_ERROR.getCode(),BizDealError.ORDER_QUERY_ERROR.getMsg());
		}
		PayOrderQueryInfoRespDto orderLogPayRespDto = ConvertUtils.convertData(r.getData(), PayOrderQueryInfoRespDto.class);
		log.info("收到订单服务返回的支付订单信息：【{}】", JSONObject.toJSON(orderLogPayRespDto));
		if(!orderLogPayRespDto.getOrderStatus().equals(OrderStatusEnum.WAIT_PAY.getCode())){
			return R.failed(BizDealError.ORDER_NOT_ADJUST.getCode(),BizDealError.ORDER_NOT_ADJUST.getMsg());
		}
//		if(!orderLogPayRespDto.getBizType().equals(BizTypeEnum.STAGE.getCode())){
//			return R.failed("该接口只支持分期支付订单的营销调整！");
//		}
		return R.ok(orderLogPayRespDto);
	}


}
