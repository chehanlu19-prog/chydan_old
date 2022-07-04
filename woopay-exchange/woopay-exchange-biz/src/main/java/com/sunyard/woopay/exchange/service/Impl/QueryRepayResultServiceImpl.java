package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.RepayStatusEnum;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.RepaymentPlanReqDto;
import com.sunyard.woopay.credit.dto.resp.PaymentPlanRespDto;
import com.sunyard.woopay.credit.dto.resp.RepayPlanListRespDto;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.exchange.dto.GoodInfo;
import com.sunyard.woopay.exchange.dto.QueryRepayResulReqDto;
import com.sunyard.woopay.exchange.dto.QueryRepayResultRespDto;
import com.sunyard.woopay.exchange.dto.RepayOrderInfoDto;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.dto.resp.RePayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * @author ：hwx
 * @date ：Created in 2022/2/22 13:59
 * @description：还款结果查询(支付合并还款的结果查询)
 * @modified By：
 * @version: 1.0
 */
@Slf4j
@Service("queryRepayResultService")
public class QueryRepayResultServiceImpl extends AbstractCommonReqService<QueryRepayResulReqDto> {

    @Autowired(required = false)
    private WoopayOrderFeign woopayOrderFeign;

    @Autowired(required = false)
    private IntoFeign intoFeign;

    @Override
    public void bizValidate(ApiReqDto request, QueryRepayResulReqDto reqContentDto, Map<String, Object> context) {

    }

    @Override
    public ApiRespDto doBiz(ApiReqDto request, QueryRepayResulReqDto reqContentDto, Map<String, Object> context) {
        log.info("<开始===============================================还款结果查询(支付合并还款的结果查询)");
        QueryRepayResultRespDto repayResultRespDto=new QueryRepayResultRespDto();
        ResponseDto<QueryRepayResultRespDto> responseDto=new ResponseDto<>();
        //校验支付订单信息
        R result= validateOrderInfo(reqContentDto);
        if(result.isFail()){
            repayResultRespDto.setResult(BizDealError.REPAY_ORDER_NO_ERROR.getCode());
            repayResultRespDto.setResultMsg(BizDealError.REPAY_ORDER_NO_ERROR.getMsg());
            return ApiRespDto.success(ResponseDto.successResp(repayResultRespDto));
        }
        //主单订单信息
        RePayOrderQueryInfoRespDto orderLogPayPrint  = ConvertUtils.convertData(result.getData(),RePayOrderQueryInfoRespDto.class);
        log.info("主单订单信息,{}",orderLogPayPrint);
        if(Integer.parseInt(orderLogPayPrint.getSubOrderSize())<1){
            repayResultRespDto.setResult(BizDealError.REPAY_ORDER_NO_ERROR.getCode());
            repayResultRespDto.setResultMsg(BizDealError.REPAY_ORDER_NO_ERROR.getMsg());
            return ApiRespDto.success(ResponseDto.successResp(repayResultRespDto));
        }
        if (orderLogPayPrint.getOrderStatus().equals(OrderStatusEnum.PAY_SUCCESS.getCode())){
            //支付成功
            responseDto=singleDealSucc(orderLogPayPrint.getOrderId());
        }else if(orderLogPayPrint.getOrderStatus().equals(OrderStatusEnum.PAYING.getCode())){
            //支付中
            responseDto=queryResultChannl(orderLogPayPrint.getOrderId());
        }else{
            //其他
            log.info("还款订单支付处理失败：【外部(还款)订单号{},(内部还款)平台订单号{}】",request.getSourceId(), reqContentDto.getOutOrderId(), reqContentDto.getOrderId());
            repayResultRespDto.setResult(BizDealError.REPAY_ORDER_PAY_FAILD.getCode());
            repayResultRespDto.setResultMsg(BizDealError.REPAY_ORDER_PAY_FAILD.getMsg());
            return ApiRespDto.success(ResponseDto.successResp(repayResultRespDto));
        }
        log.info("还款结果查询(支付合并还款的结果查询)回参{}",responseDto);
        log.info("<结束===============================================还款结果查询(支付合并还款的结果查询)");
        return ApiRespDto.ok(responseDto);
    }


