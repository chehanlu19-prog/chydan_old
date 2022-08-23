package com.sunyard.woopay.service.core.service.impl;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.kuye.chydan.service.core.dto.req.CreditQuotaQueryReqDto;
import com.kuye.chydan.service.core.dto.req.CustomerPhoneUpdDto;
import com.kuye.chydan.service.core.dto.resp.CreditQuotaQueryRespDto;
import com.kuye.chydan.service.order.dto.req.CustOperateLogReqDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.enums.CreditStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.InvokeTypeEnum;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.risk.dto.CommonDateDto;
import com.sunyard.woopay.common.risk.dto.req.RiskInterfaceReqDto;
import com.sunyard.woopay.common.risk.dto.resp.AccessRespDto;
import com.sunyard.woopay.common.risk.dto.resp.RiskInterfaceRespDto;
import com.sunyard.woopay.common.risk.service.RiskService;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.CoreInvokeLog;
import com.sunyard.woopay.data.entity.CrCustomerOperateLog;
import com.sunyard.woopay.data.mapper.CoreCustomerInfMapper;
import com.sunyard.woopay.data.mapper.CoreInvokeLogMapper;
import com.sunyard.woopay.data.po.CustNameResultDto;
import com.sunyard.woopay.data.po.CustResultDto;
import com.sunyard.woopay.data.po.CustomerResultDto;
import com.sunyard.woopay.service.core.dto.req.AuthInfo;
import com.sunyard.woopay.service.core.dto.req.CustomerAuthDto;
import com.sunyard.woopay.service.core.dto.req.CustomerFaceDto;
import com.sunyard.woopay.service.core.dto.req.CustomerQueryDto;
import com.sunyard.woopay.service.core.dto.req.CustomerSyncDto;
import com.sunyard.woopay.service.core.enums.CoreBizError;
import com.sunyard.woopay.service.core.manager.CustomerOperateManager;
import com.sunyard.woopay.service.core.service.CrCustomerOperateLogService;
import com.sunyard.woopay.service.core.service.CustomerService;
import lombok.Cleanup;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import sun.misc.BASE64Decoder;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

import static org.apache.commons.lang.StringUtils.isNotBlank;

/**
 * @description: 客户相关ServiceImpl
 * @author: jiaB.Jin
 * @create: 2021-11-22 10:52
 **/
@Slf4j
@Service
public class CoreCustomerServiceImpl implements CustomerService {


	@Autowired
	private CustomerOperateManager customerOperateManager;

	@Autowired(required = false)
	private ChydanOrderFeign orderFeign;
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

    @Value("${ossFacePath}")
    private String ossFacePath;

    @Autowired(required = false)
    private CoreCustomerInfMapper coreCustomerInfMapper;

    @Autowired(required = false)
    private CoreInvokeLogMapper coreInvokeLogMapper;

    @Autowired
    private OssService ossService;

	@Autowired
	private RiskService riskService;
	@Autowired
	private CoreUserQuotaServiceImpl coreUserQuotaService;

	@Autowired
	private CrCustomerOperateLogService crCustomerOperateLogService;

