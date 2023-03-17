package com.sunyard.woopay.service.core.manager;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.util.BeanUtils;
import com.kuye.chydan.common.core.util.StringUtils;
import com.kuye.chydan.service.channel.dto.request.ImageInfo;
import com.kuye.chydan.service.channel.dto.request.PhotoCopyCollectDto;
import com.kuye.chydan.service.channel.dto.response.PhotoCopyCollectResDto;
import com.kuye.chydan.service.channel.feign.ChydanCpcnServiceFeign;
import com.kuye.chydan.service.order.dto.req.account.AcctInfoMainDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.enums.AcctApplyStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctOpenProcessEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.ImageBase64Converter;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.AcctLogApply;
import com.sunyard.woopay.service.core.dto.req.ImageFileCollectReqDto;
import com.sunyard.woopay.service.core.dto.resp.ImageFileCollectRespDto;
import com.sunyard.woopay.service.core.enums.AcctBizError;
import com.sunyard.woopay.service.core.service.AcctInfoMainService;
import com.sunyard.woopay.service.core.service.AcctLogApplyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;

/**
 * @author daoq.c
 * @description 影印件补发采集上送
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class OpenRetryImageFileManager {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private OssService ossService;

    @Autowired(required = false)
    private ChydanCpcnServiceFeign cpcnServiceFeign;

    @Autowired(required = false)
    private ChydanOrderFeign orderFeign;
	@Autowired
	private AcctInfoMainService acctInfoMainService;

    @Autowired
    private AcctLogApplyService acctLogApplyService;

    /**
     * 影印件补发
     * @param imageFileCollectReq
     * @return
     */
    public R retryImageFileCollectHandler(ImageFileCollectReqDto imageFileCollectReq){
        try {
            log.info("收到影印件补发上传请求:{}", JSONUtil.toJsonStr(imageFileCollectReq));
            // 请求参数校验
            imageFileCollectReq.validateParam();

            // 查询影印件采集进度
            AcctLogApply acctLogApply = acctLogApplyService.getOne(
                    Wrappers.<AcctLogApply>query().lambda()
                            .eq(AcctLogApply::getDeletedFlag, DeletedFlagEnum.DEFAULT.getCode())
                            .eq(AcctLogApply::getBlngSrcTp, imageFileCollectReq.getBlngSrcTp())
                            .eq(AcctLogApply::getBlngSrcId, imageFileCollectReq.getBlngSrcId())
                            .eq(AcctLogApply::getGalleryId, imageFileCollectReq.getGalleryId())
                            .eq(AcctLogApply::getApplyType, AcctOpenProcessEnum.IMAGE_COLLECT.getCode()));

            log.info("影印件采集进度：{}", JSONUtil.toJsonStr(acctLogApply));
            if(null==acctLogApply){
                return R.failed("影印件未完成采集，不支持补发提交");
            } else if(StringUtils.equals(acctLogApply.getApplyStatus(), AcctApplyStatusEnum.SUCCESS.getCode())){
                return R.failed("影印件已完成采集，无需补发提交");
            }
            // 查询影印件补发采集进度
            AcctLogApply retryAcctLogApply = acctLogApplyService.getOne(
                    Wrappers.<AcctLogApply>query().lambda()
                            .eq(AcctLogApply::getDeletedFlag, DeletedFlagEnum.DEFAULT.getCode())
                            .eq(AcctLogApply::getBlngSrcTp, imageFileCollectReq.getBlngSrcTp())
                            .eq(AcctLogApply::getBlngSrcId, imageFileCollectReq.getBlngSrcId())
                            .eq(AcctLogApply::getGalleryId, imageFileCollectReq.getGalleryId())
                            .eq(AcctLogApply::getApplyType, AcctOpenProcessEnum.RETRY_IMAGE_COLLECT.getCode()));
            if(null == retryAcctLogApply){
                // 初次提交，新增申请记录
                retryAcctLogApply = new AcctLogApply();
                BeanUtils.copyProperties(imageFileCollectReq, retryAcctLogApply);
                retryAcctLogApply.setApplyData(JSONUtil.toJsonStr(imageFileCollectReq));
                retryAcctLogApply.setApplyType(AcctOpenProcessEnum.RETRY_IMAGE_COLLECT.getCode());
                acctLogApplyService.insert(retryAcctLogApply);
            } else {
                // 再次提交，先伪删除上次申请记录，再新增本次申请记录
                AcctLogApply retryAcctLogApplyNew = new AcctLogApply();
                BeanUtils.copyProperties(imageFileCollectReq, retryAcctLogApplyNew);
                retryAcctLogApplyNew.setApplyData(JSONUtil.toJsonStr(imageFileCollectReq));
                retryAcctLogApplyNew.setApplyType(AcctOpenProcessEnum.RETRY_IMAGE_COLLECT.getCode());
                acctLogApplyService.againInsert(retryAcctLogApply, retryAcctLogApplyNew);
                retryAcctLogApply = retryAcctLogApplyNew;
            }

            // 组装影印件上送参数
            PhotoCopyCollectDto photoCopyCollectDto = buildReqParam(imageFileCollectReq, acctLogApply.getGalleryBackOtherData());
            log.info("补发影印件采集请求至通道前置，入参：{}", JSONUtil.toJsonStr(photoCopyCollectDto));

            // 调用前置通道接口
            R result = cpcnServiceFeign.photoCopyCollect(photoCopyCollectDto);
            log.info("补发影印件采集请求至通道前置，回参：{}", JSONUtil.toJsonStr(result));

            // 处理回执结果，封装应答
            return buildResponse(result, retryAcctLogApply);

        } catch (Exception e) {
            log.error("影印件采集上传，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 处理回执结果，封装应答
     * @param result
     * @param acctLogApply
     * @return
     */
    private R buildResponse(R result, AcctLogApply acctLogApply) {
        ImageFileCollectRespDto imageFileCollectResp = new ImageFileCollectRespDto();
        if(result.isFail()){
            acctLogApply.setApplyStatus(AcctApplyStatusEnum.FAILED.getCode());
            imageFileCollectResp.setResult(AcctApplyStatusEnum.FAILED.getCode());
            imageFileCollectResp.setResultMsg(result.getMsg());
        } else {
            // 解析通道前置回执明细数据
            PhotoCopyCollectResDto photoCopyCollectResDto = ConvertUtils.convertData(result.getData(), PhotoCopyCollectResDto.class);
            if(StringUtils.equals(photoCopyCollectResDto.getStatus(), "20")){
                // 采集成功
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.ACCEPT.getCode());
                acctLogApply.setGalleryBackId(photoCopyCollectResDto.getTxSN());
                imageFileCollectResp.setResult(AcctApplyStatusEnum.ACCEPT.getCode());
                imageFileCollectResp.setImagefileTxSn(photoCopyCollectResDto.getTxSN());
            } else {
                // 采集失败
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.FAILED.getCode());
                imageFileCollectResp.setResult(AcctApplyStatusEnum.FAILED.getCode());
                imageFileCollectResp.setResultMsg(photoCopyCollectResDto.getResponseMessage());
            }
        }
        acctLogApply.setGalleryBackData(JSONUtil.toJsonStr(result));
        acctLogApplyService.update(acctLogApply);
        return R.ok(imageFileCollectResp);
    }

    /**
     * 影印件补发参数
     * @param reqDto
     * @param galleryBackOtherData
     * @return
     */
    private PhotoCopyCollectDto buildReqParam(ImageFileCollectReqDto reqDto, Object galleryBackOtherData) {
        try {
            PhotoCopyCollectDto photoCopyCollectDto = new PhotoCopyCollectDto();
            // 补发证件照
//            AcctInfoMain acctInfoMain = acctInfoMainService.getOne(
//                    Wrappers.<AcctInfoMain>query().lambda()
//                            .eq(AcctInfoMain::getBlngSrcTp, reqDto.getBlngSrcTp())
//                            .eq(AcctInfoMain::getBlngSrcId, reqDto.getBlngSrcId())
//                            .eq(AcctInfoMain::getGalleryId, reqDto.getGalleryId()));
//            AcctInfoMainDto acctInfoMain = orderFeign.findOneAcct(reqDto.getBlngSrcId(), reqDto.getBlngSrcTp(), reqDto.getGalleryId(),"").getData();
			R<AcctInfoMainDto> r = acctInfoMainService.findOne(reqDto.getBlngSrcId(), reqDto.getBlngSrcTp(), reqDto.getGalleryId(),"");
			if(r.isFail()){
				throw new RuntimeException("电子账户查询异常失败");
			}
			AcctInfoMainDto acctInfoMain = r.getData();
            if(null==acctInfoMain || StringUtils.isEmpty(acctInfoMain.getGalleryUserId())){
                throw new RuntimeException("电子账户查询异常失败");
            }
            photoCopyCollectDto.setUserID(acctInfoMain.getGalleryUserId());
            // 11-壹企付-实名用户补充影印件
            photoCopyCollectDto.setBusinessType("11");
            // 交易流水号
            photoCopyCollectDto.setTxSN(sequence.nextNo());
            // 影印件采集存放集合
            ArrayList<ImageInfo> imageInfos = new ArrayList<>();

            // 解析原驳回证件类型
            JSONObject jsonObject = JSONUtil.parseObj(galleryBackOtherData);
            if(null == jsonObject){
                throw new RuntimeException("暂不支持影印件补发，请联系管理员！");
            }
            String rejectImageType = JSONUtil.parseObj(jsonObject.getStr("messageData")).getStr("rejectImageType");

            // 转换数组
            String[] rejectImageTypes = rejectImageType.split(";");

            if(StringUtils.equals("00", reqDto.getAcctType())){
                // 企业用户
                photoCopyCollectDto.setUserType("12");

                for (int i = 0; i < rejectImageTypes.length; i++) {
                    if(StringUtils.equals("10",rejectImageTypes[i])
                            || StringUtils.equals("60",rejectImageTypes[i])
                            || StringUtils.equals("50",rejectImageTypes[i])
                            || StringUtils.equals("55",rejectImageTypes[i])){
                        // 法人证件照人像面
                        ImageInfo legalPersonIdCardCopy = new ImageInfo();
                        legalPersonIdCardCopy.setImageType(rejectImageTypes[i]);
                        legalPersonIdCardCopy.setImageContent(loadImageFile(reqDto.getLegalPersonInfo().getCopy()));
                        imageInfos.add(legalPersonIdCardCopy);

                    } else if(StringUtils.equals("11",rejectImageTypes[i])
                            || StringUtils.equals("61",rejectImageTypes[i])
                            || StringUtils.equals("51",rejectImageTypes[i])
                            || StringUtils.equals("56",rejectImageTypes[i])){
                        // 法人证件照国徽面
                        ImageInfo legalPersonIdCardNational = new ImageInfo();
                        legalPersonIdCardNational.setImageType(rejectImageTypes[i]);
                        legalPersonIdCardNational.setImageContent(loadImageFile(reqDto.getLegalPersonInfo().getNational()));
                        imageInfos.add(legalPersonIdCardNational);

                    } else if(StringUtils.equals("20",rejectImageTypes[i])){
                        // 统一社会信用代码证件照
                        ImageInfo businessLicenseCopy = new ImageInfo();
                        businessLicenseCopy.setImageType("20");
                        businessLicenseCopy.setImageContent(loadImageFile(reqDto.getBusinessInfo().getCopy()));
                        imageInfos.add(businessLicenseCopy);

                    } else if(StringUtils.equals("21",rejectImageTypes[i])){
                        // 基本开户证明
                        ImageInfo openProveImageFileCopy = new ImageInfo();
                        openProveImageFileCopy.setImageType("21");
                        openProveImageFileCopy.setImageContent(loadImageFile(reqDto.getOpenProveImageFileCopy()));
                        imageInfos.add(openProveImageFileCopy);

                    }  else if(StringUtils.equals("13",rejectImageTypes[i])){
                        // 经办人证件照人像面
                        ImageInfo consigneePersonInfoCopy = new ImageInfo();
                        consigneePersonInfoCopy.setImageType("13");
                        consigneePersonInfoCopy.setImageContent(loadImageFile(reqDto.getConsigneePersonInfo().getCopy()));
                        imageInfos.add(consigneePersonInfoCopy);

                    } else if(StringUtils.equals("14",rejectImageTypes[i])){
                        // 经办人证件照国徽面
                        ImageInfo consigneePersonInfoNational = new ImageInfo();
                        consigneePersonInfoNational.setImageType("14");
                        consigneePersonInfoNational.setImageContent(loadImageFile(reqDto.getConsigneePersonInfo().getNational()));
                        imageInfos.add(consigneePersonInfoNational);
                    }
                }
                photoCopyCollectDto.setImageInfoList(imageInfos);

            } else if(StringUtils.equals("01", reqDto.getAcctType())){
                // 个体工商户
                photoCopyCollectDto.setUserType("13");
                for (int i = 0; i < rejectImageTypes.length; i++) {
					if(StringUtils.equals("10",rejectImageTypes[i])
							|| StringUtils.equals("60",rejectImageTypes[i])
							|| StringUtils.equals("50",rejectImageTypes[i])
							|| StringUtils.equals("55",rejectImageTypes[i])){
                        // 身份证人像面
                        ImageInfo legalPersonIdCardCopy = new ImageInfo();
                        legalPersonIdCardCopy.setImageType(rejectImageTypes[i]);
                        legalPersonIdCardCopy.setImageContent(loadImageFile(reqDto.getOperatorInfo().getCopy()));
                        imageInfos.add(legalPersonIdCardCopy);

					} else if(StringUtils.equals("11",rejectImageTypes[i])
							|| StringUtils.equals("61",rejectImageTypes[i])
							|| StringUtils.equals("51",rejectImageTypes[i])
							|| StringUtils.equals("56",rejectImageTypes[i])){
                        // 身份证国徽面
                        ImageInfo legalPersonIdCardNational = new ImageInfo();
                        legalPersonIdCardNational.setImageType(rejectImageTypes[i]);
                        legalPersonIdCardNational.setImageContent(loadImageFile(reqDto.getOperatorInfo().getNational()));
                        imageInfos.add(legalPersonIdCardNational);

                    } else if(StringUtils.equals("30",rejectImageTypes[i])){
                        // 工商证件照
                        ImageInfo businessLicenseCopy = new ImageInfo();
                        businessLicenseCopy.setImageType("30");
                        businessLicenseCopy.setImageContent(loadImageFile(reqDto.getRetailerInfo().getCopy()));
                        imageInfos.add(businessLicenseCopy);

                    }
                }
                photoCopyCollectDto.setImageInfoList(imageInfos);
            }
            return photoCopyCollectDto;

        } catch (Exception e) {
            log.error("影印件采集上送请求数据，组装处理失败！！！", e);
            throw new AccountException(AcctBizError.BUILD_REQUEST_DATA_ERR);
        }
    }

    /**
     * 文件服务器读取图片文件，转成Base64字符串返回
     * @param imageFileId
     * @return
     * @throws Exception
     */
    private String loadImageFile(String imageFileId) throws Exception{
        try {
            // 获取文件服务器文件
            InputStream inputStream = ossService.loadStream(imageFileId);
            if(null == inputStream){
                throw new RuntimeException("文件服务器获取影印件文件失败");
            }
            // BASE64转换处理
            return ImageBase64Converter.convertFileToBase64(inputStream);
        } catch (Exception e){
            log.error("获取影印件转换Base64字符串错误：", e);
            throw new AccountException(AcctBizError.FILESYS_GET_IMG_FAIL);
        }
    }
}
