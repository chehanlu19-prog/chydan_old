package com.sunyard.woopay.service.core.manager;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.oss.OssProperties;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.data.po.StaticCodeFilePathQueryDto;
import com.sunyard.woopay.data.po.StoreStaticCodeDto;
import com.sunyard.woopay.service.core.dto.req.ReGeneStaticCodeReqDto;
import com.sunyard.woopay.service.core.dto.req.StatCodeDownloadReqDto;
import com.sunyard.woopay.service.core.dto.req.StatCodeSaveDto;
import com.sunyard.woopay.service.core.dto.resp.StaticCodeFlagRespDto;
import com.sunyard.woopay.service.core.service.*;
import com.sunyard.woopay.service.core.utils.ZipUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URL;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static com.sunyard.woopay.common.core.util.StringUtils.isNotEmpty;
import static com.sunyard.woopay.service.core.utils.PersonQrcodeGeneUtils.generateQrCode;
import static com.sunyard.woopay.service.core.utils.PersonQrcodeGeneUtils.generateStaticCode;

@Service
@Slf4j
public class CoreCodeInfoManager {

	/**
	 * 静态二维码链接
	 */
	@Value("${staticCode.url}")
	private String staticCodeUrl;

	/**
	 * 静态二维码本地服务器临时存放目录
	 */
	@Value("${staticCode.tempDir}")
	private String staticCodeTempDir;

	/**
	 * 云霖背景图片下载地址
	 */
	@Value("${staticCode.yunlinBpUrl}")
	private String yunlinBpUrl;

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
	private CoreCodeInfoService coreCodeInfoService;

