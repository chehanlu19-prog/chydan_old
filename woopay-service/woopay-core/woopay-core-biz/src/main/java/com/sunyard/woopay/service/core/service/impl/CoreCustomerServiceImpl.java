package com.sunyard.woopay.service.core.service.impl;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.CoreInvokeLog;
import com.sunyard.woopay.data.mapper.CoreCustomerInfMapper;
import com.sunyard.woopay.data.mapper.CoreInvokeLogMapper;
import com.sunyard.woopay.data.po.CustNameResultDto;
import com.sunyard.woopay.data.po.CustomerResultDto;
import com.sunyard.woopay.service.core.dto.*;
import com.sunyard.woopay.service.core.enums.CoreBizError;
import com.sunyard.woopay.service.core.service.CustomerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;

import static org.apache.commons.lang.StringUtils.isNotBlank;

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
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private CoreCustomerInfMapper coreCustomerInfMapper;

    @Autowired
    private CoreInvokeLogMapper coreInvokeLogMapper;

    @Override
    public ApiRespDto sync(ApiReqDto<CustomerSyncDto> apiReqDto) {
		log.info("客户信息同步 入參", JSONObject.toJSONString(apiReqDto));

        CustomerSyncDto syncDto = apiReqDto.getContent();

        CoreCustomerInf coreCustomerInf = new CoreCustomerInf();
        coreCustomerInf.setCustomerId(syncDto.getCustomerId());
        coreCustomerInf.setCustomerName(syncDto.getCustomerName());
        coreCustomerInf.setPhoneNumber(syncDto.getPhoneNumber());
        coreCustomerInf.setUnionId(syncDto.getUnionId());
		if (isNotBlank(syncDto.getExt())) {
			coreCustomerInf.setExt(syncDto.getExt());
		}
        QueryWrapper<CoreCustomerInf> qw = new QueryWrapper<>();
        qw.eq("CUSTOMER_ID",syncDto.getCustomerId());
        int index = coreCustomerInfMapper.selectCount(qw);
        if(index > 0){
            //更新客户信息
            int updateResult = coreCustomerInfMapper.updateById(coreCustomerInf);
			log.info("客户信息同步 接口返回 {}", updateResult);
            if(updateResult > 0){
                return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("S","同步成功")));
            }
        }
        //人脸识别默认未通过
        coreCustomerInf.setFaceRecognition("01");
        //客户状态
        coreCustomerInf.setCustomerStatus("01");
        //实名认证默认未通过
        coreCustomerInf.setRealNameStatus("01");
		coreCustomerInf.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());
        int result = coreCustomerInfMapper.insert(coreCustomerInf);
		log.info("客户信息同步 接口返回 {}", JSONObject.toJSONString(result));
        if(result > 0){
            return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("S","同步成功")));
        }
        return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F","同步失败")));
    }

    @Override
    public ApiRespDto auth(ApiReqDto<CustomerAuthDto> apiReqDto) {
		log.info("客户实名认证 请求参数 {}", JSONObject.toJSONString(apiReqDto));
        //校验参数
        apiReqDto.validateParam();
        CustomerAuthDto authDto = apiReqDto.getContent();
        AuthInfo infoDto = authDto.getAuthInfo();

		CoreCustomerInf coreCustomerInf = coreCustomerInfMapper.selectById(authDto.getCustomerId());
		if (coreCustomerInf == null){
			return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", "客户信息不存在")));
		}

		//获取实名认证请求str
        String reqStr = getAuthReqStr(infoDto);
        //插入调用实名认证接口记录
        String invokeId = insertInvokeLog(authDto.getCustomerId(),"01", reqStr);
        try {
            //发送实名认证请求
            String result = HttpTools.doPostForm(url, reqStr);
            JSONObject respJson = JSONObject.parseObject(result);
            JSONObject data = null;
            if (respJson.get("data") != null) {
                data = JSONObject.parseObject(respJson.get("data").toString());
            }
            log.info("调用实名认证接口返回:{}", respJson);
            //查询成功
            if ("0000".equals(respJson.get("code"))) {
                if (Boolean.parseBoolean(data.getString("result"))) {
                    //调用成功，业务返回成功
                    updateInvokeLog(invokeId,"01",result,"01");
                    CoreCustomerInf inf = new CoreCustomerInf();
                    inf.setCustomerId(authDto.getCustomerId());
                    //身份信息
                    inf.setIdCardInfo(JSONArray.toJSON(infoDto).toString());
                    //实名认证状态改为成功
                    inf.setRealNameStatus("00");
                    if (coreCustomerInfMapper.updateById(inf) > 0) {
                        return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("S", "实名认证成功")));
                    }
                }
                //调用成功，业务返回失败
                updateInvokeLog(invokeId,"01",result,"00");
                return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", data.getString("resultMsg"))));
            }
            //调用成功,业务返回失败
            updateInvokeLog(invokeId,"01",result,"00");
            return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", respJson.getString("msg"))));
        }catch (Exception e){
			log.error("系统异常:{}", e.getMessage());
            //更新调用结果为失败
            updateInvokeLog(invokeId,"00",null,"00");
			throw new OrderPayDealException(CoreBizError.AUTH_FAIL);
//            return ApiRespDto.fail(ResponseDto.failureResp(RespCode.UNKNOWN_ERROR.value(), "发送实名认证请求失败"));
        }
    }

    @Override
    public ApiRespDto face(ApiReqDto<CustomerFaceDto> apiReqDto) {
        CustomerFaceDto faceDto = apiReqDto.getContent();

        //校验实名认证是否成功
		QueryWrapper<CoreCustomerInf> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("customer_id", faceDto.getCustomerId());
		CoreCustomerInf coreCustomerInf = coreCustomerInfMapper.selectOne(queryWrapper);
		if (coreCustomerInf == null || "01".equals(coreCustomerInf.getRealNameStatus())){
			return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", "实名认证未通过，无法进行人脸识别")));
		}
        //获取请求str
        String reqStr = getFaceReqStr(faceDto);
        //插入调用实名认证接口记录
        String invokeId = insertInvokeLog(faceDto.getCustomerId(),"02",reqStr);
        try {
            //拼接请求
            String reqUrl = url+reqStr;
            log.info("拼接参数{}",reqUrl);
            //发送人脸识别请求
//            String result = HttpTools.sendFace(reqUrl, faceDto.getFaceInfo());
			JSONObject jsonObject = new JSONObject();
			jsonObject.put("image", faceDto.getFaceInfo());
			String result = HttpUtil.post(reqUrl, jsonObject.toJSONString());
			if(result==null){
                return ApiRespDto.fail(ResponseDto.failureResp(RespCode.UNKNOWN_ERROR.value(),"发送人脸识别请求失败"));
            }
            JSONObject respJson = JSONObject.parseObject(result);
            log.info("调用人脸识别接口返回:{}" , respJson);
            JSONObject data = respJson.getJSONObject("data").getJSONObject("detail");
            //查询成功
            if("0000".equals(respJson.get("code"))) {
                if ("1001".equals(data.get("resultCode"))) {
                    //调用成功，业务返回成功
                    updateInvokeLog(invokeId,"01",result,"01");
                    CoreCustomerInf inf = new CoreCustomerInf();
                    inf.setCustomerId(faceDto.getCustomerId());
                    //人脸识别结果改为成功
                    inf.setFaceRecognition("00");
                    if (coreCustomerInfMapper.updateById(inf) > 0) {
                        return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("S", "人脸识别成功")));
                    }
                }
                //调用成功，业务返回失败
                updateInvokeLog(invokeId,"01",result,"00");
                return ApiRespDto.success(ResponseDto.successResp(
                        new ApiRespContentDto("F", "人脸识别失败,resultCode="+data.get("resultCode")
                                +",resultMsg="+data.get("resultMsg"))));
            }
            //调用成功，业务返回失败
            updateInvokeLog(invokeId,"01",result,"00");
            return ApiRespDto.success(ResponseDto.successResp( new ApiRespContentDto("F", respJson.getString("msg"))));
            //参数异常
        } catch (Exception e){
            log.error(e.getMessage());
            //调用不成功
            updateInvokeLog(invokeId,"00",null,"00");
//            return ApiRespDto.fail(ResponseDto.failureResp(RespCode.UNKNOWN_ERROR.value(),e.getMessage()));
			throw new OrderPayDealException(CoreBizError.FACE_AUTH_FAIL);
        }
    }

    @Override
    public ApiRespDto<CustomerResultDto> query(ApiReqDto<CustomerQueryDto> apiReqDto) {
		log.info("查询客户信息 请求参数 {}", JSONObject.toJSONString(apiReqDto));
        //数据校验
        //apiReqDto.validateParam();
        CustomerQueryDto queryDto = apiReqDto.getContent();
        //数据校验
        //queryDto.validateParam();
        //查询信息
        CustomerResultDto resultDto = coreCustomerInfMapper.queryCustomerInfo(queryDto.getCustomerId());
        if(resultDto!=null){
            resultDto.setResult("S");
            resultDto.setResultMsg("查询成功");
            return ApiRespDto.success(ResponseDto.successResp(resultDto));
        }
        return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", "客户信息查询失败")));
    }

	@Override
	public CustNameResultDto queryCustNameById(String customerId) {
		return coreCustomerInfMapper.queryCustNameById(customerId);
	}

	/**
     * 获取实名认证请求str
     * @param infoDto 身份信息
     * @return
     */
    private String getAuthReqStr(AuthInfo infoDto){
        //中文处理
        String name = infoDto.getName();
        //签名
        StringBuilder sb = new StringBuilder("");
        String sign = sb.append(appKey).append("|").append(appId).append("|1113|{\"pid\":\"")
                .append(infoDto.getIdNo()).append("\",\"name\":\"").append(name).append("\",\"mobile\":\"")
                .append(infoDto.getPhoneNumber()).append("\"}").toString();
        log.info("sign:{}", sign);
        //md5加密
        sign = DigestUtils.md5DigestAsHex(sign.getBytes());
        sb.delete(0, sb.length());
        //拼接请求
        String reqStr = sb.append("appid=").append(appId).append("&api=1113&args={\"pid\":\"")
                .append(infoDto.getIdNo()).append("\",\"name\":\"").append(name).append("\",\"mobile\":\"")
                .append(infoDto.getPhoneNumber()).append("\"}&sign=").append(sign).toString();
        log.info("拼接参数:{}", reqStr);
        return reqStr;
    }

    /**
     * 获取人脸识别请求str
     * @param faceDto 人脸信息
     * @return
     */
    private String getFaceReqStr(CustomerFaceDto faceDto){
        String idCardInfo = coreCustomerInfMapper.queryIdInfo(faceDto.getCustomerId());
        JSONObject idCardJson = JSONObject.parseObject(idCardInfo);
		if (null == idCardJson){
			throw new OrderPayDealException(CoreBizError.NO_ID_INFO);
		}
        StringBuilder sb = new StringBuilder("");
        String args = sb.append("{\"name\":\"").append(idCardJson.get("name")).append("\",\"pid\":\"")
                .append(idCardJson.get("idNo")).append("\"}").toString();
        //签名
        String sign = appKey+"|"+appId+"|1352|"+args;
        log.info("sign:{}",sign);
        //md5加密
        sign = DigestUtils.md5DigestAsHex(sign.getBytes());
        sb.delete(0,sb.length());
        String reqStr = sb.append("?appid=").append(appId).append("&api=1352&args=")
                .append(URLEncoder.encode(args)).append("&sign=").append(sign).toString();
        return reqStr;
    }
    /**
     * 插入调用泛泰接口记录
     * @param customerId 用户号
     * @param invokeType 调用类型
     * @param reqInfo 请求信息
     */
    public String insertInvokeLog(String customerId,String invokeType, String reqInfo){
        CoreInvokeLog invokeLog = new CoreInvokeLog();
        String id = sequence.nextNo();
        //主键
        invokeLog.setInvokeId(id);
        invokeLog.setCustomerId(customerId);
        invokeLog.setInvokeType(invokeType);
        invokeLog.setReqInfo(reqInfo);
        invokeLog.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());
        invokeLog.setCreatedTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        coreInvokeLogMapper.insert(invokeLog);
        return id;
    }

    /**
     * 更新调用接口记录
     * @param invokeId 调用id
     * @param invokeStatus 调用状态
     * @param respInfo 响应信息
     * @param bizStatus 业务状态
     */
    public void updateInvokeLog(String invokeId,String invokeStatus,String respInfo,String bizStatus){
        CoreInvokeLog invokeLog = new CoreInvokeLog();
        invokeLog.setInvokeId(invokeId);
        invokeLog.setInvokeStatus(invokeStatus);
        invokeLog.setRespInfo(respInfo);
        invokeLog.setBizStatus(bizStatus);
        invokeLog.setUpdatedTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        coreInvokeLogMapper.updateById(invokeLog);
    }

}
