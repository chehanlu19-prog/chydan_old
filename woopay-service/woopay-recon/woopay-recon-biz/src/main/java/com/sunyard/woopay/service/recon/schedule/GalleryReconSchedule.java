package com.sunyard.woopay.service.recon.schedule;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.channel.dto.request.StatementDownloadDto;
import com.sunyard.woopay.service.channel.dto.response.StatementDownloadResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * User: li.xiang
 * Date:2022/2/28 16:59
 * Description:通道对账服务
 */
@Slf4j
@Service
public class GalleryReconSchedule {

	@Autowired
	private CpcnServiceFeign cpcnServiceFeign;
	/**
	 * 通道对账任务
	 */
	public void galleryReconTask(){
		/**
		 * 1 查询对账总流程控制表
		 * 2 查询对账任务表
		 *
		 *
		 */

	}

	/**
	 * 下载中金对账文件
	 */
	public void downloadGalleryRecFile(){


		//调中金接口，下载通道对账文件 对账单下载
		StatementDownloadDto downloadDto = new StatementDownloadDto();
		downloadDto.setBillDate("2022-03-02");
		R<StatementDownloadResDto> result = cpcnServiceFeign.statementDownload(downloadDto);
		if(!result.isSuccess()){
			log.info("下载对账文件失败");
		}
		if(!"10".equals(result.getData().getStatus())){
			log.info("下载对账文件失败");
		}
		String fileContent = result.getData().getBillContent();


	}

	/**
	 * 通道数据解析入库
	 */
	public void galleryDataRecord(){

	}

	/**
	 * 通道数据比对
	 */
	public void dataCompare(){

	}


}
