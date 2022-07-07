package com.sunyard.woopay.credit.manager;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.dto.req.MchApplicationsReqDto;
import com.sunyard.woopay.credit.dto.req.UploadFilesReqDto;
import com.sunyard.woopay.credit.dto.resp.UploadFilesRespDto;
import com.sunyard.woopay.credit.exception.IntoException;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import com.sunyard.woopay.service.core.entity.SysFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Base64;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/11/12
 */
@Slf4j
@Service
@AllArgsConstructor
public class IntoManager {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;
    @Autowired(required = false)
    private AccountServiceFeign accountServiceFeign;
    @Autowired(required = false)
    private MessageNotifyFeign messageNotifyFeign;
    @Autowired(required = false)
    private CoreFeign coreFeign;

    /**
     * 上传文件
     *
     * @param req
     * @return
     */
    public R uploadFiles(UploadFilesReqDto req) {
//		String bucketName = "intoImage"; //上传文件桶名称

        try {
            String fileString = req.getFileString();
            byte[] fileDate = Base64.getDecoder().decode(fileString);
            Integer no = req.getFileName().lastIndexOf(".");
            if (req.getFileName().lastIndexOf(".") < 0) {
                IntoException.noLegal("fileName", req.getFileName());
            }
            String fileTyle = req.getFileName().substring(no);
            InputStream inputStream = new ByteArrayInputStream(fileDate);

            String fileId = sequence.nextNo();
//			Boolean status =  ossService.upload(fileId+fileTyle,inputStream);
            Boolean status = false;

            if (status) {
                SysFile sysFile = new SysFile();
                sysFile.setId(fileId);
                sysFile.setFileName(fileId + fileTyle);
//				sysFile.setBucketName(ossService.getDefaultBucket());
                sysFile.setOriginal(req.getFileName());
                sysFile.setType(fileTyle);
                sysFile.setFileSize(new Integer(fileDate.length).longValue());
                sysFile.setCreateUser(req.getCreatedUserId());
                sysFile.setCreateTime(LocalDateTime.now());
                sysFile.setUpdateUser("");
                sysFile.setUpdateTime(LocalDateTime.now());
                sysFile.setDelFlag("0");

                log.info("coreFeign.filerecordSave请求参数:{}", JSON.toJSON(sysFile));
                Object rest = coreFeign.filerecordSave(sysFile);
                log.info("coreFeign.filerecordSave响应参数:{}", JSON.toJSON(rest));
                UploadFilesRespDto uploadFilesRes = new UploadFilesRespDto(fileId);
                return R.ok(uploadFilesRes);
            } else {
                return R.failed(RespCode.FAIL.value(), "上传图片失败");
            }
        } catch (Exception e) {
            log.error("上传文件接口，发送请求失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 二级商户进件
     */
    public R mchApplications(MchApplicationsReqDto req) {
        try {
            String applyId = sequence.nextNo();
            // 同步发起商户进件
            return null;
        } catch (Exception e) {
            log.error("二级商户进件，发送请求失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }


}