	@Autowired
	private SysFileService sysFileService;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Transactional
	public R<String> saveStatCodeInfo(WoopayUser woopayUser, StatCodeSaveDto statCodeSaveDto) {

		if (Objects.isNull(woopayUser) || Objects.isNull(woopayUser.getOrganId())) {
			R.failed("登录信息异常，请重新登录");
		}
		log.info("静态码生成，机构号{}，请求参数{}", woopayUser.getOrganId(), JSONUtil.toJsonStr(statCodeSaveDto));

		QueryWrapper<CoreOrganInfo> organQueryWrapper = new QueryWrapper<>();
		organQueryWrapper.eq("organ_id", woopayUser.getOrganId());
		organQueryWrapper.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
		CoreOrganInfo coreOrganInfo = coreOrganInfoService.getBaseMapper().selectOne(organQueryWrapper);
		if (coreOrganInfo == null) {
			R.failed("机构信息不存在！");
		}

		if (OrganStatusEnum.NORMAL.getStatus().equals(coreOrganInfo.getStatus())) {
			R.failed("非启用状态机构不允许生成静态码！");
		}

		// 判断批量生成还是单个生成
		List<CoreStoreInfo> storeList = new LinkedList<>();
		if (isNotEmpty(statCodeSaveDto.getStoreId())) {
			// 单个门店生成
			QueryWrapper<CoreStoreInfo> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("store_id", statCodeSaveDto.getStoreId());
			queryWrapper.eq("organ_id",woopayUser.getOrganId());
			queryWrapper.eq("static_code_flag", StaticCodeFlagEnum.NOT_GENERATE.getFlag());
			queryWrapper.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
			CoreStoreInfo coreStoreInfo = coreStoreInfoService.getBaseMapper().selectOne(queryWrapper);
			storeList.add(coreStoreInfo);
			if (storeList.size() == 0) {
				return R.failed("该门店二维码已生成过，无需再生成");
			}
		} else {
			// 批量生成
			QueryWrapper<CoreStoreInfo> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("organ_id",woopayUser.getOrganId());
			queryWrapper.eq("static_code_flag", StaticCodeFlagEnum.NOT_GENERATE.getFlag());
			queryWrapper.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
			storeList = coreStoreInfoService.getBaseMapper().selectList(queryWrapper);
			if (storeList.size() == 0) {
				return R.failed("所有门店二维码已生成过，无需再生成");
			}
		}

		// 获取背景图片(云霖提供)
		String downloadBackPicUrl = yunlinBpUrl + "?accountBookId=" + woopayUser.getOrganId();
		log.info("从云霖获取商户：{}背景图片链接地址：{}", woopayUser.getOrganId(), downloadBackPicUrl);
		HttpRequest httpRequest = HttpUtil.createGet(downloadBackPicUrl);
		HttpResponse httpResponse = httpRequest.execute();
		if (Objects.isNull(httpResponse)) {
			return R.failed("获取商户静态码背景图片异常 1");
		}
		String body = httpResponse.body();
		if (StringUtils.isEmpty(body)) {
			return R.failed("获取商户静态码背景图片异常 2");
		}
		JSONObject jsonObject = JSONUtil.parseObj(body);
		String yunlinBgPicPath = jsonObject.getStr("data");
		log.info("商户：{} 获取到静态码背景图片下载地址 {}", woopayUser.getOrganId(), yunlinBgPicPath);

		String bgPicName = woopayUser.getOrganId() + LocalDateTime.now().format(DateTimeFormatter.ofPattern(DateUtils.STYLE_YYYYMMDDHHMMSS_24)) + ".png";
		String temBgPicSavePath = staticCodeTempDir + bgPicName;
		InputStream inputStream = null;
		BufferedOutputStream outputStream = null;
		try {
			URL bpPicUrl = new URL(yunlinBgPicPath);
			inputStream = bpPicUrl.openStream();
			outputStream = new BufferedOutputStream(new FileOutputStream(temBgPicSavePath));

			byte[] buffer = new byte[1024];
			int read = inputStream.read(buffer);
			while (read != -1) {
				outputStream.write(buffer, 0, read);
				read = inputStream.read(buffer);
			}
			outputStream.flush();
		} catch (IOException e) {
			e.printStackTrace();
			return R.failed("生成静态码异常-商户背景图片下载异常");
		}finally {
			if (outputStream != null) {
				try {
					outputStream.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
			if (inputStream != null) {
				try {
					inputStream.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}

		for (CoreStoreInfo coreStoreInfo : storeList) {
			try {
				generateStaticCodePicAndSave(woopayUser, temBgPicSavePath, coreStoreInfo);
			} catch (Exception e) {
				e.printStackTrace();
				log.info("商户：{}下的门店：{}生成静态码异常", woopayUser.getOrganId(), coreStoreInfo.getOrganId());
			}
		}

		// 删除临时文件
		File temBgPicSaveFile = new File(temBgPicSavePath);
		boolean delete = temBgPicSaveFile.delete();
		log.info("删除临时商户静态码背景图片 {}", delete);
		log.info("静态码生成成功，机构号{}", woopayUser.getOrganId());
		return R.ok();
	}

	@Transactional(rollbackFor = Exception.class)
	public void generateStaticCodePicAndSave(WoopayUser woopayUser, String temBgPicSavePath, CoreStoreInfo coreStoreInfo){

		// 1.新增数据记录到静态码数据表
		String codeId = sequence.nextNo();
		CoreCodeInfo coreCodeInfo = new CoreCodeInfo();
		// 静态码主键ID
		String staticCodePrimaryId = sequence.nextNo();
		coreCodeInfo.setId(staticCodePrimaryId);
		coreCodeInfo.setCodeId(codeId);

		coreCodeInfo.setStatus(StaticCodeStatus.OPEN.getCode());
		coreCodeInfo.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());
		coreCodeInfo.setCreatedTime(LocalDateTime.now());
		coreCodeInfo.setUpdatedTime(LocalDateTime.now());
		coreCodeInfoService.saveStaticCodeInfo(coreCodeInfo);

		// 2.静态码绑定门店
		CoreCodeBindInfo coreCodeBindInfo = new CoreCodeBindInfo();
		coreCodeBindInfo.setCodeId(staticCodePrimaryId);
		coreCodeBindInfo.setStoreId(coreStoreInfo.getId());
		coreCodeBindInfo.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());
		LocalDateTime localDateTime = LocalDateTime.now();
		coreCodeBindInfo.setCreatedTime(localDateTime);
		coreCodeBindInfo.setUpdatedTime(localDateTime);
		coreCodeBindInfoService.getBaseMapper().insert(coreCodeBindInfo);

		// 3.静态码图片上传文件服务器
		staticCodeUrl = staticCodeUrl + "&code=" + codeId;
		// 3.1 生成二维码
		BufferedImage qrCode = generateQrCode(staticCodeUrl, 300, 300, 0);
		String staticFileName = coreStoreInfo.getStoreName() + LocalDateTime.now().format
				(DateTimeFormatter.ofPattern(DateUtils.STYLE_YYYYMMDDHHMMSS_24)) + ".png";
		String staticCodeTempFilePath = staticCodeTempDir + File.separator + staticFileName;

		// 3.2 背景图片嵌入二维码
		generateStaticCode(qrCode, temBgPicSavePath, coreStoreInfo.getStoreName(), staticCodeTempFilePath);
		File tempFile = new File(staticCodeTempFilePath);
		boolean upload = ossService.upload(staticFileName, tempFile);
		if (!upload) {
			log.info("上传文件服务器失败！文件名: {}", staticFileName);
		} else {
			log.info("上传文件服务器成功！文件名：{}", staticFileName);
		}
		tempFile.delete();
		// 4.文件上传后落库
		SysFile sysFile = new SysFile();
		sysFile.setId(Long.valueOf(staticCodePrimaryId));
		sysFile.setFileName(staticFileName);
		sysFile.setBucketName(ossProperties.getBucketName());
		sysFile.setOriginal(staticFileName);
		sysFile.setType("png");
		sysFile.setFileSize(tempFile.length());
		sysFile.setCreateUser(woopayUser.getUsername());
		sysFile.setCreateTime(LocalDateTime.now());
		sysFile.setDelFlag(Integer.valueOf(DeletedFlagEnum.DEFAULT.getCode()));
		sysFileService.getBaseMapper().insert(sysFile);

		// 5.更新二维码信息，加入二维码链接和文件名
		coreCodeInfo.setCodeImg(staticFileName);
		coreCodeInfo.setCodeLink(staticFileName);
		coreCodeInfoService.updateById(coreCodeInfo);

		// 6.更新门店二维码生成状态
		coreStoreInfo.setStaticCodeFlag(StaticCodeFlagEnum.GENERATED.getFlag());
		coreStoreInfoService.getBaseMapper().updateById(coreStoreInfo);
	}

	public void downloadStaticCode(WoopayUser woopayUser, StatCodeDownloadReqDto statCodeDownloadReqDto,
								   HttpServletResponse response) {
		String storeId = null;
		if (statCodeDownloadReqDto != null) {
			storeId = statCodeDownloadReqDto.getStoreId();
		}

		log.info("商户{}下载静态二维码请求参数: {}", woopayUser.getOrganId(), isNotEmpty(storeId) ? storeId : " ");

		List<StoreStaticCodeDto> coreCodeInfoList = coreCodeInfoService.queryAllStaticCodeInfoByCondition(woopayUser.getOrganId(), storeId);
		InputStream fis = null;
		// 1.生成ZIP文件
		String zipFileName = generateStaticZipCodeFile(coreCodeInfoList, woopayUser.getOrganName(), staticCodeTempDir);
		File file = new File(zipFileName);
		// 2.返回压缩包流文件
		try {
			fis = new BufferedInputStream(new FileInputStream(file));
			byte[] buffer = new byte[fis.available()];
			fis.read(buffer);

			response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(file.getName(), "UTF-8"));
			response.setHeader("Content-Length", "" + file.length());
			response.setContentType("application/octet-stream");

			OutputStream oStream = new BufferedOutputStream(response.getOutputStream());
			oStream.write(buffer);
			oStream.flush();
			oStream.close();

			fis.close();

			boolean delete = file.delete();
			log.info("删除文件-------{},{}", file.getName(), delete);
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
	 *
	 * @param temFolder 临时保存文件夹
	 */
	public String generateStaticZipCodeFile(List<StoreStaticCodeDto> storeStaticCodeList, String organName, String temFolder) {
		// 1.从文件服务器下载所有需要的文件到临时目录
		String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DateUtils.STYLE_YYYYMMDDHHMMSS_24));
		String zipFileName = temFolder + File.separator + timeStr + organName + ".zip";

		ArrayList<File> temFileList = new ArrayList<>();
		for (StoreStaticCodeDto storeStaticCodeDto : storeStaticCodeList) {
			if (StringUtils.isNotEmpty(storeStaticCodeDto.getBucketName()) && StringUtils.isNotEmpty(storeStaticCodeDto.getFileName())) {
				File tempFile = ossService.download(storeStaticCodeDto.getFileName(), temFolder);
				ossService.download(storeStaticCodeDto.getBucketName(), storeStaticCodeDto.getFileName(), temFolder);
				temFileList.add(tempFile);
			}
		}

		// 2.打包zip文件
		try {
			ZipUtils.genZip(temFileList, zipFileName);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return zipFileName;
	}

	/**
	 * 查询是否所有门店已生成静态二维码
	 *
	 * @return
	 */
	public R<StaticCodeFlagRespDto> queryNotGenerateStaticCodeNum(WoopayUser woopayUser) {
		QueryWrapper<CoreStoreInfo> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("organ_id", woopayUser.getOrganId());
		queryWrapper.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
		Integer totalStore = coreStoreInfoService.getBaseMapper().selectCount(queryWrapper);

		// 门店二维码生成标记
		queryWrapper.eq("static_code_flag", "1");
		Integer alreadyGenerateNum = coreStoreInfoService.getBaseMapper().selectCount(queryWrapper);
		int notGenerateNum = totalStore - alreadyGenerateNum;

		StaticCodeFlagRespDto resp = new StaticCodeFlagRespDto();
		resp.setNotGenerateNum(notGenerateNum);
		resp.setFlag(String.valueOf(false));
		if (notGenerateNum == 0) {
			resp.setFlag(String.valueOf(true));
		}
		return R.ok(resp);
	}

	@Transactional
	public R reGenerateStatCodeInfo(WoopayUser woopayUser, ReGeneStaticCodeReqDto reqDto) {
		if (Objects.isNull(woopayUser) || Objects.isNull(woopayUser.getOrganId())) {
			R.failed("登录信息异常，请重新登录");
		}
		log.info("静态码生成，机构号{}，请求参数{}", woopayUser.getOrganId(), JSONUtil.toJsonStr(reqDto));

		QueryWrapper<CoreOrganInfo> organQueryWrapper = new QueryWrapper<>();
		organQueryWrapper.eq("organ_id", woopayUser.getOrganId());
		CoreOrganInfo coreOrganInfo = coreOrganInfoService.getBaseMapper().selectOne(organQueryWrapper);
		if (coreOrganInfo == null) {
			R.failed("机构信息不存在！");
		}

		if (OrganStatusEnum.NORMAL.getStatus().equals(coreOrganInfo.getStatus())) {
			R.failed("非启用状态机构不允许生成静态码！");
		}

		// 1. 生成新二维码图片并上传到文件服务器
		// 1.1 获取背景图片(云霖提供)
		String downloadBackPicUrl = yunlinBpUrl + "?accountBookId=" + woopayUser.getOrganId();
		log.info("从云霖获取商户：{}背景图片链接地址：{}", woopayUser.getOrganId(), downloadBackPicUrl);
		HttpRequest httpRequest = HttpUtil.createGet(downloadBackPicUrl);
		HttpResponse httpResponse = httpRequest.execute();
		if (Objects.isNull(httpResponse)) {
			return R.failed("获取商户静态码背景图片异常 1");
		}
		String body = httpResponse.body();
		if (StringUtils.isEmpty(body)) {
			return R.failed("获取商户静态码背景图片异常 2");
		}
		JSONObject jsonObject = JSONUtil.parseObj(body);
		String yunlinBgPicPath = jsonObject.getStr("data");
		log.info("商户：{} 获取到静态码背景图片下载地址 {}", woopayUser.getOrganId(), yunlinBgPicPath);

		String bgPicName = woopayUser.getOrganId() + LocalDateTime.now().format(DateTimeFormatter.ofPattern(DateUtils.STYLE_YYYYMMDDHHMMSS_24)) + ".png";
		String temBgPicSavePath = staticCodeTempDir + bgPicName;
		InputStream inputStream = null;
		BufferedOutputStream outputStream = null;
		try {
			URL bpPicUrl = new URL(yunlinBgPicPath);
			inputStream = bpPicUrl.openStream();
			outputStream = new BufferedOutputStream(new FileOutputStream(temBgPicSavePath));

			byte[] buffer = new byte[1024];
			int read = inputStream.read(buffer);
			while (read != -1) {
				outputStream.write(buffer, 0, read);
				read = inputStream.read(buffer);
			}
			outputStream.flush();
		} catch (IOException e) {
			e.printStackTrace();
			return R.failed("生成静态码异常-商户背景图片下载异常");
		}finally {
			if (outputStream != null) {
				try {
					outputStream.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
			if (inputStream != null) {
				try {
					inputStream.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}

		QueryWrapper<CoreStoreInfo> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("organ_id", woopayUser.getOrganId());
		queryWrapper.eq("store_id", reqDto.getStoreId());
		CoreStoreInfo coreStoreInfo = coreStoreInfoService.getBaseMapper().selectOne(queryWrapper);


		StaticCodeFilePathQueryDto staticCodeFilePathQueryDto = coreCodeInfoService.queryStaticCodeFile(coreStoreInfo.getId());
		// 1.2 生成新的二维码图片
		BufferedImage qrCode = generateQrCode(staticCodeUrl + "&code=" + staticCodeFilePathQueryDto.getCodeId(), 300, 300, 0);
		String staticFileName = coreStoreInfo.getStoreName() + LocalDateTime.now().format
				(DateTimeFormatter.ofPattern(DateUtils.STYLE_YYYYMMDDHHMMSS_24)) + ".png";
		String staticCodeTempFilePath = staticCodeTempDir + File.separator + staticFileName;
		generateStaticCode(qrCode, temBgPicSavePath, coreStoreInfo.getStoreName(), staticCodeTempFilePath);
		File tempFile = new File(staticCodeTempFilePath);
		boolean upload = ossService.upload(staticFileName, tempFile);
		if (!upload) {
			log.info("上传文件服务器失败！文件名: {}", staticFileName);
		} else {
			log.info("上传文件服务器成功！文件名：{}", staticFileName);
		}
		tempFile.delete();


		// 2. 查找原二维码文件的地址，删除在文件服务器上的文件
		if (staticCodeFilePathQueryDto != null) {
			boolean deleteFile = ossService.deleteFile(staticCodeFilePathQueryDto.getFileName(), staticCodeFilePathQueryDto.getBucketName());
			log.info("删除原静态二维码图片 {}", deleteFile);
		}

		// 3. 更新文件记录表对应文件路径和名称
		SysFile sysFile = new SysFile();
		sysFile.setId(Long.valueOf(staticCodeFilePathQueryDto.getId()));
		sysFile.setFileName(staticFileName);
		sysFile.setBucketName(ossProperties.getBucketName());
		sysFile.setUpdateTime(LocalDateTime.now());
		sysFile.setUpdateUser(woopayUser.getUsername());
		int result = sysFileService.getBaseMapper().updateById(sysFile);

		if (result > 0) {
			return R.ok("重新生成二维码成功");
		}

		return R.failed("重新生成二维码失败");
	}
}
