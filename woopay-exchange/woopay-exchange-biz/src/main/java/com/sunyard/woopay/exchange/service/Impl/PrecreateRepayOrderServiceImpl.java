package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.exchange.dto.PrecreateRepayOrderReqDto;
import com.sunyard.woopay.exchange.dto.SubRrecreateRepayOrderInfoDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.dto.req.OrderPaymentCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PaymentOrderInfoDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Description 还款订单预创建
 * @Author : zyf
 * @Date : 2021/12/02 19:41
 * @Version : 1.0
 */
@Slf4j
@Service("precreateRepayOrderService")
public class PrecreateRepayOrderServiceImpl extends AbstractCommonReqService<PrecreateRepayOrderReqDto> {

    @Autowired(required = false)
    private WoopayOrderFeign woopayOrderFeign;

    @Autowired(required = false)
    private IntoFeign intoFeign;

    @Override
    public void bizValidate(ApiReqDto request, PrecreateRepayOrderReqDto reqContentDto, Map<String, Object> context) {
        //验证主单请求订单号是否存在
        log.info("=================》请求订单服务查询主订单信息：【外部订单号：{}】", reqContentDto.getOutOrderId());
        PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
        payOrderQueryReqDto.setOutOrderId(reqContentDto.getOutOrderId());
        R r = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
        if (r.isSuccess()) {
            throw new OrderPayDealException(OrderPayDealError.OUT_ORDER_ID_IS_REPEAT);
        }
    }


    /**
     * 还款订单预创建主流程
     */
    @Override
    public ApiRespDto doBiz(ApiReqDto request, PrecreateRepayOrderReqDto reqContentDto, Map<String, Object> context) {
        //校验原支付订单信息
        BigDecimal sumAmt = new BigDecimal(0);
        List<SubRrecreateRepayOrderInfoDto> subRrecreateRepayOrderInfoList = reqContentDto.getOrderInfo().getSubOrderList();
        for (SubRrecreateRepayOrderInfoDto subRrecreateRepayOrderInfo : subRrecreateRepayOrderInfoList) {
            sumAmt = sumAmt.add(subRrecreateRepayOrderInfo.getAmt());
            log.info("=================》请求订单服务查询原支付订单信息：【原平台订单号：{}】", subRrecreateRepayOrderInfo.getOriOrderId());
            PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
            payOrderQueryReqDto.setOrderId(subRrecreateRepayOrderInfo.getOriOrderId());
            R r = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
            if (r.isFail()) {
                String msg = "原支付订单不存在，原支付订单号：" + subRrecreateRepayOrderInfo.getOriOrderId();
                return ApiRespDto.fail("40001080", msg);
            }
            PayOrderQueryInfoRespDto payOrderQueryInfoRespDto = ConvertUtils.convertData(r.getData(), PayOrderQueryInfoRespDto.class);
            log.info("原支付订单查询结果：【原支付订单：{}】", payOrderQueryInfoRespDto);
            if (!payOrderQueryInfoRespDto.getOrderStatus().equals(OrderStatusEnum.PAY_SUCCESS.getCode())) {
                //原支付订单状态既非待还款也非已逾期
                String msg = "原支付订单状态为非可还款状态，原支付订单号：" + subRrecreateRepayOrderInfo.getOriOrderId();
                return ApiRespDto.fail("40001098", msg);
            }

            //校验订单中的还款子单信息
        	/*RepaymentPlanReqDto repaymentPlanReqDto = new RepaymentPlanReqDto();
			repaymentPlanReqDto.setRepayPlanId(subRrecreateRepayOrderInfo.getRepayPlanId());
			ResponseDto responseDto = intoFeign.repaymentPlanQueryInner(repaymentPlanReqDto);
			if(responseDto.isFail()){
				return ApiRespDto.fail(responseDto.getCode(),responseDto.getMsg());
			}
			PaymentPlanRespDto paymentPlanRespDto = new PaymentPlanRespDto();
			BeanUtils.copyProperties(responseDto.getBizContent(),paymentPlanRespDto);
			List<RepayPlanListRespDto> repayPlanListRespDtoList = paymentPlanRespDto.getRepayPlanList();
			if(repayPlanListRespDtoList.size()==0 || repayPlanListRespDtoList.size()>1){
				return ApiRespDto.fail("40001085","借据还款计划查询异常");
			}
			if(!repayPlanListRespDtoList.get(0).getPayOrderId().equals(subRrecreateRepayOrderInfo.getOriOrderId())){
				return ApiRespDto.fail("40001086","订单信息和借据还款计划中的原支付订单号不一致");
			}
			if(!repayPlanListRespDtoList.get(0).getIouId().equals(subRrecreateRepayOrderInfo.getIouId())){
				return ApiRespDto.fail("40001086","订单信息和借据还款计划中的借据号不一致");
			}
			if(!(new BigDecimal(repayPlanListRespDtoList.get(0).getPlanRepayAmt()).add(repayPlanListRespDtoList.get(0).getOverdueAmt())).equals(subRrecreateRepayOrderInfo.getAmt())){
				return ApiRespDto.fail("40001086","订单信息和借据还款计划中的应还金额不一致");
			}*/
        }

        if (sumAmt.compareTo(reqContentDto.getOrderInfo().getSumAmt()) != 0) {
            return ApiRespDto.fail("40002105", "订单总金额和子订单金额总和不一致");
        }

        //去订单中心登记还款信息
        OrderPaymentCreateReqDto orderPaymentCreateReqDto = new OrderPaymentCreateReqDto();
        BeanUtils.copyProperties(reqContentDto, orderPaymentCreateReqDto);
        try {
            orderPaymentCreateReqDto.setDevcInfo(JSONUtil.toJsonStr(reqContentDto.getDevcInfo()));
        } catch (Exception e) {
        }
        // TODO: 2021/12/5
        orderPaymentCreateReqDto.setCustomerName("");//客户名称，需后续补充
        //订单信息
        PaymentOrderInfoDto paymentOrderInfoDto = new PaymentOrderInfoDto();
        paymentOrderInfoDto.setSubject(reqContentDto.getOrderInfo().getSubject());
        paymentOrderInfoDto.setSumAmt(reqContentDto.getOrderInfo().getSumAmt());
        paymentOrderInfoDto.setNum(String.valueOf(reqContentDto.getOrderInfo().getNum()));
        List<PaymentOrderInfoDto.SubOrderList> subOrderList = new ArrayList<>();
        PaymentOrderInfoDto.SubOrderList subOrder = new PaymentOrderInfoDto.SubOrderList();
        List<SubRrecreateRepayOrderInfoDto> subRrecreateRepayOrderInfoDtoList = reqContentDto.getOrderInfo().getSubOrderList();
        for (SubRrecreateRepayOrderInfoDto subRrecreateRepayOrderInfo : subRrecreateRepayOrderInfoDtoList) {
            BeanUtils.copyProperties(subRrecreateRepayOrderInfo, subOrder);
            subOrderList.add(subOrder);
        }
        paymentOrderInfoDto.setSubOrderList(subOrderList);
        orderPaymentCreateReqDto.setOrderInfo(paymentOrderInfoDto);
        log.info("请求订单服务登记还款信息：【还款信息：{}】", orderPaymentCreateReqDto);
        R r = woopayOrderFeign.orderRepaymentCreate(orderPaymentCreateReqDto);
        if (r.isFail()) {
            return ApiRespDto.fail(r.getCode() + "", r.getMsg());
        }

        return null;
    }

}
