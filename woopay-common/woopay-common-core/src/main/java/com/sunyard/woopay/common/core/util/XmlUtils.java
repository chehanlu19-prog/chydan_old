package com.sunyard.woopay.common.core.util;


import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.XmlFriendlyNameCoder;
import com.thoughtworks.xstream.io.xml.XppDriver;
import org.dom4j.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Created by zhangxin
 */
public class XmlUtils {

    public static Document doc = null;
    public final static int FROM_ROOT = 0;
    public final static int FROM_BUFF = 1;
    public final static int FROM_FILE = 2;
    public final static int FROM_ENCODE = 3;
    private static Logger log = LoggerFactory.getLogger(XmlUtils.class);

    public static <T> String toXml(T obj) {
        String xml = null;
        try {
            //XStream双下划线问题解决与CDATA标记同时的方案 zhanghui
            XStream xstream = new XStream(new XppDriver(new XmlFriendlyNameCoder("_-", "_")));
            xstream.processAnnotations(obj.getClass());
            xml = xstream.toXML(obj);
            xml = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"no\"?>" + System.getProperty("line.separator", "\n") + xml;;
        } catch (Exception e) {
            throw new RuntimeException("XML报文组装发生错误", e);
        }
        return xml;
    }

    public static <T> T toBean(String xmlStr, Class<T> cls) throws Exception {
//        log.info(xmlStr);
        try {
            XStream xstream = new XStream();
            xstream.ignoreUnknownElements();
            xstream.processAnnotations(cls);
            return (T) xstream.fromXML(xmlStr);
        } catch (Exception e) {
            throw new Exception("解析服务器数据错误", e);
        }
    }
}