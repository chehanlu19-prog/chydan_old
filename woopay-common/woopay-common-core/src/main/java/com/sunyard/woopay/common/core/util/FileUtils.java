package com.sunyard.woopay.common.core.util;

import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream;
import org.apache.commons.lang.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLDecoder;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.Charset;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * @Description 文件相关工具类封装
 * @Author zhangxin
 * @Date 2018/6/26 14:24
 * @Version 1.0
 */
public class FileUtils {

    private final static Logger log = LoggerFactory.getLogger(FileUtils.class);

    public static final int BUFFER = 1024;

    /**
     * @author zhangxin
     * @description 下载文件并保存到本地
     * @date 2018/6/26 16:05
     * @params [urlStr, filePath]
     * @return void
     **/
    public static void downloadFromUrl(String urlStr, String filePath) throws IOException {
        // 下载网络文件
        int byteread = 0;
        InputStream inStream = null;
        FileOutputStream fs = null;
        try {
            inStream = downloadStreamFromUrl(urlStr);
            fs = new FileOutputStream(filePath);
            byte[] buffer = new byte[1024];
            while ((byteread = inStream.read(buffer)) != -1) {
                fs.write(buffer, 0, byteread);
            }
            fs.flush();
        } finally {
            if(fs != null ){
                fs.close();
            }
            if(inStream != null){
                inStream.close();
            }
        }
    }

