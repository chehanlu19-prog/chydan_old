package com.sunyard.woopay.exchange.manager.market;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.kuye.chydan.common.core.constant.Rresult;
import com.kuye.chydan.service.market.dto.req.settle.BalancesBackDto;
import com.kuye.chydan.service.market.dto.req.settle.SettlePayResultReqDto;
import com.kuye.chydan.service.market.dto.resp.settle.FreePayCommRespDto;
import com.kuye.chydan.service.market.feign.ChydanMarketFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.exchange.config.FreePayConfig;
import com.sunyard.woopay.exchange.util.SecretSample;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Description:结算支付结果通知
 * User: li.xiang
 * Date:2023/2/23 18:03
 */
@Slf4j
@Service
public class SettleManager {

	@Autowired
	private FreePayConfig freePayConfig;
	@Autowired
	private ChydanMarketFeign chydanMarketFeign;

	public String settlePayNotify(FreePayCommRespDto reqDto){
		try {
			//获取数据
			String context = reqDto.getData();
			//验签
			String decData = SecretSample.decrypt(freePayConfig.getAppSecret(),freePayConfig.getAesIV(),context);
			log.info("解密后参数：{}",decData);
			//SettlePayResultReqDto resultReqDto = JSON.parseObject(decData, SettlePayResultReqDto.class);
			List<BalancesBackDto>  resultReqDto = JSONUtil.toList(JSONUtil.toJsonStr(decData), BalancesBackDto.class);
			SettlePayResultReqDto martReqDto = new SettlePayResultReqDto();
			BeanUtils.copyProperties(reqDto,martReqDto);
			martReqDto.setBalances(resultReqDto);
			//调营销的结算结果处理
			log.info("调营销中心结算结果处理入参：{}",resultReqDto);
			Rresult rresult = chydanMarketFeign.settlePayResult(martReqDto, SecurityConstants.FROM_IN);
			log.info("调营销中心结算结果处理入参：{}",rresult);
			if(rresult.isSuccess()){
				return "success";
			}else {
				return "fail";
			}
		}catch (Exception e){
			log.error("结算支付结果通知处理失败！",e);
			return "fail";
		}
	}

	public String settleRefundNotify(FreePayCommRespDto reqDto){
		try {
			//获取数据
			String context = reqDto.getData();
			//验签
			String decData = SecretSample.decrypt(freePayConfig.getAppSecret(),freePayConfig.getAesIV(),context);
			log.info("解密后参数：{}",decData);
			//SettlePayResultReqDto resultReqDto = JSON.parseObject(decData, SettlePayResultReqDto.class);
			List<BalancesBackDto>  resultReqDto = JSONUtil.toList(JSONUtil.toJsonStr(decData), BalancesBackDto.class);
			SettlePayResultReqDto martReqDto = new SettlePayResultReqDto();
			BeanUtils.copyProperties(reqDto,martReqDto);
			martReqDto.setBalances(resultReqDto);
			//调营销的结算结果处理
			log.info("调营销中心结算结果处理入参：{}",resultReqDto);
			Rresult rresult = chydanMarketFeign.settleRefundResult(martReqDto, SecurityConstants.FROM_IN);
			log.info("调营销中心结算结果处理入参：{}",rresult);
			if(rresult.isSuccess()){
				return "success";
			}else {
				return "fail";
			}
		}catch (Exception e){
			log.error("结算支付结果通知处理失败！",e);
			return "fail";
		}
	}
}