    /**
     * 处理还款订单--成功
     */
    public ResponseDto<QueryRepayResultRespDto> singleDealSucc(String orderId){
        log.info("《=======【处理单笔还款订单--成功】========》");
        QueryRepayResultRespDto queryRepayResultRespDto=new QueryRepayResultRespDto();
        R<List<OrderLogPay>> listResult=woopayOrderFeign.queryRepayList(orderId);
        //返回结果 还款订单列表
        List<RepayOrderInfoDto> orderInfoList=new ArrayList<>();
        if(listResult.isFail()){
            //TODO 返回值处理
//            ApiRespDto.success(ResponseDto.successResp(listResult.getCode(),listResult.getMsg(),null));
            return ResponseDto.failureResp(BizDealError.ORDER_SERVICE_ERROR.getCode(),BizDealError.ORDER_SERVICE_ERROR.getMsg());
        }
        List<OrderLogPay> repayList=listResult.getData();
        log.info("【处理单笔还款订单--成功】------查询还款订单列表回参{}",repayList);
        //TODO 处理同一订单下，多期逾期重复订单
        Set<OrderSetData> setOrder=new HashSet<>();
        for(OrderLogPay  orderLogPayInfo:repayList){
            if(!orderLogPayInfo.getOrderId().equals(orderId)){//判断为子单
                OrderSetData orderSetData=new OrderSetData();
                orderSetData.setPrntOrderId(orderLogPayInfo.getPrntOrderId());
                orderSetData.setRepayOriOrderId(orderLogPayInfo.getRepayOriOrderId());
                setOrder.add(orderSetData);
            }
        }
        for(OrderSetData  set:setOrder){
//            if(!set.getOrderId().equals(orderId)){//判断为子单
            //REPAY_ORI_ORDER_ID 查询关联的订单信息
            //查询订单信息
            PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
            payOrderQueryReqDto.setOrderId(set.getRepayOriOrderId());
            R orderQueryResault = woopayOrderFeign.payOrderQueryInfo(payOrderQueryReqDto);
            if (orderQueryResault.isFail()) {
                //TODO 返回值处理
                return ResponseDto.failureResp(BizDealError.ORDER_SERVICE_ERROR.getCode(),BizDealError.ORDER_SERVICE_ERROR.getMsg());
            }
            PayOrderQueryInfoRespDto orderDto = ConvertUtils.convertData(orderQueryResault.getData(), PayOrderQueryInfoRespDto.class);
            log.info("【处理单笔还款订单--成功】-------订单查询结果：{}", orderDto);
            //组装返回dto
            RepayOrderInfoDto repayOrderInfoDto=makeRepayOrderInfoDto(orderDto);
            orderInfoList.add(repayOrderInfoDto);
//            }
        }
        queryRepayResultRespDto.setOrderInfoList(orderInfoList);
        queryRepayResultRespDto.setResult("S");
        queryRepayResultRespDto.setResultMsg("还款支付成功");
        return ResponseDto.successResp(queryRepayResultRespDto);
    }



