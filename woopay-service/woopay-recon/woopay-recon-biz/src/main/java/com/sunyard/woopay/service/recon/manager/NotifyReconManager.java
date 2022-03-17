package com.sunyard.woopay.service.recon.manager;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessNodeEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.ReProcessLog;
import com.sunyard.woopay.data.entity.ReTaskErrorLog;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.recon.service.ReTaskErrorLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * @author daoq.c
 * @description 对账结果通知
 * @createTime 2022/03/07 10:10
 */
@Slf4j
@Service
public class NotifyReconManager {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private MessageNotifyFeign messageNotifyFeign;
    @Autowired
    private ReTaskErrorLogService reTaskErrorLogService;

    /**
     * 对账通知
     * @param reProcessLog
     * @param errorCode
     * @param errorMsg
     */
    public void executeNotify(ReProcessLog reProcessLog, boolean isSuccess, String errorCode, String errorMsg){

        //发送异常至消息中心
        MessageNotifyRequestDto messageNotifyRequestDto = null;
        if(isSuccess){
            // TODO 对账完成，事件编号：EventId_00011

        } else {
            // 新增对账任务执行异常记录
            saveTaskError(reProcessLog, errorCode, errorMsg);
            // 组装对账系统异常通知参数
            messageNotifyRequestDto = sendExceToMessage(reProcessLog,errorCode,errorMsg);
        }
        log.info("通知消息中心【异常通知】入参：{}",messageNotifyRequestDto);
        R resultMess = messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
        log.info("通知消息中心【异常通知】出参：{}",resultMess);
    }

    /**
     * 新增对账任务执行异常记录
     * @return
     */
    private void saveTaskError(ReProcessLog reProcessLog, String errorCode, String errorMsg){
        ReTaskErrorLog reTaskErrorLog = new ReTaskErrorLog();
        reTaskErrorLog.setErrorId(sequence.nextNo());
        reTaskErrorLog.setProcessId(reProcessLog.getProcessId());
        reTaskErrorLog.setReconScenes("01");
        reTaskErrorLog.setBillDate(reProcessLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        reTaskErrorLog.setErrorMsg(errorMsg);
        reTaskErrorLog.setExcpType("");
        if(!reTaskErrorLogService.save(reTaskErrorLog)){
            log.error("新增对账任务执行异常记录表失败！！！");
        }
    }

    /**
     * 发送异常至消息中心dto
     * @return
     */
    private MessageNotifyRequestDto sendExceToMessage(ReProcessLog reProcessLog,String errorCode,String errorMsg){
        //调消息中心通知
        MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
        messageNotifyRequestDto.setEventId("EventId_00012");
        EventParam eventParam = new EventParam();
        eventParam.setEventType("2");//1-常规通知  2-异常通知（当为异常通知时必输2）
        Map<String,Object> templateParam = new HashMap();
        String reconDate = reProcessLog.getReconDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd"));
        templateParam.put("year", reconDate.substring(0,4));
        templateParam.put("month", reconDate.substring(5,7));
        templateParam.put("day", reconDate.substring(8,10));
        templateParam.put("node", ReconProcessNodeEnum.get(reProcessLog.getProcessNode()).getMsg());
        templateParam.put("pageUrl","http://106.14.72.150:9108/xxl-job-admin/toLogin");
        eventParam.setTemplateParam(templateParam);
        messageNotifyRequestDto.setEventParam(eventParam);
        return messageNotifyRequestDto;
    }
}
