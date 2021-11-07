package com.sunyard.woopay.service.account.listener;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.BizTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.BizUserTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.UserApplyEnum;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.account.config.RuleConfig;
import com.sunyard.woopay.service.account.dto.detail.info.SettleAcctInfo;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.res.CusApplyQueryProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.open.mchApplications.res.MchApplyQueryProvideRespDto;
import com.sunyard.woopay.service.account.entity.*;
import com.sunyard.woopay.service.account.enums.AcctAuthError;
import com.sunyard.woopay.service.account.handler.UserApplyHandler;
import com.sunyard.woopay.service.account.rabbitmq.RabbitService;
import com.sunyard.woopay.service.account.rabbitmq.config.ApplyRabbitConfig;
import com.sunyard.woopay.service.account.service.*;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.entity.BizSysInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/13 0013 20:29
 * @Description: 用户进件结果轮询
 */
@Slf4j
@Component
public class PollUserApplyRabbitListener {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private RuleConfig ruleConfig;

    @Autowired
    private RabbitService rabbitService;

    @Autowired
    private ApplyRabbitConfig rabbitDirectConfig;

    @Autowired
    private TxnBaseFeign txnBaseFeign;

    @Autowired
    private VUsrInfoService vUsrInfoService;

    @Autowired
    private UserApplyHandler userApplyHandler;

    @Autowired
    private VAccountRouteInfoService vAccountRouteInfoService;

    @Autowired
    private VUserApplicationService vUserApplicationService;

    @Autowired
    private VAccountApplyLogService vAccountApplyLogService;

    @Autowired
    private VAccountRouteUsrDefaultService vAccountRouteUsrDefaultService;

    /**
     * 监听队列
     * @param messageDto
     * @param channel
     * @param message
     * @throws IOException
     */
    @RabbitListener(queues="${account.apply.queue.name}")
    @RabbitHandler
    public void userApplyRabbitHandler(MessageDto messageDto, Channel channel, Message message) throws IOException {
        try {
            log.info("用户进件结果查询，监听队列收到：{}", messageDto);
            if(messageDto.getNotifyCount() > ruleConfig.pollQueryRule().size()){
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
                return;
            }
            // 解析消息数据
            JSONObject jsonObject = JSONObject.parseObject(messageDto.getMessageData());
            String applyId = jsonObject.getString("applyId");
            VAccountApplyLog vAccountApplyLog = vAccountApplyLogService.getOne(
                    Wrappers.<VAccountApplyLog>lambdaQuery()
                            .eq(VAccountApplyLog::getApplyId, applyId));
            // 若已明确成功或失败，从队列中移除
            if(StringUtils.equals(UserApplyEnum.APPLY_SUCCESS.getCode(), vAccountApplyLog.getStatus())
                    || StringUtils.equals(UserApplyEnum.APPLY_FAIL.getCode(), vAccountApplyLog.getStatus())){
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
                return;
            }
            switch (BizUserTypeEnum.get(vAccountApplyLog.getUserType())) {
                case PERSON:
                    // 个人用户进件结果查询
                    ResponseDto responseDto = userApplyHandler.cusApplyQuery(vAccountApplyLog.getApplyId(), vAccountApplyLog.getBackApplyId());
                    log.info("个人用户进件结果查询，响应：{}", JSONObject.toJSON(responseDto));
                    if(null == responseDto || responseDto.getBizContent() == null){
                        throw new AccountException("UNKNOW-PERSON-ERROR", "个人用户进件结果未知");
                    }
                    // 更新用户进件结果
                    dealCusApplyQueryResult(responseDto, vAccountApplyLog);
                    break;
                case MERCHANT:
                    // 二级商户进件结果查询
                    ResponseDto responseDto1 = userApplyHandler.mchApplyQuery(vAccountApplyLog.getApplyId(), vAccountApplyLog.getBackApplyId());
                    log.info("二级商户进件结果查询，响应：{}", JSONObject.toJSON(responseDto1));
                    if(null == responseDto1 || responseDto1.getBizContent() == null){
                        throw new AccountException("UNKNOW-MERCHANT-RESULT", "二级商户进件结果未知");
                    }
                    // 更新二级商户进件结果
                    dealMchApplyQueryResult(responseDto1, vAccountApplyLog);
                    break;
                default:
                    throw new RuntimeException("（"+vAccountApplyLog.getBizUsrId()+"）用户类型异常，不支持进件");
            }

        } catch (AccountException e) {
            // 可重试
            log.error("用户进件结果查询，异常未知，data:{}", JSONObject.toJSON(messageDto), e);
            retryToMQ(messageDto);

        } catch (Exception e) {
            // 不可重试
            log.error("用户进件结果查询，处理失败，data:{}", JSONObject.toJSON(messageDto), e);
        } finally {
            // 移除队列
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        }
    }

