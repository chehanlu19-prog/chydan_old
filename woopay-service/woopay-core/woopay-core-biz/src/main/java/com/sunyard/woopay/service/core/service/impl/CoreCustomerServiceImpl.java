package com.sunyard.woopay.service.core.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.common.core.util.ImageUtil;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.mapper.CoreCustomerInfMapper;
import com.sunyard.woopay.service.core.service.CustomerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.sunyard.woopay.service.core.dto.*;
import org.springframework.util.DigestUtils;
import sun.misc.BASE64Encoder;

import java.io.*;
import java.net.URLEncoder;

/**
 * @description: 客户相关ServiceImpl
 * @author: jiaB.Jin
 * @create: 2021-11-22 10:52
 **/
@Slf4j
@Service
public class CoreCustomerServiceImpl implements CustomerService {

    /**
     * 实名认证/人脸识别地址
     */
    @Value("${customerAuthHttp.url}")
    private String url;

    /**
     * 实名认证/实名认证appId
     */
    @Value("${customerAuthHttp.appId}")
    private String appId;

    /**
     * 实名认证appKey
     */
    @Value("${customerAuthHttp.appKey}")
    private String appKey;


    @Autowired
    private CoreCustomerInfMapper coreCustomerInfMapper;

    @Override
    public ApiRespDto sync(ApiReqDto<CustomerSyncDto> apiReqDto) {
        try{
            //校验参数
            apiReqDto.validateParam();
            CustomerSyncDto syncDto = apiReqDto.getBizContent();
            //校验参数
            syncDto.validateParam();
            QueryWrapper<CoreCustomerInf> qw = new QueryWrapper<>();
            qw.eq("CUSTOMER_ID",syncDto.getCustomerId());
            int index = coreCustomerInfMapper.selectCount(qw);
            if(index > 0){
                return ApiRespDto.success(ResponseDto.successResp(
                        new ApiRespContentDto("F","同步失败,已存在的客户号")));
            }
            CoreCustomerInf coreCustomerInf = new CoreCustomerInf();
            coreCustomerInf.setCustomerId(syncDto.getCustomerId());
            coreCustomerInf.setCustomerName(syncDto.getCustomerName());
            coreCustomerInf.setPhoneNumber(syncDto.getPhoneNumber());
            coreCustomerInf.setUnionId(syncDto.getUnionId());
            coreCustomerInf.setExt(syncDto.getExt());
            //人脸识别默认未通过
            coreCustomerInf.setFaceRecognition("01");
            //客户状态
            coreCustomerInf.setCustomerStatus("01");
            //实名认证默认未通过
            coreCustomerInf.setRealNameStatus("01");
            int result = coreCustomerInfMapper.insert(coreCustomerInf);
            if(result > 0){
                return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("S","同步成功")));
            }
            return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F","同步失败")));
        //参数不存在异常
        }catch (ParamValidateMissException e){
            e.printStackTrace();
            log.error(e.toString());
            return ApiRespDto.fail(ResponseDto.failureResp(e.getErrCode(),e.toString()));
        //其他异常
        } catch (Exception e){
            e.printStackTrace();
            log.error(e.getMessage());
            return ApiRespDto.fail(ResponseDto.failureResp(RespCode.UNKNOWN_ERROR.value(),e.getMessage()));
        }

    }

    @Override
    public ApiRespDto auth(ApiReqDto<CustomerAuthDto> apiReqDto) {
        try{
            //校验参数
            apiReqDto.validateParam();
            CustomerAuthDto authDto = apiReqDto.getBizContent();
            //校验参数
            authDto.validateParam();
            AuthInfo infoDto = authDto.getAuthInfo();
            //校验参数
            infoDto.validateParam();
            //中文处理
            String name = infoDto.getName();
            //签名
            StringBuilder sb = new StringBuilder("");
            String sign = sb.append(appKey).append("|").append(appId).append("|1113|{\"pid\":\"")
                    .append(infoDto.getIdNo()).append("\",\"name\":\"").append(name).append("\",\"mobile\":\"")
                    .append(infoDto.getPhoneNumber()).append("\"}").toString();
            log.info("sign:"+sign);
            //md5加密
            sign = DigestUtils.md5DigestAsHex(sign.getBytes());
            sb.delete(0,sb.length());
            //拼接请求
            String reqStr = sb.append("appid=").append(appId).append("&api=1113&args={\"pid\":\"")
                    .append(infoDto.getIdNo()).append("\",\"name\":\"").append(name).append("\",\"mobile\":\"")
                    .append(infoDto.getPhoneNumber()).append("\"}&sign=").append(sign).toString();
            log.info("拼接参数:"+reqStr);
            //发送实名认证请求
            JSONObject respJson = JSONObject.parseObject(HttpTools.doPostForm(url,reqStr));
            log.info("调用实名认证接口返回:"+respJson);
            //查询成功
            if("0000".equals(respJson.get("code"))){
                JSONObject data = JSONObject.parseObject(respJson.get("data").toString());
                if(Boolean.parseBoolean(data.getString("result"))){
                    CoreCustomerInf inf = new CoreCustomerInf();
                    inf.setCustomerId(authDto.getCustomerId());
                    //身份信息
                    inf.setIdCardInfo(JSONArray.toJSON(infoDto).toString());
                    //实名认证状态改为成功
                    inf.setRealNameStatus("00");
                    if(coreCustomerInfMapper.updateById(inf)>0){
                        return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("S","实名认证成功")));
                    }
                }
                return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F","实名认证失败")));
            }
            return ApiRespDto.success(ResponseDto.failureResp(respJson.getString("code"),respJson.getString("msg")));

            //参数不存在异常
        }catch (ParamValidateMissException e){
            e.printStackTrace();
            log.error(e.toString());
            return ApiRespDto.fail(ResponseDto.failureResp(e.getErrCode(),e.toString()));
            //其他异常
        } catch (Exception e){
            e.printStackTrace();
            log.error(e.getMessage());
            return ApiRespDto.fail(ResponseDto.failureResp(RespCode.UNKNOWN_ERROR.value(),e.getMessage()));
        }
    }

    @Override
    public ApiRespDto face(ApiReqDto<CustomerFaceDto> apiReqDto) {
        try {
            //校验参数
            apiReqDto.validateParam();
            CustomerFaceDto faceDto = apiReqDto.getBizContent();
            //检验参数
            faceDto.validateParam();
            String idCardInfo = coreCustomerInfMapper.queryIdInfo(faceDto.getCustomerId());
            JSONObject idCardJson = JSONObject.parseObject(idCardInfo);
            StringBuilder sb = new StringBuilder("");
            String args = sb.append("{\"name\":\"").append(idCardJson.get("name")).append("\",\"pid\":\"")
                    .append(idCardJson.get("idNo")).append("\"}").toString();
            //签名
            String sign = appKey+"|"+appId+"|1352|"+args;
            log.info("sign:"+sign);
            //md5加密
            sign = DigestUtils.md5DigestAsHex(sign.getBytes());
            sb.delete(0,sb.length());
            //拼接请求
            String reqUrl = sb.append(url).append("?appid=").append(appId).append("&api=1352&args=")
                    .append(URLEncoder.encode(args)).append("&sign=").append(sign).toString();
            log.info("拼接参数:"+reqUrl);
            //发送人脸识别请求
            JSONObject respJson = JSONObject.parseObject(HttpTools.sendFace(reqUrl, faceDto.getFaceInfo()));
            log.info("调用人脸识别接口返回:" + respJson);
            //查询成功
            if("0000".equals(respJson.get("code"))) {
                JSONObject data = respJson.getJSONObject("data").getJSONObject("detail");
                if ("1001".equals(data.get("resultCode"))) {
                    CoreCustomerInf inf = new CoreCustomerInf();
                    inf.setCustomerId(faceDto.getCustomerId());
                    //人脸识别结果改为成功
                    inf.setFaceRecognition("00");
                    if (coreCustomerInfMapper.updateById(inf) > 0) {
                        return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("S", "人脸识别成功")));
                    }
                }
                return ApiRespDto.success(ResponseDto.successResp(
                        new ApiRespContentDto("F", "人脸识别失败,resultCode="+data.get("resultCode")
                                +",resultMsg="+data.get("resultMsg"))));
            }
            return ApiRespDto.success(ResponseDto.failureResp(respJson.getString("code"),respJson.getString("msg")));
            //参数异常
        }catch (ParamValidateMissException e){
            e.printStackTrace();
            log.error(e.toString());
            return ApiRespDto.fail(ResponseDto.failureResp(e.getErrCode(),e.toString()));
            //其他异常
        } catch (Exception e){
            e.printStackTrace();
            log.error(e.getMessage());
            return ApiRespDto.fail(ResponseDto.failureResp(RespCode.UNKNOWN_ERROR.value(),e.getMessage()));
        }
    }

    @Override
    public ApiRespDto<CustomerResultDto> query(ApiReqDto<CustomerQueryDto> apiReqDto) {
        try{
            //数据校验
            apiReqDto.validateParam();
            CustomerQueryDto queryDto = apiReqDto.getBizContent();
            //数据校验
            queryDto.validateParam();
            //查询信息
            CustomerResultDto resultDto = coreCustomerInfMapper.queryCustomerInfo(queryDto.getCustomerId());
            if(resultDto!=null){
                resultDto.setResult("S");
                resultDto.setResultMsg("查询成功");
                return ApiRespDto.success(ResponseDto.successResp(resultDto));
            }
            return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", "人脸识别失败")));
            //参数不存在异常
        }catch (ParamValidateMissException e){
            e.printStackTrace();
            log.error(e.toString());
            return ApiRespDto.fail(ResponseDto.failureResp(e.getErrCode(),e.toString()));
            //其他异常
        } catch (Exception e){
            e.printStackTrace();
            log.error(e.getMessage());
            return ApiRespDto.fail(ResponseDto.failureResp(RespCode.UNKNOWN_ERROR.value(),e.getMessage()));
        }
    }


}
