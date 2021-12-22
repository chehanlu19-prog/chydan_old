package com.sunyard.woopay.service.order.schedule;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitTypeEnum;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.MchRefundNotifyReqDto;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.order.manager.AccountManage;
import com.sunyard.woopay.service.order.manager.ExecuteRefundSplit;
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
 * @Description:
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

	@Autowired(required = false)
	private IntoFeign intoFeign;

	@Autowired
	private ExecuteRefundSplit executeRefundSplit;

	@Autowired
	private AccountManage accountManage;

	@Autowired
	private RefundSplitSchedule refundSplitSchedule;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogRefundService orderLogRefundService;
	private final OrderLogSplitService orderLogSplitService;

	/**
	 * 执行退款分账记账
	 */
	@XxlJob("refundSplitAcctHandler")
	public void refundSplitAcctSch(){
		log.info("退款分账记账服务开始：");
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("split_status",SplitStatusEnum.SPLIT_SUCCESS.getCode());
		queryWrapper.in("split_type","04","05");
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
				QueryWrapper refundQueryWra = new QueryWrapper();
				refundQueryWra.eq("refund_id",orderLogSplit.getOrderId());
				OrderLogRefund  orderLogRefund = orderLogRefundService.getOne(refundQueryWra);
				//根据分账流水查询原退款订单下的所有分账信息
				QueryWrapper splitQueryWra = new QueryWrapper();
				splitQueryWra.eq("refund_id",orderLogSplit.getOrderId());
				List<OrderLogSplit> splitList = orderLogSplitService.list(refundQueryWra);
				//退款分账list
				List<OrderLogSplit> bookList = new ArrayList<>();
				bookList.add(orderLogSplit);
				if(!accountManage.tradeAcctSplit(bookList)){
					continue;
				}
				//批量更新分账信息 已记账
				orderLogSplitService.updateBatchSplitInfo(bookList, SplitStatusEnum.ACCT_SUCCESS.getCode());

				boolean orderAcctFlag = true;
				for(OrderLogSplit split: splitList){
					if(!split.getSplitStatus().equals(SplitStatusEnum.ACCT_SUCCESS.getCode())){
						orderAcctFlag = false;
					}
				}
				if(orderAcctFlag){
					//更新退款订单表的落账处理状态为：已记账
					orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(), "", SplitStatusEnum.ACCT_SUCCESS.getCode(),"","");
				}
				if(orderLogSplit.getSplitType().equals(SplitTypeEnum.REFUND_FUN.getCode())){
					//调信贷中心.商户退款通知接口
					MchRefundNotifyReqDto reqDto = refundSplitSchedule.mchRefundNotifyReqDto(orderLogRefund,orderLogSplit.getOrderId(),orderLogSplit.getSplitId());
					NotifyService notifyService = notifyServiceMap.get("mch");
					if(notifyService == null){
						throw new RuntimeException("不支持该交易类型");
					}
					notifyService.sendMessage(JSONUtil.toJsonStr(reqDto));

				}
			}catch (Exception e){
				log.info("当前分账流水号【{}】退款分账失败",orderLogSplit.getSplitId(),e);
				XxlJobHelper.log(e);
			}
		}
		log.info("退款分账记账服务结束：");
	}

}
