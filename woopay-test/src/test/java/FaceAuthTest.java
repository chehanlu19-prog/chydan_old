import org.apache.commons.codec.digest.DigestUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.util.EntityUtils;
import org.json.JSONObject;
import sun.misc.BASE64Encoder;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

/**
 * @description: 人脸识别测试类
 * @author: jiaB.Jin
 * @create: 2021-11-24 14:15
 **/
public class FaceAuthTest {
    public static void main(String[] args) throws Exception {
        String base64 = getBase64StrOfImg("C:/Users/jjb/Desktop/1.jpg");

    }

    public static String httpPost(String url, String base64Image) throws Exception {
        // 返回body
        String body = "";
        // 创建一个htt客户端
        HttpClient httpClient = new DefaultHttpClient();
        // 创建一个HttpPost请求
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("image", base64Image);
        HttpPost post = new HttpPost(url);
        post.setHeader("charset", "UTF-8");
        post.setEntity(new StringEntity(jsonObject.toString()));
        //执行post请求操作，并拿到结果
        HttpResponse httpResponse = httpClient.execute(post);
        // 获取结果实体
        HttpEntity entity = httpResponse.getEntity();
        if (entity != null) {
            // 按指定编码转换结果实体为String类型
            body = EntityUtils.toString(entity, "UTF-8");
        }
        // EntityUtils.consume(entity);
        httpClient.getConnectionManager().shutdown();
        System.out.println(body.length());
        return body;
    }


//    public static String getImgStr(String imgFile) {
//        //将图片文件转化为字节数组字符串，并对其进行Base64编码处理
//        InputStream in = null;
//        byte[] data = null;
//        //读取图片字节数组
//        try {
//            in = new FileInputStream(imgFile);
//            data = new byte[in.available()];
//            in.read(data);
//            in.close();
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//        return new String(org.apache.commons.codec.binary.Base64.encodeBase64(data));
//    }

    public static String getBase64StrOfImg(String fileName) {
        if (fileName == null) {
            return null;
        }
        try {
            FileInputStream stream = new FileInputStream(new File(fileName));
            ByteArrayOutputStream out = new ByteArrayOutputStream(1000);
            byte[] b = new byte[1000];
            for (int n; (n = stream.read(b)) != -1;) {
                out.write(b, 0, n);
            }
            stream.close();
            out.close();
            byte[] bytes = out.toByteArray();
            BASE64Encoder encoder = new BASE64Encoder();
            return encoder.encodeBuffer(bytes);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
