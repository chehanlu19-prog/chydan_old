package com.sunyard.woopay.service.core.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.admin.api.entity.SysFile;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.OrganStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.StaticCodeStatus;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.oss.OssProperties;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.service.core.dto.req.StatCodeDownloadReqDto;
import com.sunyard.woopay.service.core.dto.req.StatCodeSaveDto;
import com.sunyard.woopay.service.core.dto.resp.StaticCodeFlagRespDto;
import com.sunyard.woopay.service.core.service.CoreCodeBindInfoService;
import com.sunyard.woopay.service.core.service.CoreOrganInfoService;
import com.sunyard.woopay.service.core.service.CoreStoreInfoService;
import com.sunyard.woopay.service.core.utils.ZipUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import static com.sunyard.woopay.common.core.util.StringUtils.isNotEmpty;
import static com.sunyard.woopay.service.core.utils.PersonQrcodeGeneUtils.generateQrCode;
import static com.sunyard.woopay.service.core.utils.PersonQrcodeGeneUtils.generateStaticCode;

@Service
@Slf4j
public class CoreCodeInfoManager {

//	@Value("${staticCode.url}")
	private String staticCodeUrl;

//	@Value("${staticCode.tempDir}")
	private String staticCodeTempDir;

	@Autowired
	private OssService ossService;

	@Autowired
	private OssProperties ossProperties;

	@Autowired
	private CoreOrganInfoService coreOrganInfoService;

	@Autowired
	private CoreStoreInfoService coreStoreInfoService;

	@Autowired
	private CoreCodeBindInfoService coreCodeBindInfoService;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;


	public R<String> saveStatCodeInfo(StatCodeSaveDto statCodeSaveDto) {
		WoopayUser woopayUser = SecurityUtils.getUser();

		CoreOrganInfo coreOrganInfoQueryDto = new CoreOrganInfo();
		coreOrganInfoQueryDto.setOrganId(statCodeSaveDto.getOrganId());
		coreOrganInfoQueryDto.setType("M");
		CoreOrganInfo coreOrganInfo = coreOrganInfoService.queryOrgInfo(coreOrganInfoQueryDto);

		if (coreOrganInfo == null) {
			R.failed("机构信息不存在！");
		}
		if (OrganStatusEnum.NORMAL.getStatus().equals(coreOrganInfo.getStatus())) {
			R.failed("非正常机构状态！");
		}

		List<CoreStoreInfo> storeList = new LinkedList<>();
		if (isNotEmpty(statCodeSaveDto.getStoreId())) {
			// 单个门店生成
			QueryWrapper<CoreStoreInfo> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("store_id", statCodeSaveDto.getStoreId());
			CoreStoreInfo coreStoreInfo = coreStoreInfoService.getBaseMapper().selectOne(queryWrapper);
			storeList.add(coreStoreInfo);
		} else {
			// 批量生成
			storeList = coreStoreInfoService.queryStoreInfoListByOrganId(statCodeSaveDto.getOrganId());
		}

		// 获取背景图片(云霖提供) TODO
		String bgPic = "F:\\codeImage\\bgImg.jpg";
		// 跳转地址
		staticCodeUrl = "https://open.weixin.qq.com/sns/getexpappinfo?appid=wxd6c1b326a0ad386d&path=pages%2Fhome%2Fhome.html#wechat-redirect";
		staticCodeTempDir = "F:\\codeImageTmp";

		for (CoreStoreInfo coreStoreInfo : storeList) {
			// 1.新增数据记录到静态码数据表
			String codeId = sequence.nextNo();
			CoreCodeInfo coreCodeInfo = new CoreCodeInfo();
			coreCodeInfo.setCodeId(codeId);
			coreCodeInfo.setStatus(StaticCodeStatus.OPEN.getCode());
			coreCodeInfo.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());
			coreOrganInfoService.saveInfo(coreOrganInfo);

			// 2.静态码绑定门店
			CoreCodeBindInfo coreCodeBindInfo = new CoreCodeBindInfo();
			coreCodeBindInfo.setCodeId(codeId);
			coreCodeBindInfo.setStoreId(coreStoreInfo.getStoreId());
			coreCodeBindInfo.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());
			LocalDateTime localDateTime = LocalDateTime.now();
			coreCodeBindInfoService.getBaseMapper().insert(coreCodeBindInfo);

			// 3.静态码图片上传文件服务器
			BufferedImage qrCode = generateQrCode(staticCodeUrl, 300, 300, 0);
			String staticFileName = coreStoreInfo.getStoreName() + localDateTime.format
					(DateTimeFormatter.ofPattern(DateUtils.STYLE_YYYYMMDDHHMMSS_24))+".jpg";
			String staticCodeTempFilePath = staticCodeTempDir+ File.separator+staticFileName;

