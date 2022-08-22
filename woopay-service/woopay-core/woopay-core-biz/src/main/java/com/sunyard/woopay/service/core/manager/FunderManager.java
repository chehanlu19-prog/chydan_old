package com.sunyard.woopay.service.core.manager;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.core.sendFunder.FunderClient;
import com.sunyard.woopay.service.core.sendFunder.FunderResponse;
import com.sunyard.woopay.service.core.sendFunder.dto.CustInComeRespDto;
import com.sunyard.woopay.service.core.sendFunder.dto.CustomerInCome;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @Description:资方
 * @Auther: ali.lv
 * @create: 2021/12/09
 */
@Slf4j
@Service
@AllArgsConstructor
public class FunderManager {

	private final FunderClient funderClient;

	/**
	 * 客户进件
	 * @return
	 */
	public CustInComeRespDto customerIncome(CustomerInCome req){
		try {
			//参数校验
			req.validateParam();
			CustInComeRespDto custInComeRespDto = new CustInComeRespDto();
			FunderResponse response = funderClient.funderExecute(req);
			log.info("应答数据：{}", JSONUtil.toJsonStr(response));
			if("40005".equals(response.getCode())){
				log.info(response.getSubMsg());
				custInComeRespDto.setResult("A");
				custInComeRespDto.setResultMsg(response.getSubMsg());
				return custInComeRespDto;
			}
			if(!"10000".equals(response.getCode())){
				log.info("用户进件调用资方接口失败");
				return null;
			}
			custInComeRespDto =  JSONUtil.toBean((JSONObject) response.getData(),CustInComeRespDto.class);
			return custInComeRespDto;
		} catch (Exception e) {
			log.info("用户进件失败",e);
			return null;
		}
	}
}
