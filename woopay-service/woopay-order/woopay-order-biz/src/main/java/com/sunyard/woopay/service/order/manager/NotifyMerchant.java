package com.sunyard.woopay.service.order.manager;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.order.dto.req.NotifyMchRefundReqDto;
import com.sunyard.woopay.service.order.sendMerchant.FunderClient;
import com.sunyard.woopay.service.order.sendMerchant.FunderResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @Description: 通知商户支付或退款结果
 * @Auther: li.xiang
 * @create: 2022/1/6
 */
@Slf4j
@Service
@AllArgsConstructor
public class NotifyMerchant {

	private final FunderClient merchantClient;

	/**
	 * 通知商家退款结果
	 * @param reqDto
	 * @return
	 */
	public R notifyMerchantRefund(NotifyMchRefundReqDto reqDto){
		try {
			//参数校验
			FunderResponse response = merchantClient.funderExecute(reqDto);
			log.info("应答数据：{}", JSONUtil.toJsonStr(response));
			if("0000".equals(response.getCode())){
				log.info(response.getSubMsg());
				log.info("通知商户退款结果成功");
				return R.ok();
			}else{
				log.info("通知商户退款结果失败");
				return R.failed(response.getSubMsg());
			}
		} catch (Exception e) {
			log.info("通知商户退款结果失败",e);
			return R.failed("通知商户退款结果失败");
		}
	}



}
