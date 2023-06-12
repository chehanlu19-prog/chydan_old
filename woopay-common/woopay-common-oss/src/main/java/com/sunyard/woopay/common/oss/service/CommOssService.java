package com.sunyard.woopay.common.oss.service;

import cn.hutool.core.io.FileUtil;
import com.amazonaws.services.s3.model.S3Object;
import com.sunyard.woopay.common.oss.CommOssProperties;
import lombok.Cleanup;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

/**
 * @author woopay
 * @date 2020/7/25
 * <p>
 * 基于OSS 的文件存储支持
 */
@Slf4j
@RequiredArgsConstructor
public class CommOssService {

	private final CommOssTemplate ossTemplate;

	private final CommOssProperties properties;

	/**
	 * 上传文件
	 *
	 * @param fileName 文件名
	 * @param file     文件
	 * @return
	 */
	public String uploadToPublic(String fileName, File file) {
		String result = "";
		try {
			@Cleanup
			InputStream inputStream = new FileInputStream(file);
			result = this.uploadPublic(fileName, inputStream);
		} catch (Exception e) {
			log.error("文件({})上传失败", fileName, e);
		}
		return result;
	}

	/**
	 * 上传文件
	 *
	 * @param fileName 文件名
	 * @param is       文件io流
	 * @return
	 */
	public String uploadToPublic(String fileName, InputStream is) {
		String result = "";
		try {
			result = this.uploadPublic(fileName, is);
		} catch (Exception e) {
			log.error("文件({})上传失败", fileName, e);
		}
		return result;
	}

	/**
	 * 上传文件
	 *
	 * @param fileName 文件名
	 * @param content  文件内容
	 * @return
	 */
	public boolean upload(String fileName, String content) {
		boolean result = false;
		try {
			@Cleanup
			InputStream inputStream = IOUtils.toInputStream(content);
			result = this.upload(properties.getBucketName(), fileName, inputStream);
		} catch (Exception e) {
			log.error("文件({})上传失败", fileName, e);
		}
		return result;
	}

	/**
	 * 指定桶名称上传文件
	 *
	 * @param bucketName 桶名称
	 * @param fileName   文件名
	 * @param content    文件内容
	 * @return
	 */
	public boolean upload(String bucketName, String fileName, String content) {
		boolean result = false;
		try {
			@Cleanup
			InputStream inputStream = IOUtils.toInputStream(content);
			result = this.upload(bucketName, fileName, inputStream);
		} catch (Exception e) {
			log.error("文件({})上传失败", fileName, e);
		}
		return result;
	}

	/**
	 * 上传文件
	 *
	 * @param fileName    文件名
	 * @param inputStream 文件内容
	 * @return
	 */
	public boolean upload(String fileName, InputStream inputStream) {
		boolean result = false;
		try {
//			@Cleanup
//			InputStream inputStream = IOUtils.toInputStream(content);
			result = this.upload(properties.getBucketName(), fileName, inputStream);
		} catch (Exception e) {
			log.error("文件({})上传失败", fileName, e);
		}
		return result;
	}

	/**
	 * 上传文件
	 *
	 * @param fileName 文件名
	 * @param file     文件
	 * @return
	 */
	public boolean upload(String fileName, File file) {
		boolean result = false;
		try {
			@Cleanup
			InputStream inputStream = new FileInputStream(file);
			result = this.upload(properties.getBucketName(), fileName, inputStream);
		} catch (Exception e) {
			log.error("文件({})上传失败", fileName, e);
		}
		return result;
	}

	/**
	 * 指定桶名称上传文件
	 *
	 * @param bucketName 桶名称
	 * @param fileName   文件名
	 * @param file       文件
	 * @return
	 */
	public boolean upload(String bucketName, String fileName, File file) {
		boolean result = false;
		try {
			@Cleanup
			InputStream inputStream = new FileInputStream(file);
			result = this.upload(bucketName, fileName, inputStream);
		} catch (Exception e) {
			log.error("文件({})上传失败", fileName, e);
		}
		return result;
	}


	/**
	 * 上传文件
	 *
	 * @param fileName
	 * @param inputStream
	 * @return
	 * @throws Exception
	 */
	public String uploadPublic(String fileName, InputStream inputStream) throws Exception {
		ossTemplate.putObject(properties.getBucketName(), fileName, inputStream);
		return ossTemplate.getUrl(properties.getBucketName(), fileName);
	}

	private boolean upload(String bucketName, String fileName, InputStream inputStream) throws Exception {
		ossTemplate.putObject(bucketName, fileName, inputStream);
		return true;
	}

	/**
	 * 获取默认头像地址
	 *
	 * @param fileName
	 * @return
	 * @throws Exception
	 */
	public String getDefaultAvatar(String fileName) throws Exception {
		return ossTemplate.getUrl(properties.getBucketName(), fileName);
	}

	/**
	 * @param bucketName bucket名称
	 * @param fileName   文件名称
	 * @param expires    失效时间
	 * @param calender   时间单位：例如：Calendar.SECOND 秒
	 * @return
	 */
	public String getFileURL(String bucketName, String fileName, Integer expires, Integer calender) {
		return ossTemplate.getFileURL(bucketName, fileName, expires, calender);
	}

	/**
	 * 默认桶读取文件流
	 *
	 * @param fileName
	 * @return
	 */
	public InputStream loadStream(String fileName) {
		return this.loadStream(properties.getBucketName(), fileName);
	}

	/**
	 * 默认目录下载文件
	 *
	 * @param fileName
	 * @param toDirectory
	 * @return
	 */
	public File download(String fileName, String toDirectory) {
		File file = null;
		try {
//			@Cleanup
			InputStream inputStream = this.loadStream(fileName);
			file = FileUtil.writeFromStream(inputStream, toDirectory.concat(File.separator).concat(fileName));
			return file;
		} catch (Exception e) {
			log.error("文件({})默认目录下载文件失败", fileName, e);
		}
		return file;
	}


	/**
	 * 指定目录下载文件
	 *
	 * @param bucketName
	 * @param fileName
	 * @param toDirectory
	 * @return
	 */
	public File download(String bucketName, String fileName, String toDirectory) {
		InputStream inputStream = this.loadStream(fileName);
		return FileUtil.writeFromStream(inputStream, toDirectory.concat(File.separator).concat(fileName));
	}

	/**
	 * 指定桶名称、文件名称加载流
	 *
	 * @param bucketName
	 * @param fileName
	 * @return
	 */
	public InputStream loadStream(String bucketName, String fileName) {
		S3Object object = ossTemplate.getObject(bucketName, fileName);
		return object.getObjectContent();
	}


	/**
	 * 上传文件
	 *
	 * @param fileName
	 * @param
	 * @return
	 * @throws Exception
	 */


	public String uploadPublicPng(String fileName, File file) {
		String result = "";
		try {
			@Cleanup
			InputStream inputStream = new FileInputStream(file);
			ossTemplate.putPngObject(properties.getBucketName(), fileName, inputStream);
			return ossTemplate.getUrl(properties.getBucketName(), fileName);

		} catch (Exception e) {
			log.error("文件({})上传失败:{}", fileName, e.getMessage());
		}
		return result;
	}

}