    /**
     * 支付中的还款单主动去通道查询支付结果
     */
    public ResponseDto<QueryRepayResultRespDto> queryResultChannl(String orderId){
        QueryRepayResultRespDto queryRepayResultRespDto=new QueryRepayResultRespDto();
        log.info("《=======【处理状态为支付中的还款订单---发起结果查询】========》");
        PayOrderQueryInfoRespDto payOrderResultResp=null;
        R<PayOrderQueryInfoRespDto> queryPayResult=woopayOrderFeign.queryPayResult(orderId);
        payOrderResultResp  = ConvertUtils.convertData(queryPayResult.getData(),PayOrderQueryInfoRespDto.class);
        log.info("当订单为支付中，主动查询订单支付结果：【{}】"+payOrderResultResp);
        if(queryPayResult.isFail() && null == payOrderResultResp){
            queryRepayResultRespDto.setResult(BizDealError.REPAY_ORDER_PAY_FAILD.getCode());
            queryRepayResultRespDto.setResultMsg(BizDealError.REPAY_ORDER_PAY_FAILD.getMsg());
            return ResponseDto.successResp(queryRepayResultRespDto);
        }
        if(OrderStatusEnum.PAYING.getCode().equals(payOrderResultResp.getOrderStatus())){
            //支付中
            queryRepayResultRespDto.setResult(BizDealError.REPAY_ORDER_PAYING_ERROR.getCode());
            queryRepayResultRespDto.setResultMsg(BizDealError.REPAY_ORDER_PAYING_ERROR.getMsg());
            return ResponseDto.successResp(queryRepayResultRespDto);
        }else if(OrderStatusEnum.PAY_SUCCESS.getCode().equals(payOrderResultResp.getOrderStatus())){
            //支付成功，调用支付成功的处理方法 singleDealSucc()
            return singleDealSucc(orderId);
        }else {
            //其他状态
            queryRepayResultRespDto.setResult(BizDealError.REPAY_ORDER_PAY_FAILD.getCode());
            queryRepayResultRespDto.setResultMsg(BizDealError.REPAY_ORDER_PAY_FAILD.getMsg());
            return ResponseDto.successResp(queryRepayResultRespDto);
        }
    }

    /**
     * 校验还款订单信息
     */
    private R validateOrderInfo(QueryRepayResulReqDto reqContentDto) {
        log.info("-----------------------校验还款订单信息");
        QueryRepayResultRespDto repayResultRespDto=new QueryRepayResultRespDto();
        //查询支付订单信息
        log.info("请求订单服务查询还款订单信息：【外部(还款)订单号{},(内部还款)平台订单号{}】", reqContentDto.getOutOrderId(), reqContentDto.getOrderId());
        //查询表中的订单信息
        PayOrderQueryReqDto PayOrderQueryReqDto = new PayOrderQueryReqDto();
        //当平台订单号不为空时，优先按照平台订单号进行查询
        if(StringUtils.isNotEmpty(reqContentDto.getOrderId())){
            PayOrderQueryReqDto.setOrderId(reqContentDto.getOrderId());
        }else{
            PayOrderQueryReqDto.setOutOrderId(reqContentDto.getOutOrderId());
        }
        R r = woopayOrderFeign.rePayOrderQueryInfo(PayOrderQueryReqDto);
        if(r.isFail()){
            log.info("无此订单信息：【外部(还款)订单号{},(内部还款)平台订单号{}】", reqContentDto.getOutOrderId(), reqContentDto.getOrderId());
            return R.failed();
        }

        RePayOrderQueryInfoRespDto orderLogPayRespDto = ConvertUtils.convertData(r.getData(), RePayOrderQueryInfoRespDto.class);
        log.info("收到订单服务返回的还款订单信息：【{}】", JSONObject.toJSON(orderLogPayRespDto));
//        if(!orderLogPayRespDto.getOrderStatus().equals(OrderStatusEnum.WAIT_PAY.getCode())){
//            return R.failed(BizDealError.ORDER_NOT_ADJUST.getCode(),BizDealError.ORDER_NOT_ADJUST.getMsg());
//        }
        return R.ok(orderLogPayRespDto);
    }

