//package com.sunyard.woopay.service.core.controller;
//
//import cn.hutool.json.JSONUtil;
//import com.sunyard.woopay.common.core.constant.SecurityConstants;
//import com.sunyard.woopay.common.core.util.ConvertUtils;
//import com.sunyard.woopay.common.core.util.DateUtils;
//import com.sunyard.woopay.common.core.util.R;
//import com.sunyard.woopay.common.core.util.StringUtils;
//import com.sunyard.woopay.common.oss.service.OssService;
//import com.sunyard.woopay.common.security.service.WoopayUser;
//import com.sunyard.woopay.data.entity.CoreOrganInfo;
//import com.sunyard.woopay.data.po.StoreStaticCodeDto;
//import com.sunyard.woopay.service.core.api.feign.CoreFeign;
//import com.sunyard.woopay.service.core.dto.req.ReGeneStaticCodeReqDto;
//import com.sunyard.woopay.service.core.dto.req.StatCodeDownloadReqDto;
//import com.sunyard.woopay.service.core.dto.req.StatCodeSaveDto;
//import com.sunyard.woopay.service.core.dto.resp.StaticCodeFlagRespDto;
//import com.sunyard.woopay.service.core.manager.CoreCodeInfoManager;
//import com.sunyard.woopay.service.core.service.CoreCodeInfoService;
//import com.sunyard.woopay.service.core.utils.ZipUtils;
//import com.sunyard.woopay.service.order.exception.OrderException;
//import lombok.extern.slf4j.Slf4j;
//import org.junit.jupiter.api.Assertions;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import java.io.*;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//
//@SpringBootTest
//@Slf4j
//public class CoreCodeInfoControllerTest {
//
//	@Autowired
//	private CoreCodeInfoManager coreCodeInfoManager;
//
//	@Autowired
//	private CoreCodeInfoService coreCodeInfoService;
//
//	@Autowired
//	private OssService ossService;
//
//	@Autowired
//	private CoreFeign coreFeign;
//
//
//	@Test
//	public void test(){
//		R coreResult = coreFeign.getPTDetail(SecurityConstants.FROM_IN);
//		log.info("查平台信息出参{}",coreResult);
//		if(coreResult.isFail() || coreResult.getData() == null){
//			throw new OrderException("查平台信息失败"+coreResult.getMsg());
//		}
//		CoreOrganInfo coreOrganInfo = ConvertUtils.convertData(coreResult.getData(),CoreOrganInfo.class);
//	}
//
//	@Test
//	public void 批量生成静态二维码() {
//		log.info("生成所有门店静态码");
//
//		StatCodeSaveDto statCodeSaveDto = new StatCodeSaveDto();
//
//		WoopayUser woopayUser = new WoopayUser(11, 11, "11", "11", 11,
//				"11", "11", true, true, true,
//				true, new ArrayList<>(), "523578740114980864", "22", "23","");
//		coreCodeInfoManager.saveStatCodeInfo(woopayUser, statCodeSaveDto);
//
//		log.info("完成所有门店静态码生成");
//	}
//
//	@Test
//	public void 单个门店生成静态二维码() {
//		log.info("生成单个门店静态码");
//
//		StatCodeSaveDto statCodeSaveDto = new StatCodeSaveDto();
//		statCodeSaveDto.setStoreId("111112");
//
//		WoopayUser woopayUser = new WoopayUser(11, 11, "11", "11", 11,
//				"11", "11", true, true, true,
//				true, new ArrayList<>(), "523578740114980864", "22", "23","");
//
//		coreCodeInfoManager.saveStatCodeInfo(woopayUser, statCodeSaveDto);
//
//		log.info("生成完成单个门店静态码");
//	}
//
//	@Test
//	public void  非商户机构下用户生成静态码报错() {
//		log.info("非商户机构下用户生成静态码 ....");
//		StatCodeSaveDto statCodeSaveDto = new StatCodeSaveDto();
//		WoopayUser woopayUser = new WoopayUser(11, 11, "11", "11", 11,
//				"11", "11", true, true, true,
//				true, new ArrayList<>(), "10000", "22", "23", "");
//
//		coreCodeInfoManager.saveStatCodeInfo(woopayUser, statCodeSaveDto);
//
//		log.info("非商户机构下用户生成静态码 ... 结束");
//	}
//	@Test
//	public void 批量下载门店静态码() {
//		log.info("批量下载门店静态码 开始  。。。。。。");
//
//		// 模拟请求参数
//		WoopayUser woopayUser = new WoopayUser(11, 11, "11", "11", 11,
//				"11", "11", true, true, true,
//				true, new ArrayList<>(), "523578740114980864", "22", "23","");
//		StatCodeDownloadReqDto statCodeDownloadReqDto = new StatCodeDownloadReqDto();
//
//		// 选取部分代码进行测试
//		List<StoreStaticCodeDto> coreCodeInfoList = coreCodeInfoService.queryAllStaticCodeInfoByCondition(woopayUser.getOrganId(), statCodeDownloadReqDto.getStoreId());
//		InputStream fis = null;
//		String tempPath = "F:\\codeImageConcurrent1";
//		// 1.生成ZIP文件
//		String zipFileName = generateStaticZipCodeFile(coreCodeInfoList, woopayUser.getOrganName(), tempPath);
//		File file = new File(zipFileName);
//
//		try {
//			fis = new BufferedInputStream(new FileInputStream(file));
//			byte[] buffer = new byte[fis.available()];
//			fis.read(buffer);
//
//			fis.close();
//
////			boolean delete = file.delete();
////			log.info("删除文件-------" + file.getName() + delete);
//		} catch (IOException e) {
//			e.printStackTrace();
//		}
//
//		// 测试结束
//		log.info("批量下载门店静态码 成功  。。。。。。。");
//	}
//
//	@Test
//	public void 单个门店静态码下载() {
//		log.info("单个门店静态码下载 开始  。。。。。。");
//
//		// 模拟请求参数
//		WoopayUser woopayUser = new WoopayUser(11, 11, "11", "11", 11,
//				"11", "11", true, true, true,
//				true, new ArrayList<>(), "523578740114980864", "22", "23","");
//		StatCodeDownloadReqDto statCodeDownloadReqDto = new StatCodeDownloadReqDto();
//		statCodeDownloadReqDto.setStoreId("111114");
//
//		// 选取部分代码进行测试
//		List<StoreStaticCodeDto> coreCodeInfoList = coreCodeInfoService.queryAllStaticCodeInfoByCondition(woopayUser.getOrganId(), statCodeDownloadReqDto.getStoreId());
//		InputStream fis = null;
//		String tempPath = "F:\\codeImageConcurrent1";
//		// 1.生成ZIP文件
//		String zipFileName = generateStaticZipCodeFile(coreCodeInfoList, woopayUser.getOrganName(), tempPath);
//		File file = new File(zipFileName);
//
//		try {
//			fis = new BufferedInputStream(new FileInputStream(file));
//			byte[] buffer = new byte[fis.available()];
//			fis.read(buffer);
//
//			fis.close();
//
////			boolean delete = file.delete();
////			log.info("删除文件-------" + file.getName() + delete);
//		} catch (IOException e) {
//			e.printStackTrace();
//		}
//
//		// 测试结束
//		log.info("单个门店静态码下载 成功  。。。。。。。");
//	}
//
//	@Test
//	public void 商户下存在门店未生成二维码() {
//		log.info("商户下存在门店未生成二维码 开始");
//		WoopayUser woopayUser = new WoopayUser(11, 11, "11", "11", 11,
//				"11", "11", true, true, true,
//				true, new ArrayList<>(), "523578740114980864", "22", "23","");
//
//		R<StaticCodeFlagRespDto> staticCodeFlagRespDtoR = coreCodeInfoManager.queryNotGenerateStaticCodeNum(woopayUser);
//		Assertions.assertEquals(Integer.valueOf("1"), staticCodeFlagRespDtoR.getCode());
//		StaticCodeFlagRespDto data = staticCodeFlagRespDtoR.getData();
//		log.info(JSONUtil.toJsonStr(data));
//
//		Assertions.assertTrue(!Boolean.valueOf(data.getFlag()));
//
//		log.info("商户下存在门店未生成二维码 成功结束");
//	}
//
//	@Test
//	public void 重新生成二维码(){
//		log.info("重新生成二维码 开始");
//		WoopayUser woopayUser = new WoopayUser(11, 11, "11", "11", 11,
//				"11", "11", true, true, true,
//				true, new ArrayList<>(), "523578740114980864", "22", "23","");
//
//		ReGeneStaticCodeReqDto reqDto = new ReGeneStaticCodeReqDto();
//		reqDto.setStoreId("111114");
//
//		coreCodeInfoManager.reGenerateStatCodeInfo(woopayUser, reqDto);
//		log.info("重新生成二维码 结束");
//	}
//
//	@Test
//	public void 删除文件服务器已存在文件() {
//		String bucketName = "woopay-dev";
//		String fileName = "12320220117202523.png,模版1620220117202525.png,测试门第啊20220117202527.png,模版20220117202528.png,模版120220117202529.png,模版220220118124532.png,模版320220117202533.png,模版420220117202534.png,模版520220117202535.png,模版620220117202536.png,模版720220117202537.png,模版820220117202538.png,模版920220117202540.png,模版1020220117202541.png,模版1120220117202542.png,模版1220220117202543.png,模版1320220117202544.png,模版1420220117202546.png,模版1520220117202547.png,1234520220117202548.png,下沙店120220117202549.png,下沙店220220117202550.png,模版1620220118124228.png";
//		List<String> fileNameList = Arrays.asList(fileName.split(","));
//		for (int i = 0; i < fileNameList.size(); i++) {
//			boolean result = ossService.deleteFile(bucketName, fileName);
//			log.info("删除文件{} ，结果{}", fileNameList.get(i), result);
//		}
//		log.info("删除文件服务器已生成的文件 结束");
//
//
//	}
//
//	public String generateStaticZipCodeFile(List<StoreStaticCodeDto> storeStaticCodeList, String organName, String temFolder) {
//		// 1.从文件服务器下载所有需要的文件到临时目录
//		String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DateUtils.STYLE_YYYYMMDDHHMMSS_24));
//		String zipFileName = temFolder + File.separator + timeStr + organName + ".zip";
//
//		ArrayList<File> temFileList = new ArrayList<>();
//		for (StoreStaticCodeDto storeStaticCodeDto :
//				storeStaticCodeList) {
//			if (StringUtils.isNotEmpty(storeStaticCodeDto.getBucketName()) && StringUtils.isNotEmpty(storeStaticCodeDto.getFileName())) {
//				File tempFile = ossService.download(storeStaticCodeDto.getFileName(), temFolder);
//				ossService.download(storeStaticCodeDto.getBucketName(), storeStaticCodeDto.getFileName(), temFolder);
//				temFileList.add(tempFile);
//			}
//		}
//
//		// 2.打包zip文件
//		try {
//			ZipUtils.genZip(temFileList, zipFileName);
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//
//		return zipFileName;
//	}
//
//}