	@Override
    public ApiRespDto sync(ApiReqDto<CustomerSyncDto> apiReqDto) {
        CustomerSyncDto syncDto = apiReqDto.getContent();

        CoreCustomerInf coreCustomerInf = new CoreCustomerInf();
        coreCustomerInf.setCustomerId(syncDto.getCustomerId());
        coreCustomerInf.setCustomerName(syncDto.getCustomerName());
        coreCustomerInf.setPhoneNumber(syncDto.getPhoneNumber());
        coreCustomerInf.setUnionId(syncDto.getUnionId());
        coreCustomerInf.setCreatedTime(LocalDateTime.now());
        if (isNotBlank(syncDto.getExt())) {
            coreCustomerInf.setExt(syncDto.getExt());
        }
        QueryWrapper<CoreCustomerInf> qw = new QueryWrapper<>();
        qw.eq("CUSTOMER_ID", syncDto.getCustomerId());
        int index = coreCustomerInfMapper.selectCount(qw);
        if (index > 0) {
            //更新客户信息
            coreCustomerInf.setUpdatedTime(LocalDateTime.now());
            int updateResult = coreCustomerInfMapper.updateById(coreCustomerInf);
            if (updateResult > 0) {
                return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("S", "同步成功")));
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
        if (result > 0) {
            return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("S", "同步成功")));
        }
        return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", "同步失败")));
    }

    @Override
    public ApiRespDto auth(ApiReqDto<CustomerAuthDto> apiReqDto) {
        //校验参数
        apiReqDto.validateParam();
        CustomerAuthDto authDto = apiReqDto.getContent();
        AuthInfo infoDto = authDto.getAuthInfo();

        CoreCustomerInf coreCustomerInf = coreCustomerInfMapper.selectById(authDto.getCustomerId());
        if (coreCustomerInf == null) {
            return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", "客户信息不存在")));
        }

        //获取实名认证请求str
        String reqStr = getAuthReqStr(infoDto);
        //插入调用实名认证接口记录
        String invokeId = insertInvokeLog(authDto.getCustomerId(), "01", reqStr);
        try {
            //发送实名认证请求
            String result = HttpTools.doPostForm(url, reqStr);
            JSONObject respJson = JSONObject.parseObject(result);
            JSONObject data = null;
            if (respJson.get("data") != null) {
                data = JSONObject.parseObject(respJson.get("data").toString());
            }
            log.info("调用风控平台实名认证接口返回:{}", respJson);
            //查询成功
            if ("0000".equals(respJson.get("code"))) {
                if (Boolean.parseBoolean(data.getString("result"))) {
                    //调用成功，业务返回成功
                    updateInvokeLog(invokeId, "01", result, "01");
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
                updateInvokeLog(invokeId, "01", result, "00");
                return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", data.getString("resultMsg"))));
            }
            //调用成功,业务返回失败
            updateInvokeLog(invokeId, "01", result, "00");
            return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", respJson.getString("msg"))));
        } catch (Exception e) {
            log.error("系统异常:{}", e.getMessage());
            //更新调用结果为失败
            updateInvokeLog(invokeId, "00", null, "00");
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
        if (coreCustomerInf == null || "01".equals(coreCustomerInf.getRealNameStatus())) {
            return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", "实名认证未通过，无法进行人脸识别")));
        }
        //获取请求str
        String reqStr = getFaceReqStr(faceDto);
        //插入调用实名认证接口记录
        String invokeId = insertInvokeLog(faceDto.getCustomerId(), "02", reqStr);
        try {
            //拼接请求
            String reqUrl = url + reqStr;
            log.info("拼接参数{}", reqUrl);
            //发送人脸识别请求
//            String result = HttpTools.sendFace(reqUrl, faceDto.getFaceInfo());
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("image", faceDto.getFaceInfo());
            String result = HttpUtil.post(reqUrl, jsonObject.toJSONString());
            if (result == null) {
                return ApiRespDto.fail(ResponseDto.failureResp(RespCode.UNKNOWN_ERROR.value(), "发送人脸识别请求失败"));
            }
            JSONObject respJson = JSONObject.parseObject(result);
            log.info("调用风控平台人脸识别接口返回:{}", respJson);
            JSONObject data = respJson.getJSONObject("data").getJSONObject("detail");
            //查询成功
            if ("0000".equals(respJson.get("code"))) {
                if ("1001".equals(data.get("resultCode"))) {
                    //调用成功，业务返回成功
                    updateInvokeLog(invokeId, "01", result, "01");
                    CoreCustomerInf inf = new CoreCustomerInf();
                    inf.setCustomerId(faceDto.getCustomerId());
                    //人脸识别结果改为成功
                    inf.setFaceRecognition("00");
                    if (coreCustomerInfMapper.updateById(inf) > 0) {
                        return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("S", "人脸识别成功")));
                    }
                }
                //调用成功，业务返回失败
                updateInvokeLog(invokeId, "01", result, "00");
                return ApiRespDto.success(ResponseDto.successResp(
                        new ApiRespContentDto("F", "人脸识别失败,resultCode=" + data.get("resultCode")
                                + ",resultMsg=" + data.get("resultMsg"))));
            }
            //调用成功，业务返回失败
            updateInvokeLog(invokeId, "01", result, "00");
            return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", respJson.getString("msg"))));
            //参数异常
        } catch (Exception e) {
            log.error(e.getMessage());
            //调用不成功
            updateInvokeLog(invokeId, "00", null, "00");
//            return ApiRespDto.fail(ResponseDto.failureResp(RespCode.UNKNOWN_ERROR.value(),e.getMessage()));
            throw new OrderPayDealException(CoreBizError.FACE_AUTH_FAIL);
        }
    }

    @Override
    public ApiRespDto<CustomerResultDto> query(ApiReqDto<CustomerQueryDto> apiReqDto) {
        //数据校验
        //apiReqDto.validateParam();
        CustomerQueryDto queryDto = apiReqDto.getContent();
        //数据校验
        //queryDto.validateParam();
        //查询信息
        CustomerResultDto resultDto = coreCustomerInfMapper.queryCustomerInfo(queryDto.getCustomerId());
        if (resultDto != null) {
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
     *
     * @param infoDto 身份信息
     * @return
     */
    private String getAuthReqStr(AuthInfo infoDto) {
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
     *
     * @param faceDto 人脸信息
     * @return
     */
    private String getFaceReqStr(CustomerFaceDto faceDto) {
        String idCardInfo = coreCustomerInfMapper.queryIdInfo(faceDto.getCustomerId());
        JSONObject idCardJson = JSONObject.parseObject(idCardInfo);
        if (null == idCardJson) {
            throw new OrderPayDealException(CoreBizError.NO_ID_INFO);
        }
        StringBuilder sb = new StringBuilder("");
        String args = sb.append("{\"name\":\"").append(idCardJson.get("name")).append("\",\"pid\":\"")
                .append(idCardJson.get("idNo")).append("\"}").toString();
        //签名
        String sign = appKey + "|" + appId + "|1352|" + args;
        log.info("sign:{}", sign);
        //md5加密
        sign = DigestUtils.md5DigestAsHex(sign.getBytes());
        sb.delete(0, sb.length());
        String reqStr = sb.append("?appid=").append(appId).append("&api=1352&args=")
                .append(URLEncoder.encode(args)).append("&sign=").append(sign).toString();
        return reqStr;
    }

    /**
     * 插入调用泛泰接口记录
     *
     * @param customerId 用户号
     * @param invokeType 调用类型
     * @param reqInfo    请求信息
     */
    public String insertInvokeLog(String customerId, String invokeType, String reqInfo) {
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
     *
     * @param invokeId     调用id
     * @param invokeStatus 调用状态
     * @param respInfo     响应信息
     * @param bizStatus    业务状态
     */
    public void updateInvokeLog(String invokeId, String invokeStatus, String respInfo, String bizStatus) {
        CoreInvokeLog invokeLog = new CoreInvokeLog();
        invokeLog.setInvokeId(invokeId);
        invokeLog.setInvokeStatus(invokeStatus);
        invokeLog.setRespInfo(respInfo);
        invokeLog.setBizStatus(bizStatus);
        invokeLog.setUpdatedTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        coreInvokeLogMapper.updateById(invokeLog);
    }

    /**
     * 实名-三要素认证(风控)
     *
     * @param apiReqDto
     * @return
     */
    @Override
    public ApiRespDto authRisk(ApiReqDto<CustomerAuthDto> apiReqDto) {
        log.info("实名-三要素认证(风控)----------------开始处理");
        //校验参数
        apiReqDto.validateParam();
        CustomerAuthDto authDto = apiReqDto.getContent();
        AuthInfo infoDto = authDto.getAuthInfo();
        ApiRespContentDto apiRespContentDto = new ApiRespContentDto();

        CoreCustomerInf coreCustomerInf = coreCustomerInfMapper.selectById(authDto.getCustomerId());
        if (null == coreCustomerInf) {
            return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", "客户信息不存在")));
        }
        //TODO 后续改进
//        coreCustomerInf.setIdNo(infoDto.getIdNo());
//        coreCustomerInf.setIdName(infoDto.getName());
//        coreCustomerInf.setIdCardInfo(JSONObject.toJSONString(infoDto));
//        updateCustmerInf(coreCustomerInf);
        log.info("根据实名三要素进行数据匹配,{}", infoDto);
        CoreCustomerInf customerInf = getByAuthThree(infoDto);
        log.info("实名三要素匹配到的客户信息,{}", customerInf);
        if(null==customerInf){
            log.info("根据实名三要素进行数据匹配---不存在首次使用，去调实名认证接口");
            if (Integer.parseInt(coreCustomerInf.getErrAuthNum()) <3) {
                //不存在或者失败次数少于3
                coreCustomerInf.setErrAuthNum(coreCustomerInf.getErrAuthNum());
                apiRespContentDto = invokingAuthFace(infoDto,null, coreCustomerInf);
                if("success".equals(apiRespContentDto.getResult())){
                    updateCustomerSucc(coreCustomerInf,infoDto,null);
                    apiRespContentDto.setResult("S");
                    log.info("认证成功，三要素信息{}，客户信息{}",infoDto,coreCustomerInf);
                    orderFeign.custOperate(writeLog(coreCustomerInf,InvokeTypeEnum.REAL_NAME_AUTH.getCode(),"01",JSONObject.toJSONString(authDto),apiRespContentDto));
                    return ApiRespDto.success(ResponseDto.successResp(apiRespContentDto));
                }else {
                    writeLog(coreCustomerInf,InvokeTypeEnum.REAL_NAME_AUTH.getCode(),"01",JSONObject.toJSONString(authDto),apiRespContentDto);
                    return ApiRespDto.success(ResponseDto.successResp(apiRespContentDto));
                }
            }else {
                //存在且时间段内失败次数大于
                log.info("存在且时间段内失败次数大于N");
                apiRespContentDto.setResult(BizDealError.CR_AUTH_NUM_EXCE.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CR_AUTH_NUM_EXCE.getMsg());
                coreCustomerInf.setErrCode(BizDealError.CR_AUTH_NUM_EXCE.getCode());
                updateCustmerInf(coreCustomerInf);
				customerOperateManager.custOperate(writeLog(coreCustomerInf,InvokeTypeEnum.REAL_NAME_AUTH.getCode(),"00",JSONObject.toJSONString(authDto),apiRespContentDto));
                return ApiRespDto.success(ResponseDto.successResp(apiRespContentDto));
            }
        }else {
            if ("00".equals(customerInf.getRealNameStatus())) {
                //存在实名信息
                log.info("已经存在实名通过的账号--返回实名通过，调人脸再次处理");
                apiRespContentDto.setResult("S");
                apiRespContentDto.setResultMsg("实名认证通过");
                coreCustomerInf.setErrAuthNum(customerInf.getErrAuthNum());
                updateCustomerSucc(coreCustomerInf,infoDto,null);
				customerOperateManager.custOperate(writeLog(coreCustomerInf,InvokeTypeEnum.REAL_NAME_AUTH.getCode(),"00",JSONObject.toJSONString(authDto),apiRespContentDto));
                return ApiRespDto.success(ResponseDto.successResp(apiRespContentDto));
            }else {
                if (Integer.parseInt(customerInf.getErrAuthNum()) < 3) {
                    //不存在或者失败次数少于3
                    coreCustomerInf.setErrAuthNum(customerInf.getErrAuthNum());
                    apiRespContentDto = invokingAuthFace(infoDto,null, coreCustomerInf);
                    if(apiRespContentDto.getResult().equals("success")){
                        updateCustomerSucc(coreCustomerInf,infoDto,null);
                        apiRespContentDto.setResult("S");
                        log.info("认证成功，三要素信息{}，客户信息{}",infoDto,coreCustomerInf);
						customerOperateManager.custOperate(writeLog(coreCustomerInf,InvokeTypeEnum.REAL_NAME_AUTH.getCode(),"01",JSONObject.toJSONString(authDto),apiRespContentDto));
                        return ApiRespDto.success(ResponseDto.successResp(apiRespContentDto));
                    }else {
                        writeLog(coreCustomerInf,InvokeTypeEnum.REAL_NAME_AUTH.getCode(),"01",JSONObject.toJSONString(authDto),apiRespContentDto);
                        return ApiRespDto.success(ResponseDto.successResp(apiRespContentDto));
                    }
                }else {
                    //存在且时间段内失败次数大于
                    log.info("存在且时间段内失败次数大于3");
                    apiRespContentDto.setResult(BizDealError.CR_AUTH_NUM_EXCE.getCode());
                    apiRespContentDto.setResultMsg(BizDealError.CR_AUTH_NUM_EXCE.getMsg());
                    coreCustomerInf.setErrCode(BizDealError.CR_AUTH_NUM_EXCE.getCode());
                    updateCustmerInf(coreCustomerInf);
//                    intoFeign.custOperate(writeLog(coreCustomerInf,InvokeTypeEnum.REAL_NAME_AUTH.getCode(),"01",JSONObject.toJSONString(authDto),apiRespContentDto));
                    return ApiRespDto.success(ResponseDto.successResp(apiRespContentDto));
                }
            }
        }

    }


    /**
     * 人脸认证(风控)
     *
     * @param apiReqDto
     * @return
     */
    @Override
    public ApiRespDto<ApiRespContentDto> faceRisk(ApiReqDto<CustomerFaceDto> apiReqDto) {
        log.info("人脸认证(风控)----------------开始处理");
        //校验参数
        apiReqDto.validateParam();
        CustomerFaceDto customerFaceDto = apiReqDto.getContent();
        ApiRespContentDto apiRespContentDto = new ApiRespContentDto();

        CoreCustomerInf coreCustomerInf = coreCustomerInfMapper.selectById(customerFaceDto.getCustomerId());
        if (null == coreCustomerInf) {
            return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", "客户信息不存在")));
        }
        if (Integer.parseInt(coreCustomerInf.getErrAuthNum())>=3) {
            //实名次数超限
            log.info("实名失败次数超过三次，不允许实名以及人脸认证");
            apiRespContentDto.setResult(BizDealError.CR_AUTH_NUM_EXCE.getCode());
            apiRespContentDto.setResultMsg(BizDealError.CR_AUTH_NUM_EXCE.getMsg());
            coreCustomerInf.setErrCode(BizDealError.CR_AUTH_NUM_EXCE.getCode());
            updateCustmerInf(coreCustomerInf);
//            intoFeign.custOperate(writeLog(coreCustomerInf,InvokeTypeEnum.FACE_RECOGN.getCode(),JSONObject.toJSONString(customerFaceDto),apiRespContentDto));
            return ApiRespDto.success(ResponseDto.successResp(apiRespContentDto));
        }
        if (!"00".equals(coreCustomerInf.getRealNameStatus())) {
            //实名未通过
            log.info("实名未通过，请重新实名");
            apiRespContentDto.setResult(BizDealError.CR_FACE_NAME_EXCE.getCode());
            apiRespContentDto.setResultMsg(BizDealError.CR_FACE_NAME_EXCE.getMsg());
//            intoFeign.custOperate(writeLog(coreCustomerInf,InvokeTypeEnum.FACE_RECOGN.getCode(),JSONObject.toJSONString(customerFaceDto),apiRespContentDto));
            return ApiRespDto.success(ResponseDto.successResp(apiRespContentDto));
        }
        log.info("上传人脸图片至oss");
        String fileName=ossFacePath+"/"+coreCustomerInf.getIdName()+coreCustomerInf.getIdNo()+"_"+DateUtils.getDateTime()+".jpeg";
        //上传人脸图片至ossx
        upload(fileName,customerFaceDto.getFaceInfo());
        coreCustomerInf.setFaceImg(fileName);
        if (Integer.parseInt(coreCustomerInf.getErrFaceNum()) >= 3) {
            //存在且时间段内失败次数大于
            log.info("存在且时间段内失败次数大于N");
            apiRespContentDto.setResult(BizDealError.CR_FACE_NUM_EXCE.getCode());
            apiRespContentDto.setResultMsg(BizDealError.CR_FACE_NUM_EXCE.getMsg());
            coreCustomerInf.setErrCode(BizDealError.CR_FACE_NUM_EXCE.getCode());
            updateCustmerInf(coreCustomerInf);
//            intoFeign.custOperate(writeLog(coreCustomerInf,InvokeTypeEnum.FACE_RECOGN.getCode(),JSONObject.toJSONString(customerFaceDto),apiRespContentDto));
            return ApiRespDto.success(ResponseDto.successResp(apiRespContentDto));
        }
        if ("00".equals(coreCustomerInf.getFaceRecognition())) {
            //人脸通过
            log.info("人脸已经通过");
            apiRespContentDto.setResult("S");
            apiRespContentDto.setResultMsg("人脸认证通过");
			customerOperateManager.custOperate(writeLog(coreCustomerInf,InvokeTypeEnum.FACE_RECOGN.getCode(),"01",JSONObject.toJSONString(customerFaceDto),apiRespContentDto));
            return ApiRespDto.success(ResponseDto.successResp(apiRespContentDto));
        }

        apiRespContentDto=invokingAuthFace(null,customerFaceDto,coreCustomerInf);
        if(apiRespContentDto.getResult().equals("success")){
            log.info("调风控人脸认证通过--根据身份证号查询授信信息");

            //通过身份证号查询
            QueryWrapper queryWrapper=new QueryWrapper();
            queryWrapper.eq("id_no",coreCustomerInf.getIdNo());
            queryWrapper.eq("real_name_status","00");
            queryWrapper.eq("FACE_RECOGNITION","00");
            List<CoreCustomerInf> customerInfList=coreCustomerInfMapper.selectList(queryWrapper);
            for(CoreCustomerInf inf:customerInfList){
                //ResponseDto<CreditQuotaQueryRespDto> responseDto = coreUserQuotaService.customerCreditQuery(CreditQuotaQueryReqDto.build("C", inf.getCustomerId(), null, null));
				// TODO: 2022/8/23 查询授信位置待定
				ResponseDto<CreditQuotaQueryRespDto> responseDto = null;
				log.info("调信贷中心查询用户授信结果：{}", responseDto);
                // 查询授信失败
                if (responseDto.isFail()) {
                    apiRespContentDto.setResult(BizDealError.CR_SYS_ERROR.getCode());
                    apiRespContentDto.setResultMsg(BizDealError.CR_SYS_ERROR.getMsg());
                    return ApiRespDto.success(ResponseDto.successResp(apiRespContentDto));
                }
                CreditQuotaQueryRespDto creditQuotaQueryRespDto = responseDto.getBizContent();
                if (StringUtils.equals(creditQuotaQueryRespDto.isResult(), "S")&&!inf.getCustomerId().equals(customerFaceDto.getCustomerId())) {
                   //更新实名认证结果，设置人脸认证结果，准入结果，额度设置为0返回“已存在其他认证通过用户，请使用该用户享受四次付”。
                    log.info("更新实名认证结果，设置人脸认证结果，准入结果，额度设置为0返回“已存在其他认证通过用户，请使用该用户享受四次付”。");
                    apiRespContentDto.setResult(BizDealError.CR_AUTH_IS_EXIST.getCode());
                    apiRespContentDto.setResultMsg(BizDealError.CR_AUTH_IS_EXIST.getMsg());
					customerOperateManager.custOperate(writeLog(coreCustomerInf,InvokeTypeEnum.FACE_RECOGN.getCode(),"01",JSONObject.toJSONString(customerFaceDto),apiRespContentDto));
                    //TODO 默认设置为授信通过
                    coreCustomerInf.setCreditStatus(CreditStatusEnum.CREDITED.getCode());
                    updateCustomerSucc(coreCustomerInf,null,customerFaceDto);
                    return ApiRespDto.success(ResponseDto.successResp(apiRespContentDto));
                }
//                else{
//                    updateCustomerSucc(coreCustomerInf,null,customerFaceDto);
//                }
            }
            apiRespContentDto.setResult("S");
            updateCustomerSucc(coreCustomerInf,null,customerFaceDto);
			customerOperateManager.custOperate(writeLog(coreCustomerInf,InvokeTypeEnum.FACE_RECOGN.getCode(),"01",JSONObject.toJSONString(customerFaceDto),apiRespContentDto));
            log.info("人脸认证成功");
            return ApiRespDto.success(ResponseDto.successResp(apiRespContentDto));
        }else {
            log.info("人脸认证失败，失败结果{}",apiRespContentDto);
			customerOperateManager.custOperate(writeLog(coreCustomerInf,InvokeTypeEnum.FACE_RECOGN.getCode(),"01",JSONObject.toJSONString(customerFaceDto),apiRespContentDto));
            return ApiRespDto.success(ResponseDto.successResp(apiRespContentDto));
        }
    }


    /**
     * 调用风控实名人脸接口
     *
     * @param infoDto
     */
    private ApiRespContentDto invokingAuthFace(AuthInfo infoDto, CustomerFaceDto customerFaceDto,CoreCustomerInf coreCustomerInf) {

        RiskInterfaceReqDto riskInterfaceReqDto=new RiskInterfaceReqDto();
        if(infoDto!=null){
             riskInterfaceReqDto = makeAuthDto(infoDto);
        }else {
            riskInterfaceReqDto=makeFaceDto(customerFaceDto,coreCustomerInf);
        }
        ApiRespContentDto apiRespContentDto = new ApiRespContentDto();
        //TODO 操作记录写入数据库
        CustOperateLogReqDto custOperateReqDto=new CustOperateLogReqDto();
        custOperateReqDto.setOperateId(sequence.nextNo());
        custOperateReqDto.setInvokeType(InvokeTypeEnum.PAY_TO_RISK.getCode());
        custOperateReqDto.setCustomerId(coreCustomerInf.getCustomerId());
		custOperateReqDto.setInvokeStatus("01");
        custOperateReqDto.setHeadInfo(JSONObject.toJSONString(riskInterfaceReqDto));
//        riskInterfaceReqDto.setCustOperateReqDto(custOperateReqDto);
        try {
            //发送实名认证请求
            log.info("调风控接口实名/人脸认证入参：{}", riskInterfaceReqDto);
			RiskInterfaceRespDto respDto = riskService.risk(riskInterfaceReqDto);
            log.info("调风控接口实名/人脸认证出参：{}", respDto);
			custOperateReqDto.setRespInfo(JSONObject.toJSONString(respDto));
            if (null == respDto || !"00000000".equals(respDto.getRecode())) {
				custOperateReqDto.setRespCode("F");
				customerOperateManager.custOperate(custOperateReqDto);
                apiRespContentDto.setResult(BizDealError.CR_SYS_ERROR.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CR_SYS_ERROR.getMsg());
                return apiRespContentDto;
            }
            AccessRespDto accessRespDto = ConvertUtils.convertData(respDto.getData(), AccessRespDto.class);
            log.info("处理风控返回结果{}", accessRespDto);
			custOperateReqDto.setRespMsg(JSONObject.toJSONString(accessRespDto));
            if("1".equals(accessRespDto.getDecisionResult())){//1 通过 2 拒绝 3 人工（暂不输出）
                //通过
				custOperateReqDto.setRespCode("S");
				customerOperateManager.custOperate(custOperateReqDto);
                apiRespContentDto.setResult("success");
            }else {
                //拒绝
				custOperateReqDto.setRespCode("F");
				customerOperateManager.custOperate(custOperateReqDto);
                apiRespContentDto = makeApiRespContentDto(accessRespDto, coreCustomerInf);
            }
            return apiRespContentDto;
        } catch (Exception e) {
            log.error("系统异常:{}", e.getMessage());
            apiRespContentDto.setResult(BizDealError.CR_SYS_ERROR.getCode());
            apiRespContentDto.setResultMsg(BizDealError.CR_SYS_ERROR.getMsg());
            return apiRespContentDto;
            //更新调用结果为失败
//            throw new OrderPayDealException(BizDealError.CR_SYS_ERROR);
        }
    }

    /**
     * 组装实名认证入参
     *
     * @param authInfo
     * @return
     */
    private RiskInterfaceReqDto makeAuthDto(AuthInfo authInfo) {
        RiskInterfaceReqDto riskInterfaceReqDto = new RiskInterfaceReqDto();
        riskInterfaceReqDto.setScene("3");
        riskInterfaceReqDto.setProdCode("WoopaySMSJGSD");
        riskInterfaceReqDto.setRequestNo(sequence.nextNo());
        CommonDateDto commonDateDto = new CommonDateDto();
        commonDateDto.setCustomerName(authInfo.getName());
        commonDateDto.setIdNo(authInfo.getIdNo());
//        commonDateDto.setIdType("0");//身份证
        commonDateDto.setMobile(authInfo.getPhoneNumber());
        riskInterfaceReqDto.setCommonData(commonDateDto);
//        riskInterfaceReqDto.setAntifraudData(req.getOtherInfo());
        return riskInterfaceReqDto;
    }

    /**
     * 组装人脸认证入参
     *
     * @param customerFaceDto
     * @return
     */
    private RiskInterfaceReqDto makeFaceDto(CustomerFaceDto customerFaceDto, CoreCustomerInf coreCustomerInf) {
        RiskInterfaceReqDto riskInterfaceReqDto = new RiskInterfaceReqDto();
        riskInterfaceReqDto.setScene("4");
        riskInterfaceReqDto.setProdCode("WoopayRLSB");
        riskInterfaceReqDto.setRequestNo(sequence.nextNo());
        CommonDateDto commonDateDto = new CommonDateDto();
        commonDateDto.setCustomerName(coreCustomerInf.getIdName());
        commonDateDto.setIdNo(coreCustomerInf.getIdNo());
//        commonDateDto.setIdType("0");//身份证
        commonDateDto.setMobile(coreCustomerInf.getPhoneNumber());
        commonDateDto.setFaceInfo(customerFaceDto.getFaceInfo());
        riskInterfaceReqDto.setCommonData(commonDateDto);
//        riskInterfaceReqDto.setAntifraudData(req.getOtherInfo());
        return riskInterfaceReqDto;
    }

    private ApiRespContentDto makeApiRespContentDto(AccessRespDto accessRespDto, CoreCustomerInf coreCustomerInf) {
        ApiRespContentDto apiRespContentDto = new ApiRespContentDto();
        boolean authFlag = false;//是否记录实名失败的标识
        boolean faceFlag = false;//是否记录人脸失败的标识
        switch (accessRespDto.getRiskDecisionNote3()) {
            case "USER_INFO_SUCCESS":
                //成功 根据身份证号查询授信信息
                log.info("实名认证成功！根据身份证号查询用户授信信息");
                apiRespContentDto.setResult("success");
//                apiRespContentDto.setResult("实名认证成功");
//                coreCustomerInf.setRealNameStatus("00");
//                updateCustmerInf(coreCustomerInf);
                break;
            case "USER_INFO_ONE_INCON":
                //信息填写错误，请检查后重新输入
                apiRespContentDto.setResult(BizDealError.CR_AUTH_NO_SAME_ERROR.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CR_AUTH_NO_SAME_ERROR.getMsg());
                authFlag = true;
                break;
            case "USER_INFO_INCON_WHITELIST":
                //认证失败，但属于白名单客户--返回成功
                log.info("认证失败，但属于白名单客户--返回成功");
                AuthInfo authInfo=new AuthInfo();
                updateCustomerSucc(coreCustomerInf,null,null);
//                apiRespContentDto.setResult(BizDealError.CR_AUTH_NO_SAME_WHITELISTC.getCode());
//                apiRespContentDto.setResult(BizDealError.CR_AUTH_NO_SAME_WHITELISTC.getMsg());
                apiRespContentDto.setResult("success");
                break;
            case "USER_INFO_INCON_NO_WHITELIST":
                //认证失败，请使用本人手机号码认证
                log.info("认证失败，请使用本人手机号码认证");
                apiRespContentDto.setResult(BizDealError.CR_AUTH_NO_SAMEN_NO_WHITELIST.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CR_AUTH_NO_SAMEN_NO_WHITELIST.getMsg());
                authFlag = true;
                break;
            case "AUTH_OTHER_EXCE":
                //系统处理异常，请联系客服人员
                apiRespContentDto.setResult(BizDealError.CR_SYS_ERROR.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CR_SYS_ERROR.getMsg());
                break;
            case "USER_OTHER_ERROR":
                //网络异常，请重新认证
                apiRespContentDto.setResult(BizDealError.CR_SYS_NETWORK_ERROR.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CR_SYS_NETWORK_ERROR.getMsg());
                break;
            case "USER_FACE_SUCCESS":
                //人脸识别成功
                log.info("人脸识别成功！根据身份证号查询用户授信信息");
                apiRespContentDto.setResult("success");
//                apiRespContentDto.setResult("人脸识别成功");
//                coreCustomerInf.setFaceRecognition("00");
                break;
            case "FACE_RETRY_EXCE":
                //识别失败，请重新拍照认证
                log.info("人脸图片识别失败！请重新拍照");
                apiRespContentDto.setResult(BizDealError.CR_FACE_RETRY_EXCE.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CR_FACE_RETRY_EXCE.getMsg());
                faceFlag = true;
                break;
            case "USER_FACE_FAILD":
                //识别失败，请重新拍照认证
                log.info("人脸图片识别失败！请重新拍照");
                apiRespContentDto.setResult(BizDealError.CR_FACE_RETRY_EXCE.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CR_FACE_RETRY_EXCE.getMsg());
                faceFlag = true;
                break;
            case "USER_FACE_INCON_ERROR":
                //认证失败，请联系客服人员或使用全额支付
                log.info("人脸认证失败！");
                faceFlag = true;
                apiRespContentDto.setResult(BizDealError.CR_FACE_CONFIRM_FAILD.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CR_FACE_CONFIRM_FAILD.getMsg());
                break;
            case "USER_FACE_IDINFO_INCON":
                //身份信息填写错误，请检查后重新输入
                log.info("身份信息填写错误，请检查后重新输入");
                apiRespContentDto.setResult(BizDealError.CR_FACE_IDINFO_INCON.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CR_FACE_IDINFO_INCON.getMsg());
                faceFlag = true;
                break;
            case "USER_FACE_OTHER_FAILD":
                //系统处理异常，请联系客服人员
                log.info("系统处理异常，请联系客服人员");
                apiRespContentDto.setResult(BizDealError.CR_FACE_IDINFO_INCON.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CR_FACE_IDINFO_INCON.getMsg());
                break;
            default:
                break;
        }
        if (authFlag) {
            int num = Integer.parseInt(coreCustomerInf.getErrAuthNum()) + 1;
            coreCustomerInf.setErrAuthNum(String.valueOf(num));
            coreCustomerInf.setErrCode(apiRespContentDto.getResult());
            updateCustmerInf(coreCustomerInf);
        }
        if (faceFlag) {
            int num = Integer.parseInt(coreCustomerInf.getErrFaceNum()) + 1;
            coreCustomerInf.setErrFaceNum(String.valueOf(num));
            coreCustomerInf.setErrCode(apiRespContentDto.getResult());
            updateCustmerInf(coreCustomerInf);
        }
        return apiRespContentDto;
    }

    private CoreCustomerInf getByAuthThree(AuthInfo authInfo) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("phone_number", authInfo.getPhoneNumber());
        queryWrapper.eq("id_no", authInfo.getIdNo());
        queryWrapper.eq("id_name", authInfo.getName());
        queryWrapper.orderByDesc("customer_id");
        queryWrapper.last("limit 1");
        CoreCustomerInf customerInf = coreCustomerInfMapper.selectOne(queryWrapper);
        return customerInf;
    }

    private boolean updateCustomerSucc(CoreCustomerInf coreCustomerInf,AuthInfo authInfo,CustomerFaceDto customerFaceDto){
        if(authInfo!=null){
            coreCustomerInf.setIdNo(authInfo.getIdNo());
            coreCustomerInf.setIdName(authInfo.getName());
            coreCustomerInf.setIdCardInfo(JSONObject.toJSONString(authInfo));
            coreCustomerInf.setRealNameStatus("00");
        }
        if(customerFaceDto!=null){
            //TODO 后续需要将人脸图片上传至oss
//            coreCustomerInf.setFaceImg(customerFaceDto.getFaceInfo());
            coreCustomerInf.setFaceRecognition("00");
        }
        return updateCustmerInf(coreCustomerInf);
    }


    private boolean updateCustmerInf(CoreCustomerInf coreCustomerInf) {
        return SqlHelper.retBool(coreCustomerInfMapper.updateById(coreCustomerInf));
    }


    /**
     * 客户信息查询(新)
     *
     * @param apiReqDto
     * @return
     */
    @Override
    public ApiRespDto<CustResultDto> queryRisk(ApiReqDto<CustomerQueryDto> apiReqDto) {
//        apiReqDto.validateParam();
        CustomerQueryDto queryDto = apiReqDto.getContent();
        //数据校验
        //queryDto.validateParam();
        //查询信息
        CoreCustomerInf customerInf = coreCustomerInfMapper.selectById(queryDto.getCustomerId());
        CustResultDto custResultDto = new CustResultDto();
        if (customerInf == null) {
            custResultDto.setResult("F");
            custResultDto.setResultMsg("客户信息查询失败");
//            intoFeign.custOperate(writeLog(customerInf,InvokeTypeEnum.ADMIN.getCode(),JSONObject.toJSONString(apiReqDto),custResultDto));
            return ApiRespDto.success(ResponseDto.successResp(custResultDto));
        }
        custResultDto.setCustomerId(customerInf.getCustomerId());
        switch (customerInf.getRealNameStatus()) {
            case "00":
                //已经实名
                break;
            case "01":
                //未实名
                if (Integer.parseInt(customerInf.getErrAuthNum()) > 0) {
                    custResultDto.setResult("S");
                    custResultDto.setCustCreditStatus("01");//实名失败

                    custResultDto.setCreditErrorCode(customerInf.getErrCode());
                } else {
                    custResultDto.setResult("S");
                    custResultDto.setCustCreditStatus("00");//未实名
//                    custResultDto.setCreditErrorCode(customerInf.getErrCode());
                }
                custResultDto.setDefaultQuota("0.00");
                custResultDto.setUsableQuota("0.00");
				customerOperateManager.custOperate(writeLog(customerInf,InvokeTypeEnum.ADMIN.getCode(),"0",JSONObject.toJSONString(apiReqDto),custResultDto));

                return ApiRespDto.success(ResponseDto.successResp(custResultDto));
            default:
                break;
        }
        switch (customerInf.getFaceRecognition()) {
            case "00":
                //人脸认证通过
                custResultDto.setCustCreditStatus("04");
                break;
            case "01":
                //未人脸
                if (Integer.parseInt(customerInf.getErrFaceNum()) > 0) {
                    custResultDto.setResult("S");
                    custResultDto.setCustCreditStatus("03");//人脸失败
                    custResultDto.setCreditErrorCode(customerInf.getErrCode());
                } else {
                    custResultDto.setResult("S");
                    custResultDto.setCustCreditStatus("02");//未人脸
//                    custResultDto.setCreditErrorCode(customerInf.getErrCode());
                }
                custResultDto.setDefaultQuota("0.00");
                custResultDto.setUsableQuota("0.00");
				customerOperateManager.custOperate(writeLog(customerInf,InvokeTypeEnum.ADMIN.getCode(),"01",JSONObject.toJSONString(apiReqDto),custResultDto));
                return ApiRespDto.success(ResponseDto.successResp(custResultDto));
            default:
                break;
        }
        if(customerInf.getCreditStatus()!=null&& customerInf.getCreditStatus().equals(CreditStatusEnum.CREDITED.getCode())){
            custResultDto.setResult("S");
            custResultDto.setCustCreditStatus("06");//授信成功，但没有授信记录的。走全额付
            custResultDto.setDefaultQuota("0.00");
            custResultDto.setUsableQuota("0.00");
            return ApiRespDto.success(ResponseDto.successResp(custResultDto));
        }
       // ResponseDto<CreditQuotaQueryRespDto> responseDto = coreUserQuotaService.customerCreditQuery(CreditQuotaQueryReqDto.build("C", customerInf.getCustomerId(), null, null));
		// TODO: 2022/8/23 查询授信位置待定
		ResponseDto<CreditQuotaQueryRespDto> responseDto = null;
        log.info("调信贷中心查询用户授信结果：{}", responseDto);
        // 查询授信失败
        if (responseDto.isFail()) {
            custResultDto.setResult(BizDealError.CR_SYS_ERROR.getCode());
            custResultDto.setResultMsg(BizDealError.CR_SYS_ERROR.getMsg());
			customerOperateManager.custOperate(writeLog(customerInf,InvokeTypeEnum.ADMIN.getCode(),"00",JSONObject.toJSONString(apiReqDto),custResultDto));
            return ApiRespDto.success(ResponseDto.successResp(custResultDto));
        }
        CreditQuotaQueryRespDto creditQuotaQueryRespDto = responseDto.getBizContent();
        if (StringUtils.equals(creditQuotaQueryRespDto.isResult(), "S")) {
            custResultDto.setResult("S");
            custResultDto.setCustCreditStatus("06");//授信成功
            custResultDto.setDefaultQuota(creditQuotaQueryRespDto.getDefaultQuota());
            custResultDto.setUsableQuota(creditQuotaQueryRespDto.getUsableQuota());
        } else if(StringUtils.equals(creditQuotaQueryRespDto.isResult(), CreditStatusEnum.CREDIT_FAILD.getCode())){
            //授信失败
            custResultDto.setResult("S");
            custResultDto.setDefaultQuota("0.00");
            custResultDto.setUsableQuota("0.00");
            custResultDto.setCustCreditStatus("05");//授信失败
        }else {
            custResultDto.setResult("S");
            custResultDto.setDefaultQuota("0.00");
            custResultDto.setUsableQuota("0.00");
            custResultDto.setCustCreditStatus("04");//未授信
        }
		customerOperateManager.custOperate(writeLog(customerInf,InvokeTypeEnum.ADMIN.getCode(),"01",JSONObject.toJSONString(apiReqDto),custResultDto));
        return ApiRespDto.success(ResponseDto.successResp(custResultDto));
    }

    /**
     * 手机号修改
     * @param customerPhoneUpdDto
     * @return
     */
    @Override
    public ApiRespContentDto phoneUpd(CustomerPhoneUpdDto customerPhoneUpdDto) {
        log.info("客户手机号修改，入参{}",customerPhoneUpdDto);
        ApiRespContentDto apiRespContentDto = new ApiRespContentDto();
        //查询客户信息
        CoreCustomerInf coreCustomerInf = coreCustomerInfMapper.selectById(customerPhoneUpdDto.getCustomerId());
        if (null == coreCustomerInf) {
            log.info("客户信息不存在！");
            return new ApiRespContentDto("F", "客户信息不存在");
        }
        //记调用流水
//        intoFeign.custOperate(writeLog(coreCustomerInf,InvokeTypeEnum.PHONE_UPD.getCode(),"01",JSONObject.toJSONString(customerPhoneUpdDto),null));
        if(coreCustomerInf.getPhoneNumber().equals(customerPhoneUpdDto.getPhoneNumber())){
            log.info("【{}】该手机号已完成认证！请勿重复修改！",customerPhoneUpdDto.getPhoneNumber());
            return new ApiRespContentDto(BizDealError.CORE_PHONE_SAME.getCode(), BizDealError.CORE_PHONE_SAME.getMsg());
        }
        if(!"00".equals(coreCustomerInf.getRealNameStatus())&&!"00".equals(coreCustomerInf.getFaceRecognition())){
            log.info("该客户还未通过新客准入");
            return new ApiRespContentDto(BizDealError.CORE_PHONE_NO_AUTH.getCode(), BizDealError.CORE_PHONE_NO_AUTH.getMsg());
        }
        //验证错误次数
//        CustOperateLogReqDto custOperateLogReqDto=new CustOperateLogReqDto();
//        custOperateLogReqDto.setCustomerId(coreCustomerInf.getCustomerId());
//        custOperateLogReqDto.setInvokeType(InvokeTypeEnum.PHONE_UPD.getCode());
//        R<List> logResult=intoFeign.queryOperate(custOperateLogReqDto);
		QueryWrapper operate = new QueryWrapper();
		operate.eq("customer_id",coreCustomerInf.getCustomerId());
		operate.eq("invoke_type",InvokeTypeEnum.PHONE_UPD.getCode());
		operate.eq("invoke_drctn",InvokeTypeEnum.PAY_TO_RISK.getCode());
		operate.ge("DATE_FORMAT(created_time,'%Y%m%d')",LocalDateTime.now().minus(30, ChronoUnit.DAYS ).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		List<CrCustomerOperateLog> customerOperateLogs = crCustomerOperateLogService.list(operate);
		if(!customerOperateLogs.isEmpty() && customerOperateLogs.size()>=3){
			log.error("新手机【{}】号验证次数超限，修改失败",customerPhoneUpdDto.getPhoneNumber());
			return new ApiRespContentDto(BizDealError.CORE_PHONE_FAIL_EXCE.getCode(), BizDealError.CORE_PHONE_FAIL_EXCE.getMsg());
		}
//        if(logResult.getData().size()>=3&&null!=logResult.getData()){
//            log.error("新手机【{}】号验证次数超限，修改失败",customerPhoneUpdDto.getPhoneNumber());
//            return new ApiRespContentDto(BizDealError.CORE_PHONE_FAIL_EXCE.getCode(), BizDealError.CORE_PHONE_FAIL_EXCE.getMsg());
//        }
        //发送三要素
        AuthInfo authInfo=new AuthInfo();
        authInfo.setIdNo(coreCustomerInf.getIdNo());
        authInfo.setName(coreCustomerInf.getIdName());
        authInfo.setPhoneNumber(customerPhoneUpdDto.getPhoneNumber());
        apiRespContentDto = invokingAuthFaceByPhone(authInfo,null, coreCustomerInf);
        if("success".equals(apiRespContentDto.getResult())){
            apiRespContentDto.setResult("S");
            log.info("认证成功，三要素信息{}，客户信息{}",authInfo,coreCustomerInf);
        }else {
            if(!"CORE_PHONE_FACE_FAIL".equals(apiRespContentDto.getResult())){
				customerOperateManager.custOperate(writeLog(coreCustomerInf,InvokeTypeEnum.PHONE_UPD.getCode(),"01",JSONObject.toJSONString(customerPhoneUpdDto),apiRespContentDto));
            }
            return apiRespContentDto;
        }
        //发送人脸
        log.info("上传人脸图片至oss");
        String fileName=ossFacePath+"/"+coreCustomerInf.getIdName()+coreCustomerInf.getIdNo()+"_"+DateUtils.getDateTime()+".jpeg";
        //上传人脸图片至ossx
        upload(fileName,customerPhoneUpdDto.getFaceInfo());
        CustomerFaceDto customerFaceDto=new CustomerFaceDto();
        customerFaceDto.setCustomerId(coreCustomerInf.getCustomerId());
        customerFaceDto.setFaceInfo(customerPhoneUpdDto.getFaceInfo());
        apiRespContentDto = invokingAuthFaceByPhone(null,customerFaceDto, coreCustomerInf);
        if("success".equals(apiRespContentDto.getResult())){
            apiRespContentDto.setResult("S");
            log.info("人脸认证成功，客户信息{}",authInfo,coreCustomerInf);
        }else {
			customerOperateManager.custOperate(writeLog(coreCustomerInf,InvokeTypeEnum.PHONE_UPD.getCode(),"01",JSONObject.toJSONString(customerPhoneUpdDto),apiRespContentDto));
            return apiRespContentDto;
        }
        //修改客户信息
        log.info("三要素-人脸均认证通过，可更换手机号，新手机号【{}】，曾用手机号【{}】",customerPhoneUpdDto.getPhoneNumber(),coreCustomerInf.getPhoneNumber());
        String oldPhone=coreCustomerInf.getPhoneNumber();
        CoreCustomerInf customerInfUpdate = new CoreCustomerInf();
        customerInfUpdate.setCustomerId(coreCustomerInf.getCustomerId());
		customerInfUpdate.setOldPhoneNumber(oldPhone);
		customerInfUpdate.setPhoneNumber(customerPhoneUpdDto.getPhoneNumber());
        coreCustomerInfMapper.updateById(customerInfUpdate);
        return new ApiRespContentDto("S", "修改手机号成功");
    }

    //记录操作日志
    private CustOperateLogReqDto writeLog(CoreCustomerInf coreCustomerInf, String type, String status, String info, ApiRespContentDto apiRespContentDto){
        CustOperateLogReqDto custOperateLogReqDto=new CustOperateLogReqDto();
        custOperateLogReqDto.setCustomerId(coreCustomerInf.getCustomerId());
        custOperateLogReqDto.setOperateId(sequence.nextNo());
        custOperateLogReqDto.setHeadInfo(info);
        custOperateLogReqDto.setInvokeType(type);
        custOperateLogReqDto.setReqInfo(info);
        custOperateLogReqDto.setInvokeStatus(status);
        custOperateLogReqDto.setInvokeDrctn(InvokeTypeEnum.APPLET_TO_PAY.getCode());
        custOperateLogReqDto.setRespInfo(JSONObject.toJSONString(apiRespContentDto));
        custOperateLogReqDto.setRespCode(apiRespContentDto.getResult());
        custOperateLogReqDto.setRespMsg(apiRespContentDto.getResultMsg());
        log.info("记录客户操作流水--{}",custOperateLogReqDto);
        return  custOperateLogReqDto;
    }


    /**
     *
     * @param fileName 文件名
     * @param faceInfo base64人脸图片
     * @return
     */
    public boolean upload(String fileName,String faceInfo) {
        boolean result = false;
        try {

            byte[] bytes = new BASE64Decoder().decodeBuffer(faceInfo);  //将字符串转换为byte数组，这里的content是那一串base64密文,不包含（data:img/jpg;base64,）
            @Cleanup
            InputStream inputStream = new ByteArrayInputStream(bytes);
            boolean upload=ossService.upload(fileName, inputStream);
            if (!upload) {
                log.info("上传文件服务器失败！文件名: {}", fileName);
            } else {
                log.info("上传文件服务器成功！文件名：{}", fileName);
            }
            return true;
        } catch (Exception e) {
            log.error("文件({})上传失败", fileName, e);
        }
        return result;
    }

    /**
     * 调用风控实名人脸接口
     *
     * @param infoDto
     */
    private ApiRespContentDto invokingAuthFaceByPhone(AuthInfo infoDto, CustomerFaceDto customerFaceDto,CoreCustomerInf coreCustomerInf) {

        RiskInterfaceReqDto riskInterfaceReqDto=new RiskInterfaceReqDto();
        if(infoDto!=null){
            riskInterfaceReqDto = makeAuthDto(infoDto);
        }else {
            riskInterfaceReqDto=makeFaceDto(customerFaceDto,coreCustomerInf);
        }
        ApiRespContentDto apiRespContentDto = new ApiRespContentDto();
        try {
            //发送实名认证请求
            CustOperateLogReqDto custOperateReqDto=new CustOperateLogReqDto();
            custOperateReqDto.setOperateId(sequence.nextNo());
            custOperateReqDto.setInvokeType(InvokeTypeEnum.PAY_TO_RISK.getCode());
            custOperateReqDto.setCustomerId(coreCustomerInf.getCustomerId());
			custOperateReqDto.setInvokeStatus("01");
            custOperateReqDto.setHeadInfo(JSONObject.toJSONString(riskInterfaceReqDto));
//            riskInterfaceReqDto.setCustOperateReqDto(custOperateReqDto);
            log.info("调风控接口实名/人脸认证入参：{}", riskInterfaceReqDto);
			RiskInterfaceRespDto respDto = riskService.risk(riskInterfaceReqDto);
            log.info("调风控接口实名/人脸认证出参：{}", respDto);
			custOperateReqDto.setRespInfo(JSONObject.toJSONString(respDto));
            if (null == respDto || !"00000000".equals(respDto.getRecode())) {
				custOperateReqDto.setRespCode("F");
				customerOperateManager.custOperate(custOperateReqDto);
                apiRespContentDto.setResult(BizDealError.CR_SYS_ERROR.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CR_SYS_ERROR.getMsg());
                return apiRespContentDto;
            }
            AccessRespDto accessRespDto = ConvertUtils.convertData(respDto.getData(), AccessRespDto.class);
            log.info("处理风控返回结果{}", accessRespDto);
			custOperateReqDto.setRespMsg(JSONObject.toJSONString(accessRespDto));
            if("1".equals(accessRespDto.getDecisionResult())){//1 通过 2 拒绝 3 人工（暂不输出）
                //通过
				custOperateReqDto.setRespCode("S");
				customerOperateManager.custOperate(custOperateReqDto);
                apiRespContentDto.setResult("success");
            }else {
                //拒绝
				custOperateReqDto.setRespCode("F");
				customerOperateManager.custOperate(custOperateReqDto);
                apiRespContentDto = makePhoneAuth(accessRespDto, coreCustomerInf);
            }
            return apiRespContentDto;
        } catch (Exception e) {
            log.error("系统异常:{}", e.getMessage());
            apiRespContentDto.setResult(BizDealError.CR_SYS_ERROR.getCode());
            apiRespContentDto.setResultMsg(BizDealError.CR_SYS_ERROR.getMsg());
            return apiRespContentDto;
            //更新调用结果为失败
//            throw new OrderPayDealException(BizDealError.CR_SYS_ERROR);
        }
    }

    private ApiRespContentDto makePhoneAuth(AccessRespDto accessRespDto, CoreCustomerInf coreCustomerInf) {
        ApiRespContentDto apiRespContentDto = new ApiRespContentDto();

        switch (accessRespDto.getRiskDecisionNote3()) {
            case "USER_INFO_SUCCESS":
                //成功 根据身份证号查询授信信息
                log.info("实名认证成功！根据身份证号查询用户授信信息");
                apiRespContentDto.setResult("success");
                break;
            case "USER_INFO_ONE_INCON":
                //信息填写错误，请检查后重新输入
                apiRespContentDto.setResult(BizDealError.CORE_PHONE_AUTH_ERROR.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CORE_PHONE_AUTH_ERROR.getMsg());
                break;
            case "USER_INFO_INCON_WHITELIST":
                //认证失败，但属于白名单客户--返回成功
                log.info("认证失败，但属于白名单客户--返回成功");
                AuthInfo authInfo=new AuthInfo();
                updateCustomerSucc(coreCustomerInf,null,null);
                apiRespContentDto.setResult("success");
                break;
            case "USER_INFO_INCON_NO_WHITELIST":
                //认证失败，请使用本人手机号码认证
                log.info("认证失败，请使用本人手机号码认证");
                apiRespContentDto.setResult(BizDealError.CORE_PHONE_AUTH_FAIL.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CORE_PHONE_AUTH_FAIL.getMsg());
                break;
            case "AUTH_OTHER_EXCE":
                //系统处理异常，请联系客服人员
                apiRespContentDto.setResult(BizDealError.CR_SYS_ERROR.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CR_SYS_ERROR.getMsg());
                break;
            case "USER_OTHER_ERROR":
                //网络异常，请重新认证
                apiRespContentDto.setResult(BizDealError.CR_SYS_NETWORK_ERROR.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CR_SYS_NETWORK_ERROR.getMsg());
                break;
            case "USER_FACE_SUCCESS":
                //人脸识别成功
                log.info("人脸识别成功！根据身份证号查询用户授信信息");
                apiRespContentDto.setResult("success");
                break;
            case "FACE_RETRY_EXCE":
                //识别失败，请重新拍照认证
                log.info("人脸图片识别失败！请重新拍照");
                apiRespContentDto.setResult(BizDealError.CORE_PHONE_FACE_ERROR.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CORE_PHONE_FACE_ERROR.getMsg());
                break;
            case "USER_FACE_FAILD":
                //识别失败，请重新拍照认证
                log.info("人脸图片识别失败！请重新拍照");
                apiRespContentDto.setResult(BizDealError.CORE_PHONE_FACE_FAIL.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CORE_PHONE_FACE_FAIL.getMsg());
                break;
            case "USER_FACE_INCON_ERROR":
                //认证失败，请联系客服人员或使用全额支付
                log.info("人脸认证失败！");
                apiRespContentDto.setResult(BizDealError.CORE_PHONE_FACE_ERROR.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CORE_PHONE_FACE_ERROR.getMsg());
                break;
            case "USER_FACE_IDINFO_INCON":
                //身份信息填写错误，请检查后重新输入
                log.info("身份信息填写错误，请检查后重新输入");
                apiRespContentDto.setResult(BizDealError.CORE_PHONE_FACE_ERROR.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CORE_PHONE_FACE_ERROR.getMsg());
                break;
            case "USER_FACE_OTHER_FAILD":
                //系统处理异常，请联系客服人员
                log.info("系统处理异常，请联系客服人员");
                apiRespContentDto.setResult(BizDealError.CR_FACE_IDINFO_INCON.getCode());
                apiRespContentDto.setResultMsg(BizDealError.CR_FACE_IDINFO_INCON.getMsg());
                break;
            default:
                break;
        }
        return apiRespContentDto;
    }
}
