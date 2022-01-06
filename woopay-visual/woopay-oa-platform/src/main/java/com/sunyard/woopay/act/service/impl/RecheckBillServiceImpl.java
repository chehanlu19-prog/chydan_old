/*
 *    Copyright (c) 2018-2025, woopay All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: woopay
 */

package com.sunyard.woopay.act.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.act.dto.RecheckBillDto;
import com.sunyard.woopay.act.dto.RefundOrdDto;
import com.sunyard.woopay.act.entity.RecheckBill;
import com.sunyard.woopay.act.mapper.RecheckBillMapper;
import com.sunyard.woopay.act.service.RecheckBillService;
import com.sunyard.woopay.common.core.constant.enums.TaskStatusEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.data.tenant.TenantContextHolder;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.IdentityService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.impl.identity.Authentication;
import org.activiti.engine.impl.persistence.entity.ProcessDefinitionEntity;
import org.activiti.engine.impl.pvm.process.ActivityImpl;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author woopay
 * @date 2018-09-27
 */
@Service
@AllArgsConstructor
@Slf4j
public class RecheckBillServiceImpl extends ServiceImpl<RecheckBillMapper, RecheckBill> implements RecheckBillService {

    private final TaskService taskService;
    private final RuntimeService runtimeService;
    private final IdentityService identityService;
    private static final String FLAG = "已阅";
    private final RepositoryService repositoryService;
    private final RecheckBillMapper recheckIdMapper;

    /**
     * 启动流程、更新状态
     *
     * @param recheckId
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveStartProcess(Integer recheckId) {
        RecheckBill recheckBill = recheckIdMapper.selectById(recheckId);
        recheckBill.setState(TaskStatusEnum.CHECK.getStatus());

        String key = recheckBill.getClass().getSimpleName();
        String businessKey = key + "_" + recheckBill.getRecheckId();
        identityService.setAuthenticatedUserId(SecurityUtils.getUser().getUsername());
        runtimeService.startProcessInstanceByKeyAndTenantId(key, businessKey,
                String.valueOf(TenantContextHolder.getTenantId()));
        recheckIdMapper.updateById(recheckBill);

        return Boolean.TRUE;
    }

    /**
     * 通过任务ID查询任务信息关联申请单信息
     *
     * @param taskId
     * @return
     */
    @Override
    public RecheckBillDto getTaskById(String taskId) {
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        ProcessInstance pi = runtimeService.createProcessInstanceQuery().processInstanceId(task.getProcessInstanceId())
                .singleResult();

        String businessKey = pi.getBusinessKey();
        if (StrUtil.isNotBlank(businessKey)) {
            businessKey = businessKey.split("_")[1];
        }

        List<String> comeList = findOutFlagListByTaskId(task, pi);
        RecheckBill recheckBill = recheckIdMapper.selectById(businessKey);

        RecheckBillDto recheckBillDto = new RecheckBillDto();
        BeanUtils.copyProperties(recheckBill, recheckBillDto);
        recheckBillDto.setTaskId(taskId);
        recheckBillDto.setTime(task.getCreateTime());
        recheckBillDto.setFlagList(comeList);
        return recheckBillDto;
    }

    @Override
    public RecheckBillDto getTaskByProcessInstanceId(String taskId) {
        Task task = taskService.createTaskQuery().processInstanceId(taskId).singleResult();
        ProcessInstance pi = runtimeService.createProcessInstanceQuery().processInstanceId(task.getProcessInstanceId())
                .singleResult();

        String businessKey = pi.getBusinessKey();
        if (StrUtil.isNotBlank(businessKey)) {
            businessKey = businessKey.split("_")[1];
        }

        List<String> comeList = findOutFlagListByTaskId(task, pi);
        RecheckBill recheckBill = recheckIdMapper.selectById(businessKey);

        RecheckBillDto recheckBillDto = new RecheckBillDto();
        BeanUtils.copyProperties(recheckBill, recheckBillDto);
        recheckBillDto.setTaskId(taskId);
        recheckBillDto.setTime(task.getCreateTime());
        recheckBillDto.setFlagList(comeList);
        return recheckBillDto;
    }

    /**
     * 提交任务
     *
     * @param recheckBillDto
     * @return
     */
    @Override
    public Boolean submitTask(RecheckBillDto recheckBillDto) {
        String taskId = recheckBillDto.getTaskId();
        String message = (!StrUtil.isEmpty(recheckBillDto.getComment()) ? recheckBillDto.getComment() : "无");
        Integer id = recheckBillDto.getRecheckId();
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        String processInstanceId = task.getProcessInstanceId();
        Authentication.setAuthenticatedUserId(SecurityUtils.getUser().getUsername());
        taskService.addComment(taskId, processInstanceId, message);
        taskService.setAssignee(taskId, SecurityUtils.getUser().getUsername());
        Map<String, Object> variables = new HashMap<>(4);
        variables.put("flag", recheckBillDto.getTaskFlag());
        taskService.complete(taskId, variables);
        ProcessInstance pi = runtimeService.createProcessInstanceQuery().processInstanceId(processInstanceId).singleResult();
        if (pi == null) {
            RecheckBill bill = new RecheckBill();
            bill.setRecheckId(id);
            bill.setState(StrUtil.equals(TaskStatusEnum.OVERRULE.getDescription(), recheckBillDto.getTaskFlag())
                    ? TaskStatusEnum.OVERRULE.getStatus() : TaskStatusEnum.COMPLETED.getStatus());
            recheckIdMapper.updateById(bill);
        }
        return null;
    }

