package com.sunyard.woopay.service.message.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.kuye.chydan.service.message.dto.MessageNotifyReqDto;
import com.kuye.chydan.service.message.dto.MessageNotifyRequestDto;
import com.kuye.chydan.service.message.dto.NotifyLogDto;
import com.kuye.chydan.service.message.dto.NotifyTaskDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.message.config.MessageNotifyMQConfig;
import com.sunyard.woopay.service.message.config.SendMessageQueryConfig;
import com.sunyard.woopay.service.message.dto.MessageNotify;
import com.sunyard.woopay.service.message.entity.MessageEvent;
import com.sunyard.woopay.service.message.entity.NotifyLog;
import com.sunyard.woopay.service.message.entity.NotifyTask;
import com.sunyard.woopay.service.message.enums.MsgStatusEnum;
import com.sunyard.woopay.service.message.enums.TaskDealResultEnum;
import com.sunyard.woopay.service.message.rabbitMq.servcie.RabbitService;
import com.sunyard.woopay.service.message.service.MessageEventService;
import com.sunyard.woopay.service.message.service.NotifyLogService;
import com.sunyard.woopay.service.message.service.NotifyTaskService;
import com.sunyard.woopay.service.message.service.SendMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * @author taoye
 * @version 1.0
 * @desc 短信平台通知拆蛋⽅短信通知结果
 * @date 2022/7/14 15:16
 */
@Slf4j
@Service
public class MessageStatusManager {

	@Autowired
	private NotifyLogService notifyLogService;

	@Autowired
	private NotifyTaskService notifyTaskService;

	@Autowired
	private MessageEventService messageEventService;

	@Autowired
	private RabbitService rabbitService;

	@Autowired
	private MessageNotifyMQConfig mqExchangeConfig;

	@Autowired
	private SendMessageQueryConfig config;

	@Autowired
	private SendMessageService sendMessageService;