    /**
     * 重新放入队列
     * @param messageDto
     */
    private void retryToMQ(MessageDto messageDto){
        int notifyCount = messageDto.getNotifyCount();
        notifyCount ++;
        messageDto.setNotifyCount(notifyCount);
        // 延时时间
        Integer delayTime = ruleConfig.pollQueryRule().get(messageDto.getNotifyCount());
        rabbitService.sendMsgDelay(rabbitDirectConfig.getAccountApplyExchangeName(), rabbitDirectConfig.getAccountApplyRouteKey(), messageDto, delayTime);
    }

    /**
     * 处理个人用户进件查询结果
     * @param responseDto
     * @param vAccountApplyLog
     */
    private void dealCusApplyQueryResult(ResponseDto responseDto, VAccountApplyLog vAccountApplyLog){
        if(responseDto.isSuccess()){
            // 转换
            CusApplyQueryProvideRespDto cusApplyQueryProvideRespDto = ConvertUtils
                    .convertData(responseDto.getBizContent(), CusApplyQueryProvideRespDto.class);
            switch (UserApplyEnum.get(cusApplyQueryProvideRespDto.getApplyStatus())){
                case APPLY_SUCCESS:
                    // 绑定账户信息
                    String refSettleAcctId = cusApplyQueryProvideRespDto.getSettleAcctId();
                    String refSysUserId = cusApplyQueryProvideRespDto.getRefSysUserId();
                    VSettleAcctInfo vSettleAcctInfo = packSettleAcct(vAccountApplyLog, refSettleAcctId, refSysUserId);
                    // 电子账簿
                    String refBalanceAcctId = cusApplyQueryProvideRespDto.getRefBalanceAcctId();
                    String refBalanceAcctNo = cusApplyQueryProvideRespDto.getRefBalanceAcctNo();
                    String refSysId= vSettleAcctInfo.getRefSysId();
                    VBalanceAcctInfo vBalanceAcctInfo = packBalanceAcct(vAccountApplyLog, refBalanceAcctId, refBalanceAcctNo, refSysUserId, refSysId);
                    // 更新进件流水状态、电子账簿、绑定账户
                    vAccountApplyLog.setBackApplyId(cusApplyQueryProvideRespDto.getBackApplyId());
                    vAccountApplyLog.setBackData(JSONObject.toJSONString(cusApplyQueryProvideRespDto));
                    vAccountApplyLog.setStatus(UserApplyEnum.APPLY_SUCCESS.getCode());
                    // 处理用户默认账户路由编号（B2B）
                    VAccountRouteUsrDefault routeUsrDefault = buildUserDefaultRoute(vAccountApplyLog.getBizSysId(), vAccountApplyLog.getBizUsrId(), vAccountApplyLog.getAccountRouteId());
                    userApplyHandler.initUserApply(vAccountApplyLog, vSettleAcctInfo, vBalanceAcctInfo, routeUsrDefault);
                    updateUserApplication(vAccountApplyLog);
                    break;
                case APPLY_FAIL:
                    // 更新进件流水状态
                    vAccountApplyLog.setStatus(UserApplyEnum.APPLY_FAIL.getCode());
                    vAccountApplyLog.setErrCode(cusApplyQueryProvideRespDto.getFailedReason());
                    vAccountApplyLog.setErrMessage(cusApplyQueryProvideRespDto.getFailedReason());
                    vAccountApplyLogService.update(vAccountApplyLog);
                    updateUserApplication(vAccountApplyLog);
                    break;
                default:
                    throw new AccountException("EXECUTE-PERSON-RESULT", "查询个人用户进件结果，状态未知");
            }
        } else if (responseDto.isFail()){
            // 明确失败
            vAccountApplyLog.setStatus(UserApplyEnum.APPLY_FAIL.getCode());
            vAccountApplyLog.setErrCode(responseDto.getSubCode());
            vAccountApplyLog.setErrMessage(responseDto.getSubMsg());
            vAccountApplyLogService.update(vAccountApplyLog);
            updateUserApplication(vAccountApplyLog);
        } else {
            throw new AccountException("EXECUTE-PERSON-RESULT", "查询个人用户进件结果，状态未知");
        }
    }

