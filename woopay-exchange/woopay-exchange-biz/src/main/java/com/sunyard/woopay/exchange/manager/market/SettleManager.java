package com.sunyard.woopay.exchange.manager.market;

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

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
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

	public void settlePayNotify(HttpServletResponse response,FreePayCommRespDto reqDto){
		try {
			//获取数据
			String context = reqDto.getData();
			//验签
			String decData = SecretSample.decrypt(freePayConfig.getAppSecret(),freePayConfig.getAesIV(),context);
			log.info("解密后参数：{}",decData);
			List<BalancesBackDto>  resultReqDto = JSONUtil.toList(JSONUtil.toJsonStr(decData), BalancesBackDto.class);
			SettlePayResultReqDto martReqDto = new SettlePayResultReqDto();
			BeanUtils.copyProperties(reqDto,martReqDto);
			martReqDto.setBalances(resultReqDto);
			//调营销的结算结果处理
			log.info("调营销中心结算结果处理入参：{}",resultReqDto);
			Rresult rresult = chydanMarketFeign.settlePayResult(martReqDto, SecurityConstants.FROM_IN);
			log.info("调营销中心结算结果处理入参：{}",rresult);
			PrintWriter out = response.getWriter();
			response.setContentType("text/plain; charset=utf-8");
			if(rresult.isSuccess()){
				out.println("success");//设置响应报文
			}else {
				out.println("fail");//设置响应报文
			}
			out.close();//强制返回
		}catch (Exception e){
			log.error("结算支付结果通知处理失败！",e);
			try {
				PrintWriter out = response.getWriter();
				out.println("fail");
				out.close();//强制返回
			} catch (IOException ioException) {
				log.error("发生异常,{}", ioException.getMessage());
			}
		}
	}
}
