package com.sunyard.woopay.service.merchant.manager.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.service.account.dto.provide.upload.UploadImgProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.upload.UploadImgProvideRespDto;
import com.sunyard.woopay.service.merchant.manager.service.CommonApplyService;
import com.unionpay.upyzt.model.Media;
import com.unionpay.upyzt.resp.MediaResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

@Slf4j
@Service
public class CommonApplyServiceImpl implements CommonApplyService {
	@Override
	public ResponseDto<UploadImgProvideRespDto> mediaImages(UploadImgProvideReqDto bizReqDto) {
		log.info(" 图片上传请求体【{}】", JSONObject.toJSON(bizReqDto.getFileName()));
		File tempfile = null;
		try {
			// 创建临时文件
			tempfile = dealImgFile(bizReqDto);

			// 上传图片文件
			MediaResp mediaResp = Media.uploadImage(tempfile);
			log.info("上传图片响应体【{}】",JSONObject.toJSON(mediaResp));
			// 清除缓存
			return buildRespParams(bizReqDto, mediaResp);
		} catch (Exception e) {
			log.error("调用云直通- 图片上传接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);

		} finally {
			if (tempfile != null) {
				tempfile.deleteOnExit();
			}
		}
	}

	/**
	 * 创建临时文件，用于转换接收到的byte[]数据
	 * @param bizReqDto
	 * @return
	 */
	private File dealImgFile(UploadImgProvideReqDto bizReqDto){
		File tempfile = null;
		FileOutputStream fos = null;
		try {
			// 截取文件名后缀
			String[] strArray = bizReqDto.getFileName().split("\\.");

			// 创建临时文件
			tempfile = File.createTempFile(bizReqDto.getFileName(), "." + strArray[strArray.length -1]);
			// 存在就删除
			tempfile.deleteOnExit();

			fos = new FileOutputStream(tempfile);
			fos.write(bizReqDto.getFileData());
			fos.close();
		}catch (Exception e){
			log.error("图片文件处理失败：", e);
			throw new RuntimeException("图片文件处理失败");
		}finally {
			if (fos != null ) {
				try {
					fos.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
		return tempfile;
	}

	/**
	 * 封装应答信息
	 * @param bizReqDto
	 * @param mediaResp
	 * @return
	 */
	private ResponseDto buildRespParams(UploadImgProvideReqDto bizReqDto, MediaResp mediaResp){
		UploadImgProvideRespDto provideRespDto = new UploadImgProvideRespDto();
		provideRespDto.setMediaId(mediaResp.getMediaId());
		return ResponseDto.successResp(provideRespDto);
	}
}