    /**
     * 处理二级商户进件查询结果
     * @param responseDto
     * @param vAccountApplyLog
     */
    private void dealMchApplyQueryResult(ResponseDto responseDto, VAccountApplyLog vAccountApplyLog){
        if(responseDto.isSuccess()){
            // 转换
            MchApplyQueryProvideRespDto mchApplyQueryProvideRespDto = ConvertUtils
                    .convertData(responseDto.getBizContent(), MchApplyQueryProvideRespDto.class);
            switch (UserApplyEnum.get(mchApplyQueryProvideRespDto.getApplyStatus())){
                case APPLY_SUCCESS:
                    // 绑定账户信息
                    String refSettleAcctId = mchApplyQueryProvideRespDto.getSettleAcctId();
                    String refSysUserId = mchApplyQueryProvideRespDto.getMchId();
                    VSettleAcctInfo vSettleAcctInfo = packSettleAcct(vAccountApplyLog, refSettleAcctId, refSysUserId);
                    // 电子账簿
                    String refBalanceAcctId = mchApplyQueryProvideRespDto.getRefBalanceAcctId();
                    String refBalanceAcctNo = mchApplyQueryProvideRespDto.getRefBalanceAcctNo();
                    String refSysId= vSettleAcctInfo.getRefSysId();
                    VBalanceAcctInfo vBalanceAcctInfo = packBalanceAcct(vAccountApplyLog, refBalanceAcctId, refBalanceAcctNo, refSysUserId, refSysId);
                    // 更新进件流水状态、电子账簿、绑定账户
                    vAccountApplyLog.setBackApplyId(mchApplyQueryProvideRespDto.getBackApplyId());
                    vAccountApplyLog.setBackData(JSONObject.toJSONString(mchApplyQueryProvideRespDto));
                    vAccountApplyLog.setStatus(UserApplyEnum.APPLY_SUCCESS.getCode());
                    // 处理用户默认账户路由编号（B2B）
                    VAccountRouteUsrDefault routeUsrDefault = buildUserDefaultRoute(vAccountApplyLog.getBizSysId(), vAccountApplyLog.getBizUsrId(), vAccountApplyLog.getAccountRouteId());
                    userApplyHandler.initUserApply(vAccountApplyLog, vSettleAcctInfo, vBalanceAcctInfo, routeUsrDefault);
                    updateUserApplication(vAccountApplyLog);
                    break;
                case APPLY_FAIL:
                    // 更新进件流水状态（失败）
                    vAccountApplyLog.setStatus(UserApplyEnum.APPLY_FAIL.getCode());
                    vAccountApplyLog.setErrMessage(mchApplyQueryProvideRespDto.getFailedReason());
                    vAccountApplyLogService.update(vAccountApplyLog);
                    updateUserApplication(vAccountApplyLog);
                    break;
                case APPLY_EXECUTE:
                    // 更新进件流水状态（进件中）
                    vAccountApplyLog.setStatus(UserApplyEnum.APPLY_EXECUTE.getCode());
                    vAccountApplyLog.setAcctValidation(mchApplyQueryProvideRespDto.getAcctValidation());
                    vAccountApplyLogService.update(vAccountApplyLog);
                    break;
                default:
                    throw new AccountException("EXECUTE-MERCHANT-RESULT-UNKNOW", "查询二级商户进件结果，状态未知");
            }
        } else if (responseDto.isFail()){
            // 明确失败
            vAccountApplyLog.setStatus(UserApplyEnum.APPLY_FAIL.getCode());
            vAccountApplyLog.setErrCode(responseDto.getSubCode());
            vAccountApplyLog.setErrMessage(responseDto.getSubMsg());
            vAccountApplyLogService.update(vAccountApplyLog);
            updateUserApplication(vAccountApplyLog);
        } else {
            throw new AccountException("EXECUTE-MERCHANT-RESULT", "查询二级商户进件结果，状态未知");
        }
    }

    /**
     * 组装绑定账户信息
     * @param vAccountApplyLog
     * @param refSettleAcctId
     * @param refSysUserId
     * @return
     */
    private VSettleAcctInfo packSettleAcct(VAccountApplyLog vAccountApplyLog, String refSettleAcctId, String refSysUserId) {
        JSONObject jsonObject = JSON.parseObject(vAccountApplyLog.getReqApplyData());
        // 从请求数据中，获取账户信息
        SettleAcctInfo settleAcctInfo = JSON.toJavaObject(JSONObject
                .parseObject(jsonObject.getString("settleAcctInfo")), SettleAcctInfo.class);
        VSettleAcctInfo vSettleAcctInfo = new VSettleAcctInfo();
        vSettleAcctInfo.setBizUsrId(vAccountApplyLog.getBizUsrId());
        VAccountRouteInfo vAccountRouteInfo = vAccountRouteInfoService.getOne(
                Wrappers.<VAccountRouteInfo>lambdaQuery().eq(VAccountRouteInfo::getAccountRouteId, vAccountApplyLog.getAccountRouteId()));
        if(null == vAccountRouteInfo){
            // 账户路由不存在
            throw new AuthValidateException(AcctAuthError.ACCOUNT_ROUTE_NOT_CONFIGURED);
        }
        vSettleAcctInfo.setRefSysId(vAccountRouteInfo.getAccountSysId());
        vSettleAcctInfo.setRefSysUserId(refSysUserId);
        vSettleAcctInfo.setRefSettleAcctId(refSettleAcctId);
        vSettleAcctInfo.setBankAcctType(settleAcctInfo.getType());
        vSettleAcctInfo.setBankCode(settleAcctInfo.getBankCode());
        vSettleAcctInfo.setBankAddressCode(settleAcctInfo.getBankAddressCode());
        vSettleAcctInfo.setBankBranchCode(settleAcctInfo.getBankBranchCode());
        vSettleAcctInfo.setBankAcctNo(settleAcctInfo.getBankAcctNo());
        vSettleAcctInfo.setBankAcctName(settleAcctInfo.getName());
        return vSettleAcctInfo;
    }


