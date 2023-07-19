package com.sunyard.woopay.service.core.manager;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.kuye.chydan.common.core.dto.v2.WoopayUser;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.StaticCodeFlagEnum;
import com.sunyard.woopay.common.core.exception.BizException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.FileUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.oss.OssProperties;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.CoreStoreInfo;
import com.sunyard.woopay.data.entity.SysFile;
import com.sunyard.woopay.data.po.StaticCodeFilePathQueryDto;
import com.sunyard.woopay.data.po.StoreStaticCodeDto;
import com.sunyard.woopay.service.core.dto.req.ReGeneStaticCodeReqDto;
import com.sunyard.woopay.service.core.dto.req.StatCodeDownloadReqDto;
import com.sunyard.woopay.service.core.dto.req.StatCodeSaveDto;
import com.sunyard.woopay.service.core.dto.resp.StaticCodeFlagRespDto;
import com.sunyard.woopay.service.core.service.CoreCodeInfoService;
import com.sunyard.woopay.service.core.service.CoreOrganInfoService;
import com.sunyard.woopay.service.core.service.CoreStoreInfoService;
import com.sunyard.woopay.service.core.service.SysFileService;
import com.sunyard.woopay.service.core.utils.ZipUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.sunyard.woopay.common.core.util.StringUtils.isEmpty;
import static com.sunyard.woopay.common.core.util.StringUtils.isNotEmpty;
import static com.sunyard.woopay.service.core.utils.PersonQrcodeGeneUtils.generateQrCode;
import static com.sunyard.woopay.service.core.utils.PersonQrcodeGeneUtils.generateStaticCode;

@Service
@Slf4j
public class CoreCodeInfoManager {
	/**
	 * 云霖背景图片下载地址
	 */
	@Value("${staticCode.yunlinBpUrl}")
	private String yunlinBpUrl;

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

	@Autowired
	private OssService ossService;

	@Autowired
	private OssProperties ossProperties;

	@Autowired
	private CoreOrganInfoService coreOrganInfoService;

	@Autowired
	private CoreStoreInfoService coreStoreInfoService;

	@Autowired
	private CoreCodeInfoService coreCodeInfoService;

	@Autowired
	private SysFileService sysFileService;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	/**
	 * 生成静态码
	 * @param woopayUser
	 * @param statCodeSaveDto
	 * @return
	 */
	public R<String> saveStatCodeInfo(WoopayUser woopayUser, StatCodeSaveDto statCodeSaveDto) {
		try {
			checkOrganInfo(woopayUser);

			log.info("静态码生成，机构号{}，请求参数{}", woopayUser.getOrganId(), JSONUtil.toJsonStr(statCodeSaveDto));
			// 批量生成 or 单个生成
			List<CoreStoreInfo> storeList = queryNeedGennerateStore(woopayUser, statCodeSaveDto);
			if (storeList == null || storeList.size() == 0) {
				return R.failed("没有需要待生成的门店收款码！");
			}
			// 下载商户静态码背景图片
			//String temBgPicSavePath = downloadBgPic(woopayUser);
			// 生成静态码片
			for (CoreStoreInfo storeInfo : storeList) {
				try {
					//获取静态码背景图片
					String temBgPicSavePath = getStaticCodePic(woopayUser,storeInfo);
					//生成静态码
					coreCodeInfoService.generateStaticCodePicAndSave(woopayUser, temBgPicSavePath, storeInfo);
					// 删除临时静态码背景图片
					boolean deleteFlag = FileUtils.deleteFile(temBgPicSavePath);
					log.debug("删除临时商户静态码背景图片 {}", deleteFlag);
				} catch (Exception e) {
					log.error("生成静态码异常!",e);
					log.info("商户：{}下的门店：{}生成静态码异常", woopayUser.getOrganId(), storeInfo.getStoreId());
				}
			}
			log.info("静态码生成成功，机构号{}", woopayUser.getOrganId());
			return R.ok();
		} catch (Exception e) {
			e.printStackTrace();
			return R.failed(e.getMessage());
		}
	}

