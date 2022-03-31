package com.sunyard.woopay.credit.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.dto.req.SubscribeList;
import com.sunyard.woopay.credit.dto.req.SubscribeQueryReqDto;
import com.sunyard.woopay.credit.dto.req.SubscribeReqDto;
import com.sunyard.woopay.credit.entity.CrSubscribeRegInfo;
import com.sunyard.woopay.credit.service.CrSubscribeRegInfoService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @description:订阅通知
 * @author: ali.lv
 * @create: 2022/1/7 3:44 下午
 **/
@Slf4j
@Service
@AllArgsConstructor
public class SubscribeManager {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	private final CrSubscribeRegInfoService crSubscribeRegInfoService;
	/**
	 * 订阅通知
	 * @param
	 * @return
	 */
	public R subscribe(SubscribeReqDto reqDto){
		try {
			reqDto.validateParam();
			List<SubscribeList> subscribeList = reqDto.getSubscribeList();
			for(SubscribeList subscribe:subscribeList){
				CrSubscribeRegInfo crSubscribeRegInfo = new CrSubscribeRegInfo();
				BeanUtils.copyProperties(subscribe,crSubscribeRegInfo);
				crSubscribeRegInfo.setAppid(subscribe.getAppId());
				crSubscribeRegInfo.setOpenid(subscribe.getOpenId());
				if("1".equals(subscribe.getOperationType())){//订阅
					CrSubscribeRegInfo crSubscribeRegInfo1 = crSubscribeRegInfoService.query(crSubscribeRegInfo);
					if(null != crSubscribeRegInfo1){
						if("1".equals(crSubscribeRegInfo1.getOperationType())){
							return R.failed("已订阅无需重复操作");
						}else{
							CrSubscribeRegInfo updateSubscribe = new CrSubscribeRegInfo();
							BeanUtils.copyProperties(crSubscribeRegInfo1,updateSubscribe);
							updateSubscribe.setOperationType(subscribe.getOperationType());
							updateSubscribe.setUpdatedTime(LocalDateTime.now());
							crSubscribeRegInfoService.updateById(updateSubscribe);
						}
					}else{
						crSubscribeRegInfo.setId(sequence.nextNo());
						crSubscribeRegInfo.setCreatedTime(LocalDateTime.now());
						crSubscribeRegInfoService.save(crSubscribeRegInfo);
					}
				}else if("2".equals(subscribe.getOperationType())){//取消订阅
					CrSubscribeRegInfo crSubscribeRegInfo1 = crSubscribeRegInfoService.query(crSubscribeRegInfo);
					if(null != crSubscribeRegInfo1){
						if("1".equals(crSubscribeRegInfo1.getOperationType())){
							CrSubscribeRegInfo updateSubscribe = new CrSubscribeRegInfo();
							BeanUtils.copyProperties(crSubscribeRegInfo1,updateSubscribe);
							updateSubscribe.setOperationType(subscribe.getOperationType());
							updateSubscribe.setUpdatedTime(LocalDateTime.now());
							crSubscribeRegInfoService.updateById(updateSubscribe);
						}else{
							return R.failed("已取消订阅无需重复操作");
						}
					}else{
						return R.failed("无订阅记录不能进行此操作!");
					}
				}
			}
			return R.ok();
		} catch (Exception e) {
			log.info("订阅通知异常", e);
			return R.failed("订阅通知异常！");
		}
	}

	/**
	 * 订阅通知查询
	 */
	public R subscribeQuery(SubscribeQueryReqDto reqDto) {
		try {
			//查询订阅信息
			QueryWrapper queryWrapper = new QueryWrapper();
			queryWrapper.eq("customer_id",reqDto.getCustomerId());
			queryWrapper.eq("appid",reqDto.getAppId());
			List<CrSubscribeRegInfo> subscribeRegInfoList = crSubscribeRegInfoService.list(queryWrapper);
			if(subscribeRegInfoList.isEmpty()){
				return R.failed("通过客户号以及appid查询订阅信息异常");
			}
			return R.ok(subscribeRegInfoList);
		}catch (Exception e){
			log.info("订阅通知查询异常", e);
			return R.failed("订阅通知查询异常！");
		}
	}
}
