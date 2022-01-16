package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.CommonConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctOpenProcessEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogApply;
import com.sunyard.woopay.service.account.dto.req.ImageFileCollectReqDto;
import com.sunyard.woopay.service.account.dto.resp.ImageFileCollectRespDto;
import com.sunyard.woopay.service.account.enums.AcctBizError;
import com.sunyard.woopay.service.account.exception.AccountException;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import com.sunyard.woopay.service.account.service.AcctLogApplyService;
import com.sunyard.woopay.service.channel.dto.request.ImageInfo;
import com.sunyard.woopay.service.channel.dto.request.PhotoCopyCollectDto;
import com.sunyard.woopay.service.channel.dto.response.PhotoCopyCollectResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;

/**
 * @author daoq.c
 * @description 影印件采集上送
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class OpenImageFileManager {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private OssService ossService;

    @Autowired
    private CpcnServiceFeign cpcnServiceFeign;

    @Autowired
    private AcctInfoMainService acctInfoMainService;

    @Autowired
    private AcctLogApplyService acctLogApplyService;

    /**
     * 影印件采集上传
     * @param imageFileCollectReq
     * @return
     */
    public R imageFileCollectHandler(ImageFileCollectReqDto imageFileCollectReq){
        try {
            log.info("收到影印件上传请求:{}", JSONUtil.toJsonStr(imageFileCollectReq));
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
            log.info("电子账户开户进度：{}", JSONUtil.toJsonStr(acctLogApply));
            if(null == acctLogApply){
                // 初次提交，新增申请记录
                acctLogApply = new AcctLogApply();
                BeanUtils.copyProperties(imageFileCollectReq, acctLogApply);
                acctLogApply.setApplyData(JSONUtil.toJsonStr(imageFileCollectReq));
                acctLogApply.setApplyType(AcctOpenProcessEnum.IMAGE_COLLECT.getCode());
                acctLogApplyService.insert(acctLogApply);

            } else {
                // 再次提交，先伪删除上次申请记录，再新增本次申请记录
                AcctLogApply newAcctLogApply = new AcctLogApply();
                BeanUtils.copyProperties(imageFileCollectReq, newAcctLogApply);
                newAcctLogApply.setApplyData(JSONUtil.toJsonStr(imageFileCollectReq));
                newAcctLogApply.setApplyType(AcctOpenProcessEnum.IMAGE_COLLECT.getCode());
                acctLogApplyService.againInsert(acctLogApply, newAcctLogApply);
                acctLogApply = newAcctLogApply;
            }

            // 组装影印件上送参数
            PhotoCopyCollectDto photoCopyCollectDto = buildReqParam(imageFileCollectReq, acctLogApply);
            log.info("发送影印件采集请求至通道前置，参数：{}", JSONUtil.toJsonStr(photoCopyCollectDto));

            // 调用前置通道接口
            R result = executeSendRequest(photoCopyCollectDto);
            log.info("发送影印件采集请求至通道前置，回执：{}", JSONUtil.toJsonStr(result));

            // 处理回执结果，封装应答
            return buildResponse(result, acctLogApply);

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
        if(result.getCode() != CommonConstants.SUCCESS){
            acctLogApply.setApplyStatus("F");
            imageFileCollectResp.setResult("F");
            imageFileCollectResp.setResultMsg(result.getMsg());
        } else {
            // 解析通道前置回执明细数据
            PhotoCopyCollectResDto photoCopyCollectResDto = ConvertUtils.convertData(result.getData(), PhotoCopyCollectResDto.class);
            if(StringUtils.equals(photoCopyCollectResDto.getStatus(), "20")){
                // 更新开户流程 -> 影印件上传状态、返回交易流水
                acctLogApply.setApplyStatus("S");
                acctLogApply.setGalleryBackId(photoCopyCollectResDto.getTxSN());
                imageFileCollectResp.setResult("S");
                imageFileCollectResp.setImagefileTxSn(photoCopyCollectResDto.getTxSN());
            } else {
                acctLogApply.setApplyStatus("F");
                imageFileCollectResp.setResult("F");
                imageFileCollectResp.setResultMsg(photoCopyCollectResDto.getResponseMessage());
            }
//            acctLogApply.setGalleryBackId(photoCopyCollectResDto.getTxSN());
        }
        acctLogApply.setGalleryBackData(JSONUtil.toJsonStr(result));
        acctLogApplyService.update(acctLogApply);
        return R.ok(imageFileCollectResp);
    }

    /**
     * 发送影印件采集请求到前置通道
     * @param photoCopyCollectDto
     * @return
     */
    private R executeSendRequest(PhotoCopyCollectDto photoCopyCollectDto) {
        try {
            R result = cpcnServiceFeign.photoCopyCollect(photoCopyCollectDto);
            return result;
        } catch (Exception e) {
            log.error("影印件采集上送前置通道，发送请求失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 组装影印件上送参数
     * @param reqDto
     * @param acctLogApply
     * @return
     */
    private PhotoCopyCollectDto buildReqParam(ImageFileCollectReqDto reqDto, AcctLogApply acctLogApply) {
        try {
            PhotoCopyCollectDto photoCopyCollectDto = new PhotoCopyCollectDto();
            // 判断是否补发证件照，默认全部补发
            if(StringUtils.equals(reqDto.getIsRetry(), "00")){
                AcctInfoMain acctInfoMain = acctInfoMainService.getOne(
                        Wrappers.<AcctInfoMain>query().lambda()
                                .eq(AcctInfoMain::getBlngSrcTp, reqDto.getBlngSrcTp())
                                .eq(AcctInfoMain::getBlngSrcId, reqDto.getBlngSrcId())
                                .eq(AcctInfoMain::getGalleryId, reqDto.getGalleryId()));
                if(null!=acctInfoMain && StringUtils.isNotEmpty(acctInfoMain.getOutUserId())){
                    photoCopyCollectDto.setUserID(acctInfoMain.getOutUserId());
                    // 11-壹企付-实名用户补充影印件
                    photoCopyCollectDto.setBusinessType("11");
                }
            } else {
                // 10-壹企付-开户上传身份影印图片（默认）
                photoCopyCollectDto.setBusinessType("10");
            }
            // 交易流水号
            photoCopyCollectDto.setTxSN(sequence.nextNo());
            // 影印件采集存放集合
            ArrayList<ImageInfo> imageInfos = new ArrayList<>();
            if(StringUtils.equals("00", reqDto.getAcctType())){
                // 企业用户
                photoCopyCollectDto.setUserType("12");
                // 统一社会信用代码证件照
                ImageInfo businessLicenseCopy = new ImageInfo();
                businessLicenseCopy.setImageType("20");
                businessLicenseCopy.setImageContent(loadImageFile(reqDto.getBusinessInfo().getCopy()));
                imageInfos.add(businessLicenseCopy);
                // 基本开户证明
                ImageInfo openProveImageFileCopy = new ImageInfo();
                openProveImageFileCopy.setImageType("21");
                openProveImageFileCopy.setImageContent(loadImageFile(reqDto.getOpenProveImageFileCopy()));
                imageInfos.add(openProveImageFileCopy);

                String legalPersonFrontImageType = null;
                String legalPersonReverseImageType = null;
                switch (reqDto.getLegalPersonInfo().getType()){
                    // 身份证
                    case "0":
                        legalPersonFrontImageType = "10";
                        legalPersonReverseImageType = "11";
                        break;
                    //  外国护照
                    case "2":
                        legalPersonFrontImageType = "60";
                        legalPersonReverseImageType = "61";
                        break;
                    //  港澳居民来往内地通行证
                    case "5":
                        legalPersonFrontImageType = "50";
                        legalPersonReverseImageType = "51";
                        break;
                    //  台湾居民来往大陆通行证
                    case "6":
                        legalPersonFrontImageType = "55";
                        legalPersonReverseImageType = "56";
                        break;
                    default:
                        legalPersonFrontImageType = "10";
                        legalPersonReverseImageType = "11";
                        break;
                }
                // 法人证件照人像面
                ImageInfo legalPersonIdCardCopy = new ImageInfo();
                legalPersonIdCardCopy.setImageType(legalPersonFrontImageType);
                legalPersonIdCardCopy.setImageContent(loadImageFile(reqDto.getLegalPersonInfo().getCopy()));
                imageInfos.add(legalPersonIdCardCopy);
                // 法人证件照国徽面
                ImageInfo legalPersonIdCardNational = new ImageInfo();
                legalPersonIdCardNational.setImageType(legalPersonReverseImageType);
                legalPersonIdCardNational.setImageContent(loadImageFile(reqDto.getLegalPersonInfo().getNational()));
                imageInfos.add(legalPersonIdCardNational);

                // 法人为港澳台证件，需要上送经办人证件照正反面
                if(reqDto.getConsigneePersonInfo() != null){
                    // 经办人证件照人像面
                    ImageInfo consigneePersonInfoCopy = new ImageInfo();
                    consigneePersonInfoCopy.setImageType("13");
                    consigneePersonInfoCopy.setImageContent(loadImageFile(reqDto.getConsigneePersonInfo().getCopy()));
                    imageInfos.add(consigneePersonInfoCopy);
                    // 经办人证件照国徽面
                    ImageInfo consigneePersonInfoNational = new ImageInfo();
                    consigneePersonInfoNational.setImageType("14");
                    consigneePersonInfoNational.setImageContent(loadImageFile(reqDto.getConsigneePersonInfo().getNational()));
                    imageInfos.add(consigneePersonInfoNational);
                }
                photoCopyCollectDto.setImageInfoList(imageInfos);

            } else if(StringUtils.equals("01", reqDto.getAcctType())){
                // 个体工商户
                photoCopyCollectDto.setUserType("13");
                // 工商证件照
                ImageInfo businessLicenseCopy = new ImageInfo();
                businessLicenseCopy.setImageType("30");
                businessLicenseCopy.setImageContent(loadImageFile(reqDto.getRetailerInfo().getCopy()));
                imageInfos.add(businessLicenseCopy);

                // 身份证人像面
                ImageInfo legalPersonIdCardCopy = new ImageInfo();
                legalPersonIdCardCopy.setImageType("10");
                legalPersonIdCardCopy.setImageContent(loadImageFile(reqDto.getOperatorInfo().getCopy()));
                imageInfos.add(legalPersonIdCardCopy);
                // 身份证国徽面
                ImageInfo legalPersonIdCardNational = new ImageInfo();
                legalPersonIdCardNational.setImageType("11");
                legalPersonIdCardNational.setImageContent(loadImageFile(reqDto.getOperatorInfo().getNational()));
                imageInfos.add(legalPersonIdCardNational);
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
