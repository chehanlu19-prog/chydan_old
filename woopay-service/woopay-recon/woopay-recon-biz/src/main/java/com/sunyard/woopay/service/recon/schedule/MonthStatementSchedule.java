//package com.sunyard.woopay.service.recon.schedule;
//
//import cn.hutool.json.JSONUtil;
//import com.sunyard.woopay.common.core.constant.enums.ReconProcessNodeEnum;
//import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
//import com.sunyard.woopay.common.core.util.StringUtils;
//import com.sunyard.woopay.service.recon.dto.MessageNotifyDto;
//import com.sunyard.woopay.service.recon.manager.SendMessageNotify;
//import com.sunyard.woopay.service.recon.service.AgencyStatementService;
//import com.xxl.job.core.context.XxlJobHelper;
//import com.xxl.job.core.handler.annotation.XxlJob;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//
//import java.time.LocalDate;
//import java.time.format.DateTimeFormatter;
//
//@Slf4j
//@Service
//public class MonthStatementSchedule {
//
//	@Autowired
//	private AgencyStatementService agencyStatementService;
//
//	@Value("${recon.pageUrl}")
//	private String pageUrl;
//
//	@Autowired
//	private SendMessageNotify sendMessageNotify;
//
//	/**
//	 * 月度对账单生成
//	 */
//	@XxlJob("monthStatementHandler")
//	public void monthStatementHandler(){
//		log.info("=========>开始进行月度对账单生成");
//		try {
//			String param = XxlJobHelper.getJobParam(); // 获取参数
//			String organId = readTime(param, "organId");
//			String billMonth = readTime(param, "billMonth");
//			agencyStatementService.agencyStatementGeneration(billTime,reconTime);
//		} catch (Exception e){
//			log.error("账务异常异常失败！",e);
//			String errorCode = null;
//			String errorMsg = null;
//			if (e instanceof BusinessProcessFailException) {
//				errorCode =((BusinessProcessFailException) e).getErrCode();
//				errorMsg = ((BusinessProcessFailException) e).getMessage();
//			}else{
//				errorCode ="RE_ORDER_FAILD";
//				errorMsg = e.getMessage();
//			}
//			// TODO 记录对账
//
//			//发送异常至消息中心
//			MessageNotifyDto messageNotifyDto = new MessageNotifyDto();
//			messageNotifyDto.setEventId("EventId_00013");
//			messageNotifyDto.setEventType("2");
//			messageNotifyDto.setPageUrl(pageUrl);
//			messageNotifyDto.setReconDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
//			messageNotifyDto.setReconNode(ReconProcessNodeEnum.GALLERY_CICC_RECON.getMsg());
//			sendMessageNotify.sendExceToMessage(messageNotifyDto);
//		}
//	}
//
//	private String readTime(String param, String time) {
//		if (StringUtils.isEmpty(param)) {
//			return null;
//		}
//		if (JSONUtil.isJson(param)) {
//			return JSONUtil.parseObj(param).get(time, String.class);
//		}
//		return null;
//	}
//}