    /**
     * @author zhangxin
     * @description 下载文件并返回字符数组
     * @date 2018/6/26 16:06
     * @params [urlStr]
     * @return byte[]
     **/
    public static byte[] downloadFromUrl(String urlStr) throws IOException {
        InputStream is = downloadStreamFromUrl(urlStr);
        return readInputStream(is);
    }
	/**
	 * 上传文件
	 * @param file
	 * @param fileSavaUrl
	 * @param fileNewName
	 * @return
	 * @throws Exception
	 */
	public static String uploadFiles (MultipartFile file,String fileSavaUrl,String fileNewName) {
		try {
			//文件名
			String fileName = file.getOriginalFilename();
			int unixSep = fileName.lastIndexOf('.');

			if (unixSep != -1) {
				fileName = fileNewName+fileName.substring(unixSep);
			}else {
				fileName = fileNewName;
			}
			String fold = fileSavaUrl + File.separator + fileName;

			File folder = new File(fold);
			if (!folder.getParentFile().exists()) {
				folder.getParentFile().mkdirs();
			}
			FileInputStream in = null;
			FileOutputStream out = null;
			FileChannel fileChannel = null;
			FileChannel fileChannelout = null;
			try {
				out = new FileOutputStream(folder);
				in = (FileInputStream) file.getInputStream();
				fileChannel = in.getChannel();
				fileChannelout = out.getChannel();
				ByteBuffer byteBuffer = ByteBuffer.allocate(1024);
				while (true) {
					byteBuffer.clear();
					int r = fileChannel.read(byteBuffer);
					if (r == -1) {
						break;
					}
					byteBuffer.flip();
					while (byteBuffer.remaining() > 0) {
						fileChannelout.write(byteBuffer);
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				if (in != null) {
					in.close();
				}
				if (out != null) {
					out.close();
				}
				if (fileChannel != null) {
					fileChannel.close();
				}
				if (fileChannelout != null) {
					fileChannelout.close();
				}
			}
			if (file.isEmpty()) {
				return "F-上空文件为空";
			}else {
				return "S-上传成功";
			}
		} catch (Exception e) {
			e.printStackTrace();
			return "F-上传文件异常，请重试！";
		}
	}

    /**
     * @author zhangxin
     * @description 下载并获取输入流
     * @date 2018/6/26 16:06
     * @params [urlStr]
     * @return java.io.InputStream
     **/
    public static InputStream downloadStreamFromUrl(String urlStr) throws IOException {
        URL url = new URL(urlStr);
        URLConnection conn = url.openConnection();
        return conn.getInputStream();
    }

	/**
	 * 通过下载地址获取当前文件名
	 * @param urlStr
	 * @return
	 * @throws IOException
	 */
	public static String getRealFileNameByDownloadUrl(String urlStr) throws IOException {
		URL url = new URL(urlStr);
		URLConnection conn = url.openConnection();
		String fileName =  conn.getHeaderField("Content-Disposition");
		fileName = URLDecoder.decode(fileName.substring(fileName.indexOf("filename=")+9),"UTF-8");
		return fileName;
	}

    /**
     * @author zhangxin
     * @description 从输入流中获取字节数组
     * @date 2018/6/26 16:12
     * @params [inputStream]
     * @return byte[]
     **/
    public static byte[] readInputStream(InputStream inputStream) throws IOException {
        byte[] buffer = new byte[1024];
        int len = 0;
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        while((len = inputStream.read(buffer)) != -1) {
            bos.write(buffer, 0, len);
        }
        bos.close();
        return bos.toByteArray();
    }

    /**
     * @author zhangxin
     * @description 将字符串数据写入文件
     * @date 2018/6/26 16:12
     * @params [filePath, data, append]
     * @return void
     **/
    public static void writeStrToFile(String filePath, String data, boolean append) throws IOException {
        // 检验文件是否存在，如果存在，删除文件
        File dataFile = new File(filePath);
        // 将对账数据写入文件
        org.apache.commons.io.FileUtils.write(dataFile, data, "UTF-8", append);
    }

    /**
     * @author zhangxin
     * @description 将字节数组写入文件
     * @date 2018/6/26 16:13
     * @params [filePath, bytes]
     * @return void
     **/
    /*public static void writeBytesToFile(String filePath, byte[] bytes) throws IOException {
        BufferedOutputStream bufferedOutput = null;
        OutputStream output = null;
        try {
            File file = new File(filePath);
            File parentFile = file.getParentFile();
            boolean result = false;
            if(parentFile != null && !parentFile.exists()){
                result = parentFile.mkdirs();
            }
            if(!result){
                throw new RuntimeException("dir create fail");
            }
            output = new FileOutputStream(file);
            bufferedOutput = new BufferedOutputStream(output);
            bufferedOutput.write(bytes);
            bufferedOutput.flush();
        } finally {
            if(bufferedOutput != null){
                bufferedOutput.close();
            }
            if(output != null){
                output.close();
            }
        }
    }*/
    /**
     * 将字节数组写入文件
     * @param filePath
     * @param bytes
     * @throws IOException
     */
    public static void writeBytesToFile(String filePath, byte[] bytes) throws IOException {
        BufferedOutputStream bufferedOutput = null;
        OutputStream output = null;
        try {
            File file = new File(filePath);
            File parentFile = file.getParentFile();
            if(parentFile != null && !parentFile.exists()){
                parentFile.mkdirs();
            }
            output = new FileOutputStream(file);
            bufferedOutput = new BufferedOutputStream(output);
            bufferedOutput.write(bytes);
            bufferedOutput.flush();
        } finally {
            if(bufferedOutput != null){
                bufferedOutput.close();
            }
            if(output != null){
                output.close();
            }
        }
    }

    public static void main(String[] args) {
        String filePath = "E:\\TMP1\\temp2\\temp3\\";;
        mkdirs(filePath);
    }

    /**
     * @author zhangxin
     * @description 解压文件到指定目录
     * @date 2018/6/26 16:13
     * @params [zipFilePath, destDir]
     * @return void
     **/
//    public static void unZip(String zipFilePath, String destDir) throws Exception {
//        ZipFile zipFile = null;
//        BufferedInputStream bis = null;
//        FileOutputStream fos = null;
//        BufferedOutputStream bos = null;
//        File file = null;
//        File parentFile = null;
//        ZipEntry entry = null;
//        try {
//            zipFile = new ZipFile(zipFilePath, Charset.forName("gbk"));
//            Enumeration<?> emu = zipFile.entries();
//            byte[] cache = new byte[1024];
//            while (emu.hasMoreElements()) {
//                entry = (ZipEntry) emu.nextElement();
//                if (entry.isDirectory()) {
//                    boolean result = new File(destDir + entry.getName()).mkdirs();
//                    if(!result){
//                        throw new Exception("unzip create dir fail");
//                    }
//                    continue;
//                }
//                bis = new BufferedInputStream(zipFile.getInputStream(entry));
//                file = new File(destDir + entry.getName());
//                parentFile = file.getParentFile();
//                boolean result = false;
//                if (parentFile != null && (!parentFile.exists())) {
//                    result = parentFile.mkdirs();
//                }
//                if(!result){
//                    throw new Exception("unzip create parent dir fail");
//                }
//                fos = new FileOutputStream(file);
//                bos = new BufferedOutputStream(fos, 1024);
//                int nRead = 0;
//                int len = 1024;
//                while ((nRead = bis.read(cache, 0, len)) != -1) {
//                    fos.write(cache, 0, nRead);
//                }
//                bos.flush();
//            }
//        } finally {
//            if(bos != null){
//                bos.close();
//            }
//            if(fos != null){
//                fos.close();
//            }
//            if(bis != null){
//                bis.close();
//            }
//            if(zipFile != null){
//                zipFile.close();
//            }
//        }
//    }

    /**
     * 解压文件到指定目录
     * @param zipFilePath
     * @param destDir
     * @throws Exception
     */
    public static void unZip(String zipFilePath, String destDir) throws Exception {
        // 解压目录不存在则创建
        mkdirs(destDir);
        ZipFile zipFile = null;
        BufferedInputStream bis = null;
        FileOutputStream fos = null;
        BufferedOutputStream bos = null;
        File file = null;
        File parentFile = null;
        ZipEntry entry = null;
        try {
            zipFile = new ZipFile(zipFilePath, Charset.forName("gbk"));
            Enumeration<?> emu = zipFile.entries();
            byte[] cache = new byte[1024];
            while (emu.hasMoreElements()) {
                entry = (ZipEntry) emu.nextElement();
                if (entry.isDirectory()) {
                    new File(destDir + entry.getName()).mkdirs();
                    continue;
                }
                bis = new BufferedInputStream(zipFile.getInputStream(entry));
                file = new File(destDir + entry.getName());
                parentFile = file.getParentFile();
                if (parentFile != null && (!parentFile.exists())) {
                    parentFile.mkdirs();
                }
                fos = new FileOutputStream(file);
                bos = new BufferedOutputStream(fos, 1024);
                int nRead = 0;
                while ((nRead = bis.read(cache, 0, 1024)) != -1) {
                    fos.write(cache, 0, nRead);
                }
                bos.flush();
            }
        } finally {
            if(bos != null){
                bos.close();
            }
            if(fos != null){
                fos.close();
            }
            if(bis != null){
                bis.close();
            }
            if(zipFile != null){
                zipFile.close();
            }
        }
    }

    private static void mkdirs(String destDir) {
        File dest = new File(destDir);
        if(dest.exists()){
            return;
        }
        dest.mkdirs();
    }


    /**
     * @author zhangxin
     * @description tar指定的文件至指定的文件
     * @date 2018/6/26 16:25
     * @params [srcFile, destFile]
     * @return void
     **/
    public static void tar(File srcFile, File destFile) {
        try {
            TarArchiveOutputStream taos = new TarArchiveOutputStream(new FileOutputStream(destFile));
            archive(srcFile, taos, "");
            taos.flush();
            taos.close();
        } catch (IOException e) {
            log.error("tar file [" + srcFile.getAbsolutePath() + "] to file [" + destFile.getAbsolutePath() + "] error happen:", e);
            throw new RuntimeException("tar file fail.", e);
        }
    }

    /**
     *  打包目录或文件
     * @param srcFile
     * @param taos
     * @param basePath
     * @throws IOException
     */
    private static void archive(File srcFile, TarArchiveOutputStream taos, String basePath) throws IOException {
        if (srcFile.isDirectory()) {
            tarDir(srcFile, taos, basePath);
        } else {
            tarFile(srcFile, taos, basePath);
        }
    }

    /**
     * @author zhangxin
     * @description 打包目录
     * @date 2018/6/26 16:22
     * @params [dir, taos, basePath]
     * @return void
     **/
    private static void tarDir(File dir, TarArchiveOutputStream taos, String basePath) throws IOException {
        File[] files = dir.listFiles();
        if (ArrayUtils.isEmpty(files)) {
            TarArchiveEntry entry = new TarArchiveEntry(basePath + dir.getName() + "/");
            taos.putArchiveEntry(entry);
            taos.closeArchiveEntry();
            return;
        }
        for (File file : files) {
            // 递归归档
            archive(file, taos, basePath + dir.getName() + "/");
        }
    }

    /**
     * @author zhangxin
     * @description 打包文件
     * @date 2018/6/26 16:21
     * @params [file, taos, dir]
     * @return void
     **/
    private static void tarFile(File file, TarArchiveOutputStream taos, String dir) throws IOException {
        TarArchiveEntry entry = new TarArchiveEntry(dir + file.getName());
        entry.setSize(file.length());
        taos.putArchiveEntry(entry);
        BufferedInputStream bis = new BufferedInputStream(new FileInputStream(file));
        int count;
        byte[] data = new byte[BUFFER];
        while ((count = bis.read(data, 0, BUFFER)) != -1) {
            taos.write(data, 0, count);
        }
        bis.close();
        taos.closeArchiveEntry();
    }


	/**
	 * 判断指定的文件或文件夹删除是否成功
	 * @param FileName 文件或文件夹的路径
	 * @return true or false 成功返回true，失败返回false
	 */
	public static boolean deleteAnyone(String FileName) {
        //根据指定的文件名创建File对象
		File file = new File(FileName);
        //要删除的文件不存在
		if (!file.exists()) {
			log.info("文件{}不存在，删除失败！",FileName);
			return false;
		} else { //要删除的文件存在
            //如果目标文件是文件
			if (file.isFile()) {
				return deleteFile(FileName);
			} else {  //如果目标文件是目录
				return deleteDir(FileName);
			}
		}
	}

	/**
	 * 判断指定的文件删除是否成功
	 * @param fileName 文件路径
	 * @return true or false 成功返回true，失败返回false
	 */
	public static boolean deleteFile(String fileName){
		File file = new File(fileName);//根据指定的文件名创建File对象
		if (  file.exists() && file.isFile() ){ //要删除的文件存在且是文件
			if ( file.delete()){
				log.info("文件{}删除成功！",fileName);
				return true;
			}else{
				log.info("文件{}删除失败！",fileName);
				return false;
			}
		}else{
			log.info("文件{}不存在，删除失败！",fileName);
			return false;
		}


	}





	/**
	 * 删除指定的目录以及目录下的所有子文件
	 * @param dirName is 目录路径
	 * @return true or false 成功返回true，失败返回false
	 */
	public static boolean deleteDir(String dirName){
		//dirName不以分隔符结尾则自动添加分隔符
		if( dirName.endsWith(File.separator) ){
			dirName = dirName + File.separator;
		}
		//根据指定的文件名创建File对象
		File file = new File(dirName);
        //目录不存在或者
		if ( !file.exists() || ( !file.isDirectory() ) ){
			log.info("目录删除失败{}目录不存在！",dirName);
			return false;
		}
        //列出源文件下所有文件，包括子目录
		File[] fileArrays = file.listFiles();

        //将源文件下的所有文件逐个删除
		for ( int i = 0 ; i < fileArrays.length ; i++ ){
			deleteAnyone(fileArrays[i].getAbsolutePath());
		}
        //删除当前目录
		if ( file.delete() ){
			log.info("目录{}删除成功！",dirName);
		}
		return true;

	}


}
