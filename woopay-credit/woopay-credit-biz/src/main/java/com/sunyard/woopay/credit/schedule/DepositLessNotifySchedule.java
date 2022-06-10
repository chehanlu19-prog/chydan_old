package com.sunyard.woopay.credit.schedule;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.OrganTypeEnum;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.credit.dto.req.CrFunderCntFeeRuleDto;
import com.sunyard.woopay.credit.entity.CrDepositFunderInfo;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.credit.event.CreditConstants;
import com.sunyard.woopay.credit.service.CrDepositFunderFlowService;
import com.sunyard.woopay.credit.service.CrDepositFunderInfoService;
import com.sunyard.woopay.data.entity.CoreOrganExpandInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.OrganExpendInfoQueryDto;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author taoye
 * @version 1.0
 * @desc 保证金不足通知预警
 * @date 2022/5/2 14:34
 */
@Slf4j
@Service
public class DepositLessNotifySchedule {


	@Autowired(required = false)
	private MessageNotifyFeign messageNotifyFeign;
	@Autowired
	private CrDepositFunderInfoService crDepositFunderInfoService;

	@Autowired
	private Environment env;

	@Autowired(required = false)
	private CoreFeign coreFeign;

	@Autowired
	private CrDepositFunderFlowService funderFlowService;

	@XxlJob("depositLessHandler")
	public void sendDepositLessInfo() {

		//先查机构表资方的organId
		LambdaQueryWrapper<CrDepositFunderInfo> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(CrDepositFunderInfo::getOperator, OrganTypeEnum.PLATFORM.getType());
		List<CrDepositFunderInfo> coreOrganInfoList = crDepositFunderInfoService.list(queryWrapper);


		for (CrDepositFunderInfo var : coreOrganInfoList) {
			log.info("资方:{},保证金可用金额:{}",var.getFunderName(),var.getUsableAmt());

			if (checkUsableAmt(var)) {

				//封装消息参数
				MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();

				//拿到保证金看板跳转链接地址
				String url = env.getProperty("depositLess.url");

				String dateTime = DateUtils.getDateTime(); //20220502122334
				JSONObject requestJson = new JSONObject();
				EventParam eventParam = new EventParam();

				requestJson.put("year", dateTime.substring(0, 4));
				requestJson.put("month", dateTime.substring(4, 6));
				requestJson.put("day", dateTime.substring(6, 8));
				requestJson.put("url", url);
				messageNotifyRequestDto.setEventId("EventId_00018");
				requestJson.put("funderName", var.getFunderName());
				requestJson.put("usableAmt", String.valueOf(var.getUsableAmt()));
				log.info("保证金不足通知邮件参数:{}", requestJson);
				eventParam.setTemplateParam(requestJson);
				messageNotifyRequestDto.setEventContent(String.valueOf(requestJson));
				messageNotifyRequestDto.setEventParam(eventParam);
				//发送消息
				messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
			}
			log.info("保证金不足通知邮件结束");
		}
	}

	/**
	 * 当可取保证金余额 ＜ 可用金额下限 时
	 * 可取保证金金额 = 可用金额X - [ ∑单订单未偿金额AR * （1-拆蛋出资比例r%）]
	 * 目前暂定我们可用金额少于阈值
	 *
	 * @return
	 */
	private boolean checkUsableAmt(CrDepositFunderInfo var) {

		//临时阈值 25000
		BigDecimal depositNum = new BigDecimal(25000);

		//从r的扩展信息拿最少可用额度
		OrganExpendInfoQueryDto expendInfoQueryDto = new OrganExpendInfoQueryDto();
		expendInfoQueryDto.setOrganId(var.getFunderId());
		expendInfoQueryDto.setParamName(CreditConstants.DEPOSITRULE);
		R<CoreOrganExpandInfo> r = coreFeign.getOrganExpandParamByName(expendInfoQueryDto, SecurityConstants.FROM_IN);
		//从r的扩展信息拿最少可用额度
		if (r != null) {
			if (r.isSuccess()) {
				log.info("根据资方id:{}获取到的出资信息：{}", expendInfoQueryDto.getOrganId(), JSONUtil.toJsonStr(r.getData().getParamValue()));
				CrFunderCntFeeRuleDto ruleDto = JSONUtil.toBean(JSONUtil.toJsonStr(r.getData().getParamValue()), CrFunderCntFeeRuleDto.class);
				BigDecimal minUsableAmt = ruleDto.getMinUsableAmt();
				if ( minUsableAmt != null && minUsableAmt.compareTo(BigDecimal.ZERO) > 0) {
					depositNum = minUsableAmt;
				}
			}
		}

		return var.getUsableAmt().compareTo(depositNum) <= 0;
	}

	/**
	 * 该方法计算所有逾期的富盛出资的
	 * [ ∑单订单未偿金额AR * （1-拆蛋出资比例r%）]
	 * @return
	 */
	public List<CrRepaymentPlan> queryDue(){
		//先查询所有资方和对应的逾期数据   (资方Id)523900339468894208	（总的逾期金额）67.10
		List<CrRepaymentPlan> crRepaymentPlans = funderFlowService.queryDue();
		for (CrRepaymentPlan crRepaymentPlan : crRepaymentPlans) {

		}
		return null;

	}
}
