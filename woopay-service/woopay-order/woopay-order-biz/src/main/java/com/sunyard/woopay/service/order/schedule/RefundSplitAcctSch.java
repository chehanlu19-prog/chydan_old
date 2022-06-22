package com.sunyard.woopay.service.order.schedule;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AdjustAcctStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitTypeEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.MchRefundNotifyReqDto;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.manager.AccountManage;
import com.sunyard.woopay.service.order.manager.AdjustReturnManage;
import com.sunyard.woopay.service.order.manager.ExecuteRefundSplit;
import com.sunyard.woopay.service.order.manager.SendMessage;
import com.sunyard.woopay.service.order.service.NotifyService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Description:退款分账记账定时服务
 * @Auther: li.xiang
 * @create: 2021/12/22
 */
@Slf4j
@Service
@AllArgsConstructor
public class RefundSplitAcctSch {

	@Autowired
	@Qualifier
	private Map<String, NotifyService> notifyServiceMap;

	@Autowired
	private AccountManage accountManage;

	@Autowired
	private ExecuteRefundSplit executeRefundSplit;

	@Autowired
	private IntoFeign intoFeign;

	@Autowired
	private AdjustReturnManage adjustReturnManage;

	@Autowired
	private SendMessage sendMessage;

	private final OrderLogRefundService orderLogRefundService;
	private final OrderLogSplitService orderLogSplitService;
	private final OrderLogPayService orderLogPayService;

	/**
	 * 执行退款分账记账
	 */
	@XxlJob("refundSplitAcctHandler")
	public void refundSplitAcctSch(){
		log.info("退款分账记账服务开始：");
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("split_status",SplitStatusEnum.SPLIT_SUCCESS.getCode());
		queryWrapper.in("split_type","04","05","06");
		queryWrapper.le("DATE_FORMAT(CREATED_TIME,'%Y%m%d')", LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		queryWrapper.ge("DATE_FORMAT(CREATED_TIME,'%Y%m%d')",LocalDateTime.now().minus( 2, ChronoUnit.DAYS ).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		List<OrderLogSplit> orderLogSplitList = orderLogSplitService.list(queryWrapper);
		if(orderLogSplitList.isEmpty()){
			log.info("未查询到待记账的分账订单列表！");
			return;
		}
		for(OrderLogSplit orderLogSplit : orderLogSplitList){
			try {
				//根据分账流水查询原退款订单信息
				OrderLogRefund  orderLogRefund = orderLogRefundService.getById(orderLogSplit.getOrderId());
				//退款分账list
				List<OrderLogSplit> bookList = new ArrayList<>();
				bookList.add(orderLogSplit);
				//调账户中心->资金分账
				if(!accountManage.tradeAcctSplit(bookList)){
					throw new OrderException("退款分账去账户中心记账失败");
				}
				//批量更新分账信息 已记账
				if(!orderLogSplitService.updateBatchSplitInfo(bookList, SplitStatusEnum.ACCT_SUCCESS.getCode())){
					log.info("批量更新分账流水表状态为已记账失败！");
					throw new OrderException("批量更新分账流水表状态为已记账失败");
				}
				//根据分账流水查询原退款订单下的所有分账信息
				QueryWrapper splitQueryWra = new QueryWrapper();
				splitQueryWra.eq("order_id",orderLogSplit.getOrderId());
				List<OrderLogSplit> splitList = orderLogSplitService.list(splitQueryWra);
				if(splitList.isEmpty()){
					log.info("未查询到分账流水！");
					continue;
				}
				boolean orderAcctFlag = true;
				for(OrderLogSplit split: splitList){
					if(!split.getSplitStatus().equals(SplitStatusEnum.ACCT_SUCCESS.getCode())){
						orderAcctFlag = false;
					}
				}
				if(orderAcctFlag){
					//更新主退款订单表的分账状态为：已记账
					orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(), "", SplitStatusEnum.ACCT_SUCCESS.getCode(),"","");
					//通知营销
					adjustReturnManage.notifyMkt(orderLogRefund.getRefundOriOrderId(), AdjustAcctStatusEnum.BACK.getCode());
				}
				//1.根据源支付订单号，源外部订单号查询支付订单流水号
				OrderLogPay orderLogPay =orderLogPayService.queryByOrderId(orderLogRefund.getRefundOriOrderId(),"");

				if(orderLogSplit.getSplitType().equals(SplitTypeEnum.REFUND_FUN.getCode())){
					MchRefundNotifyReqDto reqDto = executeRefundSplit.mchRefundNotifyReqDto(orderLogPay.getOrderId(),orderLogSplit);
					log.info("调信贷中心.商户退款通知接口入参：{}",reqDto);
					R result = intoFeign.mchRefundNotify(reqDto, SecurityConstants.FROM_IN);
					log.info("调信贷中心.商户退款通知接口出参：{}",result);
					if(!result.isSuccess()){
						log.error("调信贷中心.商户退款通知接失败:{}",result.getMsg());
						throw new OrderException("调信贷中心.商户退款通知接失败："+result.getMsg());
					}

				/*	//调信贷中心.商户退款通知接口
					MchRefundNotifyReqDto reqDto = refundSplitSchedule.mchRefundNotifyReqDto(orderLogSplit.getOrderId(),orderLogSplit);
					NotifyService notifyService = notifyServiceMap.get("mch");
					if(notifyService == null){
						throw new RuntimeException("不支持该交易类型");
					}
					notifyService.sendMessage(JSONUtil.toJsonStr(reqDto));*/
				}
			}catch (Exception e){
				log.info("当前退款分账流水号【{}】分账失败",orderLogSplit.getSplitId(),e);
				sendMessage.sendRefundExceToMessage(orderLogSplit.getOrderId(),e.getMessage());
				XxlJobHelper.log(e);
			}
		}
		log.info("退款分账记账服务结束：");
	}

}
