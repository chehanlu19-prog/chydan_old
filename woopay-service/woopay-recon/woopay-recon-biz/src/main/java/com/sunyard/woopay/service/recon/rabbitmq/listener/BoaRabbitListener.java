package com.sunyard.woopay.service.recon.rabbitmq.listener;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.service.recon.entity.BoaTempBills;
import com.sunyard.woopay.service.recon.entity.BoaTempBusiness;
import com.sunyard.woopay.service.recon.service.BoaDataBillsService;
import com.sunyard.woopay.service.recon.service.BoaDataBusinessService;
import com.sunyard.woopay.service.recon.service.BoaTempBillsService;
import com.sunyard.woopay.service.recon.service.BoaTempBusinessService;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.ProcessEngine;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.task.Task;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/13 0013 20:29
 * @Description: 对账节点完成，跳转下一节点
 */
@Slf4j
@Component
public class BoaRabbitListener {

	@Autowired
	private BoaTempBillsService boaTempBillsService;

	@Autowired
	private BoaTempBusinessService boaTempBusinessService;

	@Autowired
	private BoaDataBillsService boaDataBillsService;

	@Autowired
	private BoaDataBusinessService boaDataBusinessService;

    /**
     * 监听队列
     * @param messageDto
     * @param channel
     * @param message
     * @throws IOException
     */
    @RabbitListener(queues="${recon.queue.name}")
    @RabbitHandler
    public void boaRabbitHandler(MessageDto messageDto, Channel channel, Message message) throws IOException {
		log.info("对账，监听队列收到：{}", messageDto);
    	try {
            // 取出消息数据，取得记账主流水号
            JSONObject jsonObject = JSONObject.parseObject(messageDto.getMessageData());
			String processInstanceId = jsonObject.getString("processInstanceId");
			Thread.sleep(3000);

			Map<String, Object> variables = new HashMap<>(4);
			variables.put("flag", "true");
			ProcessEngine processEngine = ProcessEngines.getDefaultProcessEngine();
			Task task = processEngine.getTaskService()
					.createTaskQuery()
					.processInstanceId(processInstanceId)
					.singleResult();
			// 消息队列，移除消息
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
			// 提交完成任务
			processEngine.getTaskService().complete(task.getId(), variables);

			/*if(StringUtils.equals(task.getTaskDefinitionKey(), "BillCompare")){
				String processId = jsonObject.getString("processId");
				// 对账结束，清除业务数据，只保留结果明细数据
				deleteBillData(processId);
			}*/
        } catch (Exception e) {
            log.error("对账执行失败，data:{}", messageDto, e);
			// 消息队列，移除消息
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        }
    }

	/**
	 * 删除对账数据
	 * @param processId
	 */
	private void deleteBillData(String processId){
		boaTempBillsService.remove(Wrappers.lambdaQuery(BoaTempBills.class).eq(BoaTempBills::getProcessId, processId));
		boaTempBusinessService.remove(Wrappers.lambdaQuery(BoaTempBusiness.class).eq(BoaTempBusiness::getProcessId, processId));
	}

}