    /**
     * 组装支付订单查询返回信息
     *
     * @param orderLogPay
     */
    private RepayOrderInfoDto makeRepayOrderInfoDto(PayOrderQueryInfoRespDto orderLogPay) {
        RepayOrderInfoDto repayOrderInfoDto = new RepayOrderInfoDto();

        BeanUtils.copyProperties(orderLogPay,repayOrderInfoDto);
        repayOrderInfoDto.setPaySumAmt(orderLogPay.getOrderSumAmt());
		repayOrderInfoDto.setActualPayAmt(orderLogPay.getOrderSumAmt());
//        repayOrderInfoDto.setPayAmt(orderLogPay.getPayAmt());
        //goodInfoList
        if(orderLogPay.getGoodInfoList()!=null && orderLogPay.getGoodInfoList()!=""){
            List<GoodInfo> goodInfoList = JSONUtil.toList(orderLogPay.getGoodInfoList(), GoodInfo.class);
            repayOrderInfoDto.setGoodInfoList(goodInfoList);
        }

        //如果有还款计划
        if(StringUtils.isNotEmpty(orderLogPay.getIouId())){
            List<RepayOrderInfoDto.RepayPlanDtoList>  repayPlanList= queryRepayPlanList(orderLogPay.getOrderId());
            repayOrderInfoDto.setRepayPlanList(repayPlanList);
			BigDecimal actualPayAmt = orderLogPay.getPayAmt();
			for (RepayOrderInfoDto.RepayPlanDtoList repayPlanDto : repayPlanList){
				if(RepayStatusEnum.REPAY_SUCCESS.getCode().equals(repayPlanDto.getRepayStatus())){
					actualPayAmt = actualPayAmt.add(new BigDecimal(repayPlanDto.getActualRepayAmt()));
				}else {
					actualPayAmt = actualPayAmt.add(new BigDecimal(repayPlanDto.getPlanRepayAmt()));
					if (StringUtils.isNotEmpty(repayPlanDto.getOverdueAmt())){
						actualPayAmt = actualPayAmt.add(new BigDecimal(repayPlanDto.getOverdueAmt()));
					}
				}
			}
			repayOrderInfoDto.setActualPayAmt(actualPayAmt);
        }

        return repayOrderInfoDto;
    }

    /**
     * 查询还款计划
     * @param orderId
     * @return
     */
    public List<RepayOrderInfoDto.RepayPlanDtoList> queryRepayPlanList(String orderId){
        log.info("---------根据订单号{}查询对应的还款计划");
        List<RepayOrderInfoDto.RepayPlanDtoList> repayPlanDtos = new ArrayList<>();
        //根据订单号查询还款计划
        RepaymentPlanReqDto reqDto1 = new RepaymentPlanReqDto();
        reqDto1.setOrderId(orderId);
        ResponseDto result = intoFeign.repaymentPlanQueryInner(reqDto1);
        if (result.isFail()) {
            log.info("订单号{},查询还款计划失败，错误信息{}",orderId,result.getMsg());
            throw  new OrderPayDealException(BizDealError.CREDIT_SERVICE_ERROR);
        }
        PaymentPlanRespDto respDtos = ConvertUtils.convertData(result.getBizContent(), PaymentPlanRespDto.class);
        List<RepayPlanListRespDto> repayList = respDtos.getRepayPlanList();
        log.info("还款计划{}"+repayList);
        //还款计划列表
        if(null != repayList && repayList.size() > 0){
            for(RepayPlanListRespDto list:repayList){
                RepayOrderInfoDto.RepayPlanDtoList repayPlanDto = new RepayOrderInfoDto.RepayPlanDtoList();
                BeanUtils.copyProperties(list,repayPlanDto);
                repayPlanDto.setPlanRepayAmt(list.getPlanRepayAmt().toString());
                if(null != list.getOverdueAmt()){
                    repayPlanDto.setOverdueAmt(list.getOverdueAmt().toString());
                }
                if(null != list.getActualRepayAmt()){
                    repayPlanDto.setActualRepayAmt(list.getActualRepayAmt().toString());
                }
                repayPlanDto.setPlanRepayDate(list.getPlanRepayDate());
                repayPlanDto.setActualRepayDate(list.getActualRepayDate());
                //TODO 用户实付金额后续需要改动--数据库内需要多个字段
                if(list.getRepayStatus().equals(RepayStatusEnum.REPAY_SUCCESS.getCode())){
                    repayPlanDto.setCustomerRepayAmt(String.valueOf(list.getActualRepayAmt()));
                }
                repayPlanDtos.add(repayPlanDto);
            }
        }else {
            //不存在该借据的还款计划
            throw  new OrderPayDealException(BizDealError.NO_REPAYMENT_PLAN_ERROR);
        }
        return repayPlanDtos;
    }

}

@Data
class OrderSetData{
    private String prntOrderId;

    private String repayOriOrderId;
}