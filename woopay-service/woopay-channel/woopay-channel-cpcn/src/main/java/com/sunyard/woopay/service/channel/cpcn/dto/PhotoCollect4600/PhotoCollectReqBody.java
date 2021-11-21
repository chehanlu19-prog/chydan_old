package com.sunyard.woopay.service.channel.cpcn.dto.PhotoCollect4600;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

import java.util.ArrayList;

/**
 * @ClassName PhotoCollectBody
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.PhotoCopyCollect4600
 * @Description: 影印件采集请求参数实体
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/21 10:09
 * @Version: V1.0
 */
@Data
public class PhotoCollectReqBody {

    /**
     * 机构编号
     */
    @XStreamAlias("InstitutionID")
    private String institutionID;

    /**
     * 交易流水号
     * 格式：只能为数字字母 开头和结尾, 中间可以包含 -,
     * 流水号前 17 位必须是时间戳（ yyyyMMddHHmmssSSS，数字）
     * 调用GUIDGenerator 类的 genGUID 方法生成流水号
     */
    @XStreamAlias("TxSN")
    private String txSN;

    /**
     * 业务类型：
     * 10-壹企付-开户上传身份影印图片（默认）
     * 11-壹企付-实名用户补充影印件
     * 20-薪享付-签约上传身份影印图片
     * 30-信用支付-准入授权影像件
     * 40-信用支付-用信申请凭证
     */
    @XStreamAlias("BusinessType")
    private String businessType;

    /**
     * 用户类型：
     * 11=个人
     * 12=企业
     * 13=个体户
     */
    @XStreamAlias("UserType")
    private String userType;

    /**
     * 用户 ID，实名用户补充影印件时，必填；仅支持实名用户补充影印件
     */
    @XStreamAlias("UserID")
    private String userID;

    /**
     * 影印件明细，出现次数大于等于 1 次，单次最多上送 6 条明细
     * 建议：一次性将所有的用信凭证上传，用信阶段会将所有用信
     * 凭证上送银行,当为 40-用信申请凭证时，没有次数限制。
     */
    @XStreamAlias("ImageInfo")
    private ArrayList<ImageInfo> imageInfoList;

}
