package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.BizTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.po.ElecBookPo;
import com.sunyard.woopay.exchange.dto.OrderAdjustDto;
import com.sunyard.woopay.exchange.dto.OrderAdjustReqDto;
import com.sunyard.woopay.exchange.dto.OrderAdjustRespDto;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
		PayOrderQueryInfoRespDto orderLogPayDto = (PayOrderQueryInfoRespDto)result.getData();
		//校验订单调整信息
		Map<String,BigDecimal> map = new HashMap<>();//构建一个<机构号、营销总金额>的map，检查营销账户是否充足
		List<OrderAdjustDto> orderAdjustList = reqContentDto.getAdjustList();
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
			if(map.containsKey(r.getData().getBlngSrcId())){
				BigDecimal amt = map.get(r.getData().getBlngSrcId());
				map.put(r.getData().getBlngSrcId(),amt.add(new BigDecimal(adjustDto.getAdjustAmt())));
			}else {
				map.put(r.getData().getBlngSrcId(),new BigDecimal(adjustDto.getAdjustAmt()));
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
			if(bookQueryRespDtoR.getData().getUsableAmt().compareTo(entry.getValue())==-1){
				return ApiRespDto.fail("F","营销账户余额不足");
			}
		}

		//去订单中心记录订单调整信息
		AdjustCreateReqDto reqDto = new AdjustCreateReqDto();
		List<AdjustDto> list = new ArrayList<>();
		for(OrderAdjustDto orderAdjustDto : reqContentDto.getAdjustList()){
			AdjustDto adjustDto = new AdjustDto();
			adjustDto.setAdjustSource("00");//调整流水源-00营销活动
			adjustDto.setAdjustMktId(orderAdjustDto.getAdjustMktId());
			adjustDto.setAdjustAmt(new BigDecimal(orderAdjustDto.getAdjustAmt()));
			adjustDto.setOutAcctNo(orderAdjustDto.getOutAcctNo());
			adjustDto.setAdjustDrctn("0");//调整方向：0-减
			list.add(adjustDto);
		}
		reqDto.setOrderId(reqContentDto.getOrderId());
		reqDto.setAdjustList(list);
		R r = new R();
		if(orderLogPayDto.getBizType().equals(BizTypeEnum.STAGE.getCode())){
			return ApiRespDto.fail("F","该订单并非还款订单");
		}else if(orderLogPayDto.getBizType().equals(BizTypeEnum.REPAY.getCode())){
			r = woopayOrderFeign.repayAdjustCreate(reqDto);
		}else {
			return ApiRespDto.fail("F","该订单的业务类型不支持营销调整");
		}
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
			return r;
		}
		PayOrderQueryInfoRespDto orderLogPayRespDto = ConvertUtils.convertData(r.getData(), PayOrderQueryInfoRespDto.class);
		log.info("收到订单服务返回的支付订单信息：【{}】", JSONObject.toJSON(orderLogPayRespDto));
		if(!orderLogPayRespDto.getOrderStatus().equals(OrderStatusEnum.WAIT_PAY.getCode())){
			return R.failed("该订单为非可调整状态");
		}
		if(orderLogPayRespDto.getBizType().equals(BizTypeEnum.ALL.getCode())){
			return R.failed("全额支付时不允许进行营销调整！");
		}
		return R.ok(orderLogPayRespDto);
	}


}