	/**
	 * 下载静态码图片
	 * @param woopayUser
	 * @param statCodeDownloadReqDto
	 * @param response
	 */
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
	 * 重新生成二维码文件
	 * @param woopayUser
	 * @param reqDto
	 * @return
	 */
	@Transactional
	public R reGenerateStatCodeInfo(WoopayUser woopayUser, ReGeneStaticCodeReqDto reqDto) {
		try {
			checkOrganInfo(woopayUser);

			// 1.1 下载商户静态码背景图片
			//String temBgPicSavePath = downloadBgPic(woopayUser);

			QueryWrapper<CoreStoreInfo> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("organ_id", woopayUser.getOrganId());
			queryWrapper.eq("store_id", reqDto.getStoreId());
			queryWrapper.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
			CoreStoreInfo coreStoreInfo = coreStoreInfoService.getBaseMapper().selectOne(queryWrapper);
			//获取静态码背景图片
			String temBgPicSavePath = getStaticCodePic(woopayUser,coreStoreInfo);
			StaticCodeFilePathQueryDto staticCodeFilePathQueryDto = coreCodeInfoService.queryStaticCodeFile(coreStoreInfo.getId());
			// 1.2 生成新的二维码图片
			BufferedImage qrCode = generateQrCode(staticCodeUrl + "&code=" + staticCodeFilePathQueryDto.getCodeId(), 618, 608, 0);
			String staticFileName = coreStoreInfo.getStoreName() + LocalDateTime.now().format
					(DateTimeFormatter.ofPattern(DateUtils.STYLE_YYYYMMDDHHMMSS_24)) + ".png";
			String staticCodeTempFilePath = staticCodeTempDir + File.separator + staticFileName;
			generateStaticCode(qrCode, temBgPicSavePath, coreStoreInfo.getStoreName(), staticCodeTempFilePath);
			log.info("生成新的二维码图片路径:{}",staticCodeTempFilePath);
			File tempFile = new File(staticCodeTempFilePath);
			boolean upload = ossService.upload(ossProperties.getBucketName(), staticFileName, tempFile);
			if (!upload) {
				log.info("上传文件服务器失败！文件名: {}", staticFileName);
			} else {
				log.info("上传文件服务器成功！文件名：{}", staticFileName);
			}
			FileUtils.deleteFile(temBgPicSavePath);
			tempFile.delete();


			// 2. 查找原二维码文件的地址，删除在文件服务器上的文件
			if (staticCodeFilePathQueryDto != null) {
				log.info("删除原静态二维码图片入参:{}",staticCodeFilePathQueryDto);
				boolean deleteFile = ossService.deleteFile(staticCodeFilePathQueryDto.getBucketName() , staticCodeFilePathQueryDto.getFileName());
				log.info("删除原静态二维码图片出参:{}", deleteFile);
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
		} catch (Exception e) {
			log.error("重新生成二维码异常",e);
			e.printStackTrace();
		}

		return R.failed("重新生成二维码失败");
	}

	private void checkOrganInfo(WoopayUser woopayUser) throws Exception{
		if (isNotLoggedIn(woopayUser)) {
			throw new Exception("登录信息异常，请重新登录");
		}
		CoreOrganInfo coreOrganInfo = getCoreOrganInfo(woopayUser);
		if (coreOrganInfo == null) {
			throw new Exception("机构信息不存在！");
		}
		if (coreOrganInfo.isPlatFormType() || coreOrganInfo.isFunderType()) {
			throw new Exception("非商户下登录用户无法生成收款码！");
		}
		if (!coreOrganInfo.isNormelStatus()) {
			throw new Exception("非启用状态机构不允许生成静态码！");
		}
	}

	/**
	 * 下载背景图片
	 * @param woopayUser
	 * @return
	 */
	private String downloadBgPic(WoopayUser woopayUser) throws Exception{
		String downloadBackPicUrl = yunlinBpUrl + "?accountBookId=" + woopayUser.getOrganId();
		log.info("从云霖获取商户：{}背景图片链接地址：{}", woopayUser.getOrganId(), downloadBackPicUrl);
		HttpRequest httpRequest = HttpUtil.createGet(downloadBackPicUrl);
		HttpResponse httpResponse = httpRequest.execute();
		if (Objects.isNull(httpResponse)) {
			throw new Exception("获取商户静态码背景图片异常 1");
		}
		String body = httpResponse.body();
		if (StringUtils.isEmpty(body)) {
			throw new Exception("获取商户静态码背景图片异常 2");
		}
		JSONObject jsonObject = JSONUtil.parseObj(body);
		String yunlinBgPicPath = jsonObject.getStr("data");
		log.info("商户：{} 获取到静态码背景图片下载地址 {}", woopayUser.getOrganId(), yunlinBgPicPath);
		if (isEmpty(yunlinBgPicPath)) {
			throw new Exception("商户背景图片获取失败，地址为空");
		}

		String bgPicName = woopayUser.getOrganId() + LocalDateTime.now().format(DateTimeFormatter.ofPattern(DateUtils.STYLE_YYYYMMDDHHMMSS_24)) + ".png";
		String temBgPicSavePath = staticCodeTempDir + File.separator + bgPicName;
		HttpUtil.downloadFileFromUrl(yunlinBgPicPath, new File(temBgPicSavePath));
		return temBgPicSavePath;
	}

	/**
	 * 获取静态二维码背景图
	 * @param woopayUser
	 * @param storeInfo
	 * @return
	 * @throws Exception
	 */
	private String getStaticCodePic(WoopayUser woopayUser,CoreStoreInfo storeInfo) throws Exception{
		String bgPicName = woopayUser.getOrganId() + LocalDateTime.now().format(DateTimeFormatter.ofPattern(DateUtils.STYLE_YYYYMMDDHHMMSS_24)) + ".png";
		String temBgPicSavePath = staticCodeTempDir + File.separator + bgPicName;
		//判断门店的静态码图片
		if(storeInfo.getStaticCodeUrl()!=null){
			HttpUtil.downloadFileFromUrl(storeInfo.getStaticCodeUrl(), new File(temBgPicSavePath));
			log.info("下载门店背景图路径：{}",temBgPicSavePath);
			return temBgPicSavePath;
		}
		//若门店未配置，则查询机构的静态码图片
		CoreOrganInfo coreOrganInfo = coreOrganInfoService.getOne(Wrappers.lambdaQuery(CoreOrganInfo.class)
				.eq(CoreOrganInfo::getOrganId,storeInfo.getOrganId()));
		if(StringUtils.isEmpty(coreOrganInfo.getStaticCodeUrl())){
			throw new BizException("STATIC_CODE_IS_NULL","商户背景图片路径未配置，地址为空");
		}
		HttpUtil.downloadFileFromUrl(coreOrganInfo.getStaticCodeUrl(), new File(temBgPicSavePath));
		log.info("下载商户背景图路径：{}",temBgPicSavePath);
		return temBgPicSavePath;

	}

	private List<CoreStoreInfo> queryNeedGennerateStore(WoopayUser woopayUser, StatCodeSaveDto statCodeSaveDto) {
		List<CoreStoreInfo> storeList = null;
		if (isNotEmpty(statCodeSaveDto.getStoreId())) {
			// 单个门店生成
			QueryWrapper<CoreStoreInfo> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("store_id", statCodeSaveDto.getStoreId());
			queryWrapper.eq("organ_id", woopayUser.getOrganId());
			queryWrapper.eq("static_code_flag", StaticCodeFlagEnum.NOT_GENERATE.getFlag());
			queryWrapper.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
			CoreStoreInfo coreStoreInfo = coreStoreInfoService.getBaseMapper().selectOne(queryWrapper);
			if (coreStoreInfo != null) {
				storeList = new ArrayList<>();
				storeList.add(coreStoreInfo);
			}
		} else {
			// 批量生成
			QueryWrapper<CoreStoreInfo> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("organ_id", woopayUser.getOrganId());
			queryWrapper.eq("static_code_flag", StaticCodeFlagEnum.NOT_GENERATE.getFlag());
			queryWrapper.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
			storeList = coreStoreInfoService.getBaseMapper().selectList(queryWrapper);
		}
		return storeList;
	}

	/**
	 * 生成ZIP压缩文件
	 *
	 * @param temFolder 临时保存文件夹
	 */
	private String generateStaticZipCodeFile(List<StoreStaticCodeDto> storeStaticCodeList, String organName, String temFolder) {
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

	private CoreOrganInfo getCoreOrganInfo(WoopayUser woopayUser) {
		QueryWrapper<CoreOrganInfo> organQueryWrapper = new QueryWrapper<>();
		organQueryWrapper.eq("organ_id", woopayUser.getOrganId());
		organQueryWrapper.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
		CoreOrganInfo coreOrganInfo = coreOrganInfoService.getBaseMapper().selectOne(organQueryWrapper);
		return coreOrganInfo;
	}

	private boolean isNotLoggedIn(WoopayUser woopayUser) {
		return Objects.isNull(woopayUser) || Objects.isNull(woopayUser.getOrganId());
	}
}
