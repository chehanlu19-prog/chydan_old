package com.sunyard.woopay.service.order.schedule;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.channel.dto.request.PayQueryDto;
import com.sunyard.woopay.service.channel.dto.response.PayQueryResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * @Description:中金通道分账结果查询
 * @Auther: li.xiang
 * @create: 2022/1/11
 */
@Slf4j
@Service
@AllArgsConstructor
public class GallerySplitQuerySchedule {

	@Autowired
	private CpcnServiceFeign cannelFeign;

	private final OrderLogSplitService orderLogSplitService;
	/**
	 * 中金通道分账结果查询
	 */
	@XxlJob("gallerySplitQueryHandler")
	public void gallerySplitQuery(){
		log.info("通道分账结果查询服务开始！");
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("split_status",SplitStatusEnum.SPLITING.getCode());
		queryWrapper.le("DATE_FORMAT(CREATED_TIME,'%Y%m%d')", LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		queryWrapper.ge("DATE_FORMAT(CREATED_TIME,'%Y%m%d')",LocalDateTime.now().minus( 2, ChronoUnit.DAYS ).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		List<OrderLogSplit> orderLogSplitList = orderLogSplitService.list(queryWrapper);
		if(orderLogSplitList.isEmpty()){
			log.info("未查询到待分账的分账订单列表！");
			return;
		}
		for(OrderLogSplit orderLogSplit : orderLogSplitList){
			//查询分账结果
			PayQueryDto payQueryDto = new PayQueryDto();
			payQueryDto.setTxSN(orderLogSplit.getSplitId());
			log.info("调【通道前置】发起分账订单查询入参:{}",payQueryDto);
			R result = cannelFeign.payQuery(payQueryDto,SecurityConstants.FROM_IN);
			log.info("调【通道前置】发起分账订单查询出参:{}",result);
			if(result.isFail()){
				log.info("调【通道前置】发起分账订单查询失败原因：{}",result.getMsg());
				continue;
			}
			PayQueryResDto respDto = ConvertUtils.convertData(result.getData(),PayQueryResDto.class);

			OrderLogSplit split = new OrderLogSplit();
			/**
			 * 支付状态: 10=未支付 20=支付处理中 30=支付成功 40=支付失败 50=订单关闭
			 */
			if(respDto.getStatus().equals("30")){
				split.setSplitStatus("3");
			}else if(respDto.getStatus().equals("40") || respDto.getStatus().equals("50")){
				split.setSplitStatus("1");
			}
			if(StringUtils.isNotEmpty(split.getSplitStatus())){
				split.setSplitId(orderLogSplit.getSplitId());
				split.setRespCode(respDto.getResponseCode());
				split.setRespMsg(respDto.getResponseMessage());
				orderLogSplitService.updateSplitStatus(split,split.getSplitStatus());
			}
		}
		log.info("通道分账结果查询服务结束！");
	}


}