    @Override
    public Map<String, Object> taskCreate(RefundOrdDto refundOrdDto) {
        RecheckBill recheckBill = new RecheckBill();
//		refundOrdDto.setSellerId(SecurityUtils.getUser().getId());
        recheckBill.setContent(JSONUtil.toJsonStr(refundOrdDto));
        recheckBill.setType(refundOrdDto.getType());
        recheckBill.setUsername(SecurityUtils.getUser().getUsername());
        recheckBill.setState(TaskStatusEnum.CHECK.getStatus());
        recheckBill.setCreateTime(LocalDateTime.now());
        recheckBill.setUpdateTime(LocalDateTime.now());
        recheckBill.setObjId(refundOrdDto.getMchOrdId());
        String key = recheckBill.getClass().getSimpleName();
        //生成业务表数据
        baseMapper.insert(recheckBill);
        String businessKey = key + "_" + recheckBill.getRecheckId();
        Authentication.setAuthenticatedUserId(SecurityUtils.getUser().getUsername());
        //创建任务
        ProcessInstance instance = runtimeService.startProcessInstanceByKeyAndTenantId(key, businessKey, String.valueOf(TenantContextHolder.getTenantId()));
        String instanceid = instance.getId();
        recheckBill.setProcessId(instanceid);
        //关联任务和业务表
        baseMapper.updateById(recheckBill);
        Map<String, Object> data = new HashMap<String, Object>();
        data.put("code", "1000");
        data.put("data", Boolean.TRUE);
        return data;
    }

    /**
     * 审核
     *
     * @param recheckBillDto
     * @return
     */
    @Override
    public Boolean recheckTaskSubmit(RecheckBillDto recheckBillDto) {
        String taskId = recheckBillDto.getTaskId();
        String message = recheckBillDto.getComment();
        Integer id = recheckBillDto.getRecheckId();
        String flag = recheckBillDto.getTaskFlag();
        //获取任务
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();

        String processInstanceId = task.getProcessInstanceId();
        Authentication.setAuthenticatedUserId(SecurityUtils.getUser().getUsername());
        if (("同意").equals(flag)) {
            RecheckBill recheckBill = baseMapper.selectById(id);
            //调用退款接口
            ApiRespDto apiRespDto = orderRefound(recheckBill.getContent());
            log.info("发起退款返回信息{}", apiRespDto.getSubMsg());
            if (("10000").equals(apiRespDto.getCode())) {

                taskService.addComment(taskId, processInstanceId, (message == null) ? flag : message);
            } else {
                //写入批注 退款失败则驳回
                taskService.addComment(taskId, processInstanceId, apiRespDto.getSubMsg());
                flag = "驳回";

            }
        } else {
            //写入批注
            taskService.addComment(taskId, processInstanceId, (message == null) ? flag : message);
        }
        //设置代理人
        taskService.setAssignee(taskId, SecurityUtils.getUser().getUsername());
        Map<String, Object> variables = new HashMap<>(4);
        variables.put("flag", flag);

        //完成节点流程
        taskService.complete(taskId, variables);
        ProcessInstance pi = runtimeService.createProcessInstanceQuery().processInstanceId(processInstanceId)
                .singleResult();
        if (pi == null) {
            RecheckBill bill = new RecheckBill();
            bill.setRecheckId(id);
            bill.setState(StrUtil.equals(TaskStatusEnum.OVERRULE.getDescription(), recheckBillDto.getTaskFlag())
                    ? TaskStatusEnum.OVERRULE.getStatus() : TaskStatusEnum.COMPLETED.getStatus());
            baseMapper.updateById(bill);
        }
        return null;
    }

    @Override
    public ApiRespDto orderRefound(String jsonContent) {
        RefundOrdDto refundOrdDto = JSONObject.parseObject(jsonContent, RefundOrdDto.class);
//		JSONObject bizContent=jsonobject.getJSONObject("bizContent");
//var formData={type:'order',bizContent:'',bizSysId:id,transCode:'0001',"version":"1.0","signType":"RSA2","reqDate":reqDate,"reqTime":reqTime,sign:"111"}
        ApiReqDto apiReqDto = new ApiReqDto();
        apiReqDto.setVersion("1.0");
        apiReqDto.setSignType("RSA2");
        apiReqDto.setTransCode("0001");
        apiReqDto.setSign("111");
//		apiReqDto.setBizSysId(refundOrdDto.getBizSysId());
        apiReqDto.setReqDate(DateUtils.getDateTime("yyyyMMdd"));
        apiReqDto.setReqTime(DateUtils.getDateTime("HHmmss"));
//		OrderRefundReqDto orderRefundReqDto= JsonUtils.toBean(jsonContent,OrderRefundReqDto.class);
//		apiReqDto.setBizContent(orderRefundReqDto);
//		return woopayCoreFeign.orderRefundOrd(apiReqDto);
        return null;
    }

    @Override
    public Boolean checkTask(String mchOrdId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq(mchOrdId != null, "obj_id", mchOrdId).ne("state", "2");
        return SqlHelper.retBool(baseMapper.selectCount(queryWrapper));
    }

    private List<String> findOutFlagListByTaskId(Task task, ProcessInstance pi) {
        // 查询ProcessDefinitionEntiy对象
        ProcessDefinitionEntity processDefinitionEntity = (ProcessDefinitionEntity) repositoryService
                .getProcessDefinition(task.getProcessDefinitionId());

        ActivityImpl activityImpl = processDefinitionEntity.findActivity(pi.getActivityId());
        // 获取当前活动完成之后连线的名称
        List<String> nameList = activityImpl.getOutgoingTransitions().stream().map(pvm -> {
            String name = (String) pvm.getProperty("name");
            return StrUtil.isNotBlank(name) ? name : FLAG;
        }).collect(Collectors.toList());
        return nameList;
    }


}
