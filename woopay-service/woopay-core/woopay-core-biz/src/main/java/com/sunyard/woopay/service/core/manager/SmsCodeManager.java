package com.sunyard.woopay.service.core.manager;

import cn.hutool.json.JSONUtil;
import com.kuye.chydan.api.common.constant.enums.ChannelTypeEnum;
import com.kuye.chydan.api.common.constant.enums.MessageTransType;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.common.core.dto.v2.WoopayUser;
import com.kuye.chydan.service.message.api.feign.ChydanMessageNotifyFeign;
import com.kuye.chydan.service.message.dto.*;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.OrganTypeEnum;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.service.core.dto.req.SmsReqDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @author ：hwx
 * @date ：Created in 2022/5/20 15:42
 * @description：短信发送接口
 * @modified By：
 * @version: 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SmsCodeManager {

    @Autowired(required = false)
    private ChydanMessageNotifyFeign messageNotifyFeign;



    private final StringRedisTemplate stringRedisTemplate;

    public NewApiRespDto phoneSmsCode(SmsReqDto smsReqDto){
        WoopayUser woopayUser= SecurityUtils.getUser();
        if(StringUtils.isEmpty(woopayUser.getPhone())){
            return NewApiRespDto.fail("USER_PHONE_FAIL","发送失败！先绑定手机号");
        }
//        if(!withdrawalSmsReqDto.getPhoneNumber().equals(woopayUser.getPhone())){
//            return Rresult.failed("USER_PHONE_ERROR","发送失败，请使用本人绑定的手机号");
//        }
        String type="";
        switch (smsReqDto.getType()){
            case "CLOSE":return sendSmsCodeAuto(woopayUser.getPhone(),"关闭");

            case "OPEN":return sendSmsCodeAuto(woopayUser.getPhone(),"开启");
            default:return sendSmsCode(woopayUser.getPhone(), smsReqDto.getType(), smsReqDto.getAmount());
        }
//        if("OPEN".equals(smsReqDto.getType())){
//            //发送开启自动提现验证码
//            return sendSmsCodeAuto(woopayUser.getPhone());
//        }else {
//
//        }
    }


    public NewApiRespDto sendSmsCode(String phoneNumber,String type,String amout){
        ApiRespContentDto respDto=new ApiRespContentDto();
        String redisKey="";
        String redisPhone="";
        if("01".equals(type)){
            type="提现";
            //存放验证码的key
            redisKey="phone:smsCode:withdraw:";
            //存放手机号发送次数的key
            redisPhone="phone:life:withdraw:";
        }else if("02".equals(type)){
            type="划转";
            //存放验证码的key
            redisKey="phone:smsCode:trans:";
            //存放手机号发送次数的key
            redisPhone="phone:life:trans:";
        }

        //key=smsCode:seconds:xxxxx(12345678901)  value:phoneNumber
        //判断60s内是否重复发送验证码
        String flag=stringRedisTemplate.opsForValue().get(redisPhone+phoneNumber);
        if(!StringUtils.isEmpty(flag)){
            log.info("60s内不允许重复发送短信");
            return NewApiRespDto.fail("FAIL","验证码发送失败！稍后再试");

        }
        String code=createRandom(true,6);
        log.info("发送手机短信验证码，手机号:{},验证码:{}",phoneNumber,code);

		MessageSendNotifyRequestDto sendMessageNotifyReqDto = new MessageSendNotifyRequestDto();
		sendMessageNotifyReqDto.setRouteMeth(ChannelTypeEnum.SMS.getCode());
		sendMessageNotifyReqDto.setTransType(MessageTransType.WITHDRAW_TRANS_SMS_CODE.getCode());
		sendMessageNotifyReqDto.setReceiveType(OrganTypeEnum.PLATFORM.getType());
        EventReqParam eventParam = new EventReqParam();
        eventParam.setReceiver(phoneNumber);
        Map map = new HashMap();
        map.put("smsCode",code);
        map.put("type",type);
        map.put("amount",amout);
        eventParam.setTemplateParam(map);
        sendMessageNotifyReqDto.setEventParam(eventParam);
        log.info("调消息中心入参,{}",sendMessageNotifyReqDto);
        try {
			SingleResponse result = messageNotifyFeign.sendMessage(sendMessageNotifyReqDto, SecurityConstants.FROM_IN);
//            MessageNotifyResponseDto dto= ConvertUtils.convertData(result.getData(),MessageNotifyResponseDto.class);

            if (!result.isSuccess()){
                log.info("短信发送事件至消息中心失败",JSONUtil.toJsonStr(result));
                return NewApiRespDto.fail("FAIL","验证码发送失败！稍后再试");

            }
            log.info("调消息中心出参,{}",result);
            //手机验证码存入redis 过期时间为2分钟 key smsCode:xxxxxx(12345678901) value:code
            stringRedisTemplate.opsForValue().set(redisKey+phoneNumber,code,300, TimeUnit.SECONDS);
//            redisPhone.append(phoneNumber);
            stringRedisTemplate.opsForValue().set(redisPhone.toString(),phoneNumber,60,TimeUnit.SECONDS);
            log.info("发送成功！短信验证码存入redis【key:{},value:{}】",redisKey,code);
            return NewApiRespDto.success();
        }catch (Exception e){
            log.error(e.getMessage());
            return NewApiRespDto.fail("FAIL","验证码发送失败！稍后再试");
        }
    }


    public NewApiRespDto sendSmsCodeAuto(String phoneNumber,String type){
        //存放验证码的key
        String redisKey="phone:smsCode:auto:";
        //存放手机号发送次数的key
        String redisPhone="phone:life:auto:";
        //key=smsCode:seconds:xxxxx(12345678901)  value:phoneNumber
        //判断60s内是否重复发送验证码
        String flag=stringRedisTemplate.opsForValue().get(redisPhone+phoneNumber);
        if(!StringUtils.isEmpty(flag)){
            log.info("60s内不允许重复发送短信");
            return NewApiRespDto.fail("FAIL","验证码发送失败！稍后再试");

        }
        String code=createRandom(true,6);
        log.info("发送手机短信验证码，手机号:{},验证码:{}",phoneNumber,code);

        MessageSendNotifyRequestDto sendMessageNotifyReqDto = new MessageSendNotifyRequestDto();
        sendMessageNotifyReqDto.setRouteMeth(ChannelTypeEnum.SMS.getCode());
        sendMessageNotifyReqDto.setTransType(MessageTransType.AUTO_WITHDRAW_SMS.getCode());
        sendMessageNotifyReqDto.setReceiveType(OrganTypeEnum.MERCHANT.getType());
        EventReqParam eventParam = new EventReqParam();
        eventParam.setReceiver(phoneNumber);
        Map map = new HashMap();
        map.put("smsCode",code);
        map.put("type",type);
        eventParam.setTemplateParam(map);
        sendMessageNotifyReqDto.setEventParam(eventParam);
        log.info("调消息中心入参,{}",sendMessageNotifyReqDto);
        try {
            SingleResponse result = messageNotifyFeign.sendMessage(sendMessageNotifyReqDto, SecurityConstants.FROM_IN);
//            MessageNotifyResponseDto dto= ConvertUtils.convertData(result.getData(),MessageNotifyResponseDto.class);

            if (!result.isSuccess()){
                log.info("短信发送事件至消息中心失败",JSONUtil.toJsonStr(result));
                return NewApiRespDto.fail("FAIL","验证码发送失败！稍后再试");

            }
            log.info("调消息中心出参,{}",result);
            //手机验证码存入redis 过期时间为2分钟 key smsCode:xxxxxx(12345678901) value:code
            stringRedisTemplate.opsForValue().set(redisKey+phoneNumber,code,300, TimeUnit.SECONDS);
//            redisPhone.append(phoneNumber);
            stringRedisTemplate.opsForValue().set(redisPhone.toString(),phoneNumber,60,TimeUnit.SECONDS);
            log.info("发送成功！短信验证码存入redis【key:{},value:{}】",redisKey,code);
            return NewApiRespDto.success();
        }catch (Exception e){
            log.error(e.getMessage());
            return NewApiRespDto.fail("FAIL","验证码发送失败！稍后再试");
        }
    }

    /**
     * 随机生成短信验证码
     * @param numberFlag 是否是纯数字
     * @param length    长度
     * @return
     */
    public static String createRandom(boolean numberFlag, int length){
        String retStr = "";
        String strTable = numberFlag ? "1234567890" : "1234567890abcdefghijkmnpqrstuvwxyz";
        int len = strTable.length();
        boolean bDone = true;
        do {
            retStr = "";
            int count = 0;
            for (int i = 0; i < length; i++) {
                double dblR = Math.random() * len;
                int intR = (int) Math.floor(dblR);
                char c = strTable.charAt(intR);
                if (('0' <= c) && (c <= '9')) {
                    count++;
                }
                retStr += strTable.charAt(intR);
            }
            if (count >= 2) {
                bDone = false;
            }
        } while (bDone);
        return retStr;
    }

}