    /**
     * 组装电子账簿
     * @param vAccountApplyLog
     * @param refBalanceAcctId
     * @param refBalanceAcctNo
     * @param refSysUserId
     * @return
     */
    private VBalanceAcctInfo packBalanceAcct(VAccountApplyLog vAccountApplyLog, String refBalanceAcctId, String refBalanceAcctNo, String refSysUserId, String refSysId) {
        VBalanceAcctInfo vBalanceAcctInfo = new VBalanceAcctInfo();
        vBalanceAcctInfo.setSubBalanceAcctId(sequence.nextNo());
        vBalanceAcctInfo.setRefSysId(refSysId);
        vBalanceAcctInfo.setBizUserId(vAccountApplyLog.getBizUsrId());
        vBalanceAcctInfo.setRefBalanceAcctId(refBalanceAcctId);
        vBalanceAcctInfo.setRefBalanceAcctNo(refBalanceAcctNo);
        vBalanceAcctInfo.setRefSysUserId(refSysUserId);
        vBalanceAcctInfo.setBizUserId(vAccountApplyLog.getBizUsrId());
        return vBalanceAcctInfo;
    }

    /**
     * 组件用户默认账户路由
     * @param bizUsrId
     * @param accountRouteId
     * @return
     */
    private VAccountRouteUsrDefault buildUserDefaultRoute(String bizSysId, String bizUsrId, String accountRouteId){
        // 查询业务系统
        R result = txnBaseFeign.findOneBizSys(bizSysId, SecurityConstants.FROM_IN);
        BizSysInfo bizSysInfo = JSONUtil.toBean(JSONUtil.parseObj(result.getData()), BizSysInfo.class);
        if (result.getData() == null) {
            throw new AuthValidateException(AcctAuthError.INVALID_BIZSYS_ID);
        }
        if(StringUtils.equals(bizSysInfo.getType(), BizTypeEnum.ONLINE.getCode())){
            // B2C场景，不需要设置
            return null;
        }
        VAccountRouteUsrDefault routeUsrDefault = vAccountRouteUsrDefaultService.getOne(
                Wrappers.<VAccountRouteUsrDefault>lambdaQuery()
                        .eq(VAccountRouteUsrDefault::getBizUsrId, bizUsrId));
        log.info("VAccountRouteUsrDefault：{}", JSONObject.toJSON(routeUsrDefault));
        if(null == routeUsrDefault){
            // 未配置默认账户路由，这时候创建下
            routeUsrDefault = new VAccountRouteUsrDefault();
            routeUsrDefault.setBizUsrId(bizUsrId);
            routeUsrDefault.setAccountRouteId(accountRouteId);
            return routeUsrDefault;
        }
        return null;
    }


    /**
     * 用户进件申请表更新
     * @param vAccountApplyLog
     */
    private void updateUserApplication(VAccountApplyLog vAccountApplyLog) {
        VUserApplication vUserApplication = new VUserApplication();
        vUserApplication.setApplyId(vAccountApplyLog.getReqApplyId());
        vUserApplication.setResApplyId(vAccountApplyLog.getApplyId());
        vUserApplication.setApplyResult(vAccountApplyLog.getStatus());
        vUserApplication.setAcctValidation(vAccountApplyLog.getAcctValidation());
        vUserApplicationService.updateById(vUserApplication);

        VUsrInfo vUsrInfoOne = vUsrInfoService.getOne(
                Wrappers.lambdaQuery(VUsrInfo.class)
                        .eq(VUsrInfo::getBizUsrId, vAccountApplyLog.getBizUsrId())
                        .eq(VUsrInfo::getUsrType, vAccountApplyLog.getUserType()));
        vUsrInfoOne.setApplyFlag(vAccountApplyLog.getStatus());
        vUsrInfoService.updateById(vUsrInfoOne);
    }
}