			generateStaticCode(qrCode, bgPic, coreStoreInfo.getStoreName(), staticCodeTempFilePath);
			File file = new File(staticCodeTempFilePath);
			boolean upload = ossService.upload(staticFileName, file);
			// 4.文件上传后落库
//			CoreBizFile coreBizFile=new CoreBizFile();
			String fileId=sequence.nextNo();
//			coreBizFile.setId(fileId);
//			coreBizFile.setBucketName(ossProperties.getBucketName());
//			coreBizFile.setBizDate(DateUtils.getDate());
//			coreBizFile.setBizFile(staticFileName);
//			coreBizFile.setBizType("02");
//			coreBizFile.setDeletedFlag("0");
//			coreBizFile.setStatus("0");
//			coreBizFile.setTotalCnt("1");
//			coreBizFile.setOrganId(woopayUser.getOrganId());
//			coreBizFile.setCreatedTime(LocalDateTime.now());
//			coreBizFile.setUpdatedTime(LocalDateTime.now());
//			log.info("导入文件记录做入库：【{}】", JSONUtil.toJsonStr(coreBizFile));

			SysFile sysFile = new SysFile();
			sysFile.setId(Long.getLong(fileId));
			sysFile.setFileName(staticFileName);
			sysFile.setBucketName(ossProperties.getBucketName());
			sysFile.setOriginal(staticFileName);
			sysFile.setType("png");
			sysFile.setFileSize(file.length());
			sysFile.setCreateUser(woopayUser.getUsername());
			sysFile.setCreateTime(LocalDateTime.now());
			sysFile.setDelFlag(Integer.valueOf(DeletedFlagEnum.DEFAULT.getCode()));

			// 5.更新门店二维码生成状态
			coreStoreInfoService.getBaseMapper().updateById(coreStoreInfo);
		}

		return R.ok();
	}

	public void downloadStaticCode(StatCodeDownloadReqDto statCodeDownloadReqDto,
								   HttpServletResponse response) {
		WoopayUser user = SecurityUtils.getUser();
		InputStream fis = null;
		String tempPath = "F:\\codeImageConcurrent1";
		// 1.生成ZIP文件
		String zipFileName = generateStaticZipCodeFile(user.getOrganId(),
				statCodeDownloadReqDto.getStoreId(), tempPath);
		File file = new File(zipFileName);
		// 2.返回压缩包流文件
		try {
			fis = new BufferedInputStream(new FileInputStream(file));
			byte[] buffer = new byte[fis.available()];
			fis.read(buffer);

			response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(file.getName(), "UTF-8"));
			response.setHeader("Content-Length", "" + file.length());
			response.setContentType("application/octet-stream");
			response.setHeader("Access-Control-Allow-Origin", "*");

			OutputStream oStream = new BufferedOutputStream(response.getOutputStream());
			oStream.write(buffer);
			oStream.flush();
			oStream.close();

			fis.close();

			boolean delete = file.delete();
			log.info("删除文件-------" + file.getName() + delete);
			return;
		} catch (FileNotFoundException e) {
			e.printStackTrace();
			R.failed();
		} catch (IOException e) {
			e.printStackTrace();
			R.failed();
		} finally {
			if (fis != null) {
				try {
					fis.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
	}

	/**
	 * 生成ZIP压缩文件
	 * @param organId 机构号
	 * @param storeId 门店号
	 * @param temFolder 临时保存文件夹
	 */
	public String generateStaticZipCodeFile(String organId, String storeId,String temFolder) {
		// 1.从文件服务器下载所有需要的文件到临时目录
		ArrayList<String> filesList = new ArrayList<>();
		filesList.add("苹方.png");
		filesList.add("飞跃(长沙悦方店)20220113140059.png");


		ArrayList<File> temFileList = new ArrayList<>();
		String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
		String zipFileName = temFolder + File.separator + timeStr + organId + ".zip";
		for (int i = 0; i < filesList.size(); i++) {
			File tempFile = ossService.download(filesList.get(i), temFolder);
			temFileList.add(tempFile);
		}

		// 2.打包zip文件
		try {
			zipFileName = "F:\\codeImageConcurrent1\\是否中文乱码的Ha.zip";
			ZipUtils.genZip(temFileList, zipFileName);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return zipFileName;
	}

	/**
	 * 查询是否所有门店已生成静态二维码
	 *
	 * @param woopayUser
	 * @return
	 */
	public R<StaticCodeFlagRespDto> allStoreStaticCodeGeneQuery(WoopayUser woopayUser) {
		QueryWrapper<CoreStoreInfo> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("organId", woopayUser.getOrganId());
		Integer countStore = coreStoreInfoService.getBaseMapper().selectCount(queryWrapper);

		// 门店二维码生成标记
		// queryWrapper.eq();
		Integer alreadyGenerate = coreStoreInfoService.getBaseMapper().selectCount(queryWrapper);

		int didNotGenerate = countStore - alreadyGenerate;

		StaticCodeFlagRespDto resp = new StaticCodeFlagRespDto();
		if (didNotGenerate == 0) {
			resp.setFlag(String.valueOf(true));
			return R.ok(resp);
		}
		resp.setFlag(String.valueOf(false));
		resp.setNum(didNotGenerate);
		return R.failed(resp);
	}
}