	/**
	 * @return
	 */
	public R messageNotifyStatus(MessageNotifyReqDto reqDto) {

		//不管task_no,只用管状态
		if (StringUtils.isNotEmpty(reqDto.getTaskNo())) {
			if (getNotifyLogInfo(reqDto) == null){
				log.info("短信平台,查询到taskNo:{}没有记录,返回成功",reqDto.getTaskNo());
				return 	R.ok();
			}else {
				//更新log表状态
				updateLogResByStatus(reqDto);
				if (MsgStatusEnum.DELIVRD.getCode().equals(reqDto.getStatusMessage())) {
					updateTaskResByStatus(reqDto, TaskDealResultEnum.NOTIFY_SUCCESS.getCode());
					//成功
					log.info("短信平台,发送短信成功!!!");
					return R.ok();
				} else {
					log.info("短信平台,发送短信失败!!!");
//					updateTaskResByStatus(reqDto, "B");
					//判断是否是当天发送失败
					NotifyLogDto notifyLogInfo = getNotifyLogInfo(reqDto);
					//我们发送短信时间
					LocalDate ownDate = LocalDate.parse(notifyLogInfo.getNotifyDate(), DateTimeFormatter.ofPattern("yyyyMMdd"));
					//短信平台发送短信时间
					LocalDate sendDate = LocalDate.parse(reqDto.getSendTime(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
					if (sendDate.toEpochDay() - ownDate.toEpochDay() < 1L){
						log.info("短信平台,未超当天,进行重发");
						return retryMsg(reqDto);
					}
					//大于1天,直接返回成功,不需要补发
					log.info("短信平台,通知结果超过当天,不做处理,返回成功");
					updateTaskResByStatus(reqDto, TaskDealResultEnum.EXCEED_DAY.getCode());
					return R.ok();
				}
			}
		}
		return R.failed("短信平台,参数有误");
	}

	/**
	 * 更新消息事件通知记录
	 *
	 * @param reqDto
	 * @return
	 */
	@Transactional(rollbackFor = Exception.class)
	public boolean updateLogResByStatus(MessageNotifyReqDto reqDto) {
		LambdaUpdateWrapper<NotifyLog> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.set(NotifyLog::getUpdatedTime, LocalDateTime.now())
				.set(NotifyLog::getResult, reqDto.getStatusMessage())
				.set(StringUtils.isNotEmpty(reqDto.getMessageInfo()), NotifyLog::getMsg, reqDto.getMessageInfo())
				.eq( NotifyLog::getRespContent, reqDto.getTaskNo());
		return notifyLogService.update(null, updateWrapper);
	}

	/**
	 * 更新消息事件通知任务
	 *
	 * @param reqDto
	 * @return
	 */
	@Transactional(rollbackFor = Exception.class)
	public boolean updateTaskResByStatus(MessageNotifyReqDto reqDto, String result) {
		NotifyLogDto notifyLogInfo = getNotifyLogInfo(reqDto);
		LambdaUpdateWrapper<NotifyTask> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(NotifyTask::getTaskId, notifyLogInfo.getTaskId())
				.set(NotifyTask::getUpdatedTime, LocalDateTime.now())
				.set(NotifyTask::getResult, result)
				.set(NotifyTask::getMsg, reqDto.getMessageInfo());
		return notifyTaskService.update(null, updateWrapper);
	}

	/**
	 * 短信平台返回失败,进行重发
	 */
	public R retryMsg(MessageNotifyReqDto reqDto) {

		NotifyTaskDto notifyTaskInfo = getNotifyTaskInfo(reqDto);
		log.info("短信平台,重发,查询到NotifyTask参数:{}", JSON.toJSONString(notifyTaskInfo));
		// 查询事件信息
		MessageEvent messageEvent = messageEventService.findOne(notifyTaskInfo.getEventId());
		log.info("短信平台,重发,查询到MessageEvent参数:{}", JSON.toJSONString(messageEvent));
		if (notifyTaskInfo != null) {
			String taskParam = notifyTaskInfo.getTaskParam();
			MessageNotifyRequestDto notifyRequestDto = JSONObject.parseObject(taskParam, MessageNotifyRequestDto.class);
			log.info("短信平台,重发,中间参数MessageNotifyRequestDto信息:{}",notifyRequestDto);
			NotifyTask notifyTask = BeanUtils.copyProperties(notifyTaskInfo, NotifyTask.class);
			notifyTask.setTaskId(notifyTaskInfo.getTaskId());
			log.info("短信平台,重发,中间参数notifyTask信息:{}",notifyRequestDto);
			MessageNotify messageNotify = new MessageNotify(notifyTask, messageEvent, notifyRequestDto,notifyTaskInfo.getSendCnt());
			String messageContent = JSONUtil.toJsonStr(messageNotify);
			//判断是否有重试次数,为true还有次数
			if(sendMessageService.retryCountResidue(messageNotify)){
				log.info("短信平台,重发,放入消息队列");
				rabbitService.sendMsgDelay(mqExchangeConfig.getExchangeName(), config.getRouteKey(), messageContent, notifyTaskInfo.getSendCnt());
			}else{
				updateTaskResByStatus(reqDto, "C");
			}
		}
		return R.ok();
	}

	/**
	 * 查询消息事件通知记录
	 *
	 * @param reqDto
	 * @return
	 */
	private NotifyLogDto getNotifyLogInfo(MessageNotifyReqDto reqDto) {
		if (StringUtils.isEmpty(reqDto.getTaskNo())){
			return null;
		}
		LambdaQueryWrapper<NotifyLog> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(NotifyLog::getRespContent, reqDto.getTaskNo());
		NotifyLog notifyLog = notifyLogService.getOne(queryWrapper);
		return notifyLog == null ? null:BeanUtils.copyProperties(notifyLog, NotifyLogDto.class);
	}

	/**
	 * 查询消息事件通知任务
	 *
	 * @param reqDto
	 * @return
	 */
	private NotifyTaskDto getNotifyTaskInfo(MessageNotifyReqDto reqDto) {
		NotifyLogDto notifyLogInfo = getNotifyLogInfo(reqDto);
		LambdaQueryWrapper<NotifyTask> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(StringUtils.isNotEmpty(notifyLogInfo.getTaskId()), NotifyTask::getTaskId, notifyLogInfo.getTaskId());
		NotifyTask notifyTask = notifyTaskService.getOne(queryWrapper);
		return BeanUtils.copyProperties(notifyTask, NotifyTaskDto.class);
	}

}
