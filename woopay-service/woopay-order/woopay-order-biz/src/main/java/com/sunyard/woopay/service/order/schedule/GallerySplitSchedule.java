package com.sunyard.woopay.service.order.schedule;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.channel.dto.request.PayApiDto;
import com.sunyard.woopay.service.channel.dto.response.PayApiResDto;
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
 * @Description:中金通道分账补偿机制
 * @Auther: li.xiang
 * @create: 2022/1/11
 */
@Slf4j
@Service
@AllArgsConstructor
public class GallerySplitSchedule {

	@Autowired
	private PaySplitSchedule paySplitSchedule;

	@Autowired
	private CpcnServiceFeign cannelFeign;

	private final OrderLogSplitService orderLogSplitService;

	/**
	 * 中金通道分账补偿机制
	 */
	@XxlJob("gallerySplitHandler")
	public void gallerySplit(){
		log.info("通道分账补偿服务开始！");
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("split_status", SplitStatusEnum.WAIT_SPLIT.getCode());
		queryWrapper.le("DATE_FORMAT(CREATED_TIME,'%Y%m%d%H%i%s')", LocalDateTime.now().minus( 1, ChronoUnit.MINUTES ).format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmss")));
		queryWrapper.ge("DATE_FORMAT(CREATED_TIME,'%Y%m%d%H%i%s')",LocalDateTime.now().minus( 2, ChronoUnit.DAYS ).format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmss")));
		List<OrderLogSplit> orderLogSplitList = orderLogSplitService.list(queryWrapper);
		if(orderLogSplitList.isEmpty()){
			log.info("未查询到待分账的分账订单列表！");
			return;
		}
		for(OrderLogSplit orderLogSplit : orderLogSplitList){
			//更新分账状态为分账中
			if(!orderLogSplitService.updateSplitStatus(orderLogSplit,SplitStatusEnum.SPLITING.getCode())){
				log.info("分账编号【{}】，更新分账状态为分账中时失败",orderLogSplit.getSplitId());
				continue;
			}
			//中间通道->余额转账
			PayApiDto payApiDto =paySplitSchedule.payApiDto(orderLogSplit);
			log.info("调通道余额转账入参：{}",payApiDto);
			R fResult = cannelFeign.payApi(payApiDto, SecurityConstants.FROM_IN);
			log.info("调通道余额转账出参：{}",fResult);
			if(!fResult.isSuccess()){
				log.info("调支付通道失败！");
				continue;
			}
			PayApiResDto resDto = ConvertUtils.convertData(fResult.getData(),PayApiResDto.class);

			OrderLogSplit ordsplit = new OrderLogSplit();
			//更新分账状态 10=未支付 20=支付处理中 30=支付成功 40=支付失败 50=订单关闭 如果不是转账成功的状态，则账户中心的分账标识置为否
			if(resDto.getStatus().equals("40") || resDto.getStatus().equals("50") ){
				ordsplit.setSplitStatus(SplitStatusEnum.SPLIT_FAILD.getCode());
			}else if(resDto.getStatus().equals("30")){
				ordsplit.setSplitStatus(SplitStatusEnum.SPLIT_SUCCESS.getCode());
			}
			ordsplit.setSplitId(orderLogSplit.getSplitId());
			ordsplit.setRespMsg(resDto.getResponseMessage());
			ordsplit.setRespCode(resDto.getResponseCode());
			boolean updstatusFlag = orderLogSplitService.updateSplitStatus(ordsplit,ordsplit.getSplitStatus());
			if(!updstatusFlag){
				log.info("更新分账流水表状态失败！");
			}
		}
	}
}
