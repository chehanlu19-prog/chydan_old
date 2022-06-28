package com.sunyard.woopay.exchange.service.Impl;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.po.ElecBookPo;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.manager.AdjustManage;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.BookQueryReqDto;
import com.sunyard.woopay.service.account.dto.resp.BookQueryRespDto;
import com.sunyard.woopay.service.order.dto.req.AdjustCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.AdjustDto;
import com.sunyard.woopay.service.order.dto.req.PayOrdQryBatchReqDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoListRespDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * @Description 还款订单调整
 * @Author : zyf
 * @Date : 2021/11/26 17:20
 * @Version : 1.0
 */
@Slf4j
@Service("orderRepayAdjustService")
public class OrderRepayAdjustServiceImpl extends AbstractCommonReqService<OrderAdjustReqDto> {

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
			return ApiRespDto.fail("F",result.getMsg());
		}
		OrderLogPay orderLogPayDto = (OrderLogPay)result.getData();
		//校验订单调整信息
		String prntRepayOrderId = reqContentDto.getOrderId();
		reqContentDto.setOrderId(orderLogPayDto.getOrderId());
		ResponseDto responseDto=adjustManage.execute(reqContentDto);
		if(responseDto.getCode().equals(RespCode.SUCCESS.code())){
			MkAdjustRespDto mkAdjustRespDto=(MkAdjustRespDto) responseDto.getBizContent();
			if(!mkAdjustRespDto.getResult().equals("S")){
				return ApiRespDto.success(responseDto);
			}
		}else {
			responseDto.setSubCode("40001");
			responseDto.setSubMsg("还款营销处理异常");
			return ApiRespDto.success(responseDto);
		}
		//还原请求参数的父还款订单号
		reqContentDto.setOrderId(prntRepayOrderId);
		Map<String,BigDecimal> map = new HashMap<>();//构建一个<机构号、营销总金额>的map，检查营销账户是否充足
		List<OrderAdjustDto> orderAdjustList = reqContentDto.getAdjustList();
		List<ActualAdjustDto> actualAdjustDtoList = new ArrayList<>();
		BigDecimal allAmtSum = new BigDecimal(0);//调整列表中调整支付总金额的总和
		for(OrderAdjustDto adjustDto : orderAdjustList){
			//校验订单调整信息
			R<ElecBookPo> r = accountServiceFeign.findOne(adjustDto.getOutAcctNo(), AcctBookTypeEnum.MKT_BOOK.getCode(), SecurityConstants.FROM_IN);
			if(r.isFail()){
				return ApiRespDto.fail("F",r.getMsg());
			}
			if(r.getData()==null){
				return ApiRespDto.fail("F","该出账账簿号不存在");
			}
			if(new BigDecimal(adjustDto.getAdjustAmt()).compareTo(new BigDecimal(0))<=0){
				return ApiRespDto.fail("F","调整金额必须大于0");
			}
			//校验营销所属商户与订单商户是否相同
			if(r.getData().getBlngSrcTp().equals(BlngSrcTpEnum.MERCHANT.getCode())){
				//查询子订单信息
				PayOrdQryBatchReqDto payOrdQryBatchReqDto = new PayOrdQryBatchReqDto();
				payOrdQryBatchReqDto.setPrntOrderId(orderLogPayDto.getOrderId());
				R r1 = woopayOrderFeign.payOrderQueryBatch(payOrdQryBatchReqDto);
				if(r1.isFail()){
					return ApiRespDto.fail("F","还款订单查询异常");
				}
				PayOrderQueryInfoListRespDto orderLogPayListDto = ConvertUtils.convertData(r1.getData(),PayOrderQueryInfoListRespDto.class);
				List<PayOrderQueryInfoRespDto> orderLogPayList = orderLogPayListDto.getPayOrderQueryInfoRespDtoList();
				if(orderLogPayList.size() < 2){
					return ApiRespDto.fail("F","还款订单生成异常");
				}
				for(PayOrderQueryInfoRespDto p : orderLogPayList){
					//比较子订单的商户编号与营销户的商户编号
					if(!p.getOrderId().equals(p.getPrntOrderId()) && !r.getData().getBlngSrcId().equals(p.getMerchantId())){
						return ApiRespDto.fail("F","营销账户所属商户与订单商户不符");
					}
				}
			}
			if(!r.getData().getBlngSrcTp().equals(BlngSrcTpEnum.MERCHANT.getCode()) && !r.getData().getBlngSrcTp().equals(BlngSrcTpEnum.PLATFORM.getCode())){
				return ApiRespDto.fail("F","目前只支持商户和平台的营销调整");
			}
			if(map.containsKey(r.getData().getBlngSrcId())){
				BigDecimal amt = map.get(r.getData().getBlngSrcId());
				map.put(r.getData().getBlngSrcId(),amt.add(new BigDecimal(adjustDto.getAdjustAmt())));
				//return ApiRespDto.fail("F","一个营销账户所属机构，只能有一条营销调整数据");
			}else {
				map.put(r.getData().getBlngSrcId(),new BigDecimal(adjustDto.getAdjustAmt()));
			}
		/*	if(map.size()>2){
				return ApiRespDto.fail("F","目前最多只支持平台和一个商户进行营销调整");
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

		//当订单应付金额减去营销总金额小于0.01时，按出资比例调整营销金额，确保实付金额大于等于0.01
		if(orderLogPayDto.getOrderPayAmt().subtract(allAmtSum).compareTo(new BigDecimal(0.01)) == -1){
			BigDecimal actualAllAdjustAmt = orderLogPayDto.getOrderPayAmt().subtract(new BigDecimal(0.01)).setScale(2,BigDecimal.ROUND_HALF_UP);
			if(actualAdjustDtoList.size()==1){
				ActualAdjustDto actualAdjustDto = actualAdjustDtoList.get(0);
				actualAdjustDto.setActualAdjustAmt(actualAllAdjustAmt);
			}
		/*	if(actualAdjustDtoList.size()==2){
				BigDecimal mAmt = new BigDecimal(0);//商户出资金额
				BigDecimal pAmt = new BigDecimal(0);//平台出资金额
				for(ActualAdjustDto actualAdjustDto : actualAdjustDtoList){
					if(actualAdjustDto.getBlngSrcTp().equals(BlngSrcTpEnum.MERCHANT.getCode())){
						mAmt = actualAdjustDto.getAdjustMktAmt();
					}else {
						pAmt = actualAdjustDto.getAdjustMktAmt();
					}
				}
				mAmt = mAmt.multiply(actualAllAdjustAmt).divide(mAmt.add(pAmt),2, BigDecimal.ROUND_DOWN);
				pAmt = actualAllAdjustAmt.subtract(mAmt);
				for(ActualAdjustDto actualAdjustDto : actualAdjustDtoList){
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
				return ApiRespDto.fail("F",bookQueryRespDtoR.getMsg());
			}
			if(!bookQueryRespDtoR.getData().getStatus().equals(AcctBookStatusEnum.NORMAL.getCode())){
				return ApiRespDto.fail("F","营销账簿状态异常");
			}
			if(bookQueryRespDtoR.getData().getFreezeAmt().compareTo(entry.getValue())==-1){
				return ApiRespDto.fail("F","营销账户余额不足");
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
		R r = woopayOrderFeign.repayAdjustCreate(reqDto);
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
//		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
//		payOrderQueryReqDto.setOrderId(reqContentDto.getOrderId());
//		R r = woopayOrderFeign.payOrderQueryInfo(payOrderQueryReqDto);
//		log.info("订单服务查询结果：【{}】", r);
//		if(r.isFail()){
//			return r;
//		}
//		PayOrderQueryInfoRespDto orderLogPayRespDto = ConvertUtils.convertData(r.getData(), PayOrderQueryInfoRespDto.class);
//		log.info("收到订单服务返回的支付订单信息：【{}】", JSONObject.toJSON(orderLogPayRespDto));
		log.info("查询并遍历子订单信息");
		PayOrdQryBatchReqDto payOrdQryBatchReqDto = new PayOrdQryBatchReqDto();
		payOrdQryBatchReqDto.setPrntOrderId(reqContentDto.getOrderId());
		R r3 = woopayOrderFeign.payOrderQueryBatch(payOrdQryBatchReqDto);
		log.info("获取到的子支付订单信息：【{}】", r3.getData());
		if(r3.isFail() || null == r3.getData()){
			return r3;
		}
		PayOrderQueryInfoListRespDto orderLogPayListDto = ConvertUtils.convertData(r3.getData(),PayOrderQueryInfoListRespDto.class);
		List<PayOrderQueryInfoRespDto> orderLogPayList = orderLogPayListDto.getPayOrderQueryInfoRespDtoList();
		if(orderLogPayList.size()>2){
			return R.failed("只允许单笔还款订单营销");
		}
		OrderLogPay logPay = new OrderLogPay();
		for(PayOrderQueryInfoRespDto orderLogPay : orderLogPayList) {
			if(orderLogPay.getPrntOrderId().equals(orderLogPay.getOrderId())){
				continue;
			}
			BeanUtils.copyProperties(orderLogPay,logPay);
			if(!orderLogPay.getOrderStatus().equals(OrderStatusEnum.WAIT_PAY.getCode())){
				return R.failed("该订单为非可调整状态");
			}
			if(!orderLogPay.getBizType().equals(BizTypeEnum.REPAY.getCode())){
				return R.failed("该接口只支持还款订单的营销调整！");
			}
		}
		return R.ok(logPay);
	}


}
