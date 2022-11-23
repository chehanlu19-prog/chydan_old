package com.sunyard.woopay.service.message.util;

import com.sunyard.woopay.common.core.util.MapUtils;
import org.apache.commons.lang.ArrayUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.io.File;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Description 邮件发送相关工具
 * @Author zebra
 * @Date 2018/6/27 9:58
 * @Version 1.0
 */
@Component
public class MailUtils {

	/**
	 * 设置smtp服务器
	 */
	private static String HOST_NAME;

	/**
	 * 设置端口
	 */
	private static int HOST_PORT;

	/**
	 * 系统管理员
	 */
	private static String USER_NAME;

	/**
	 * 设置密码
	 */
	private static String PASS_WORD;


	/**
	 * smtp服务器
	 */
	@Value("${email.hostName}")
	public void setHostName(String hostName){
		MailUtils.HOST_NAME = hostName;
	}

	/**
	 * smtp服务器端口
	 */
	@Value("${email.port}")
	public void setHostName(int port){
		MailUtils.HOST_PORT = port;
	}


	/**
	 * 发件人邮箱
	 */
	@Value("${email.userName}")
	public void setUserName(String userName){
		MailUtils.USER_NAME = userName;
	}

	/**
	 * 发件人邮箱密码
	 */
	@Value("${email.password}")
	public void setPassword(String password){
		MailUtils.PASS_WORD = password;
	}

    /**
     * 发送普通文本
     *
     * @param mailMessage 邮件内容
     * @param from        发件人
     * @param password    密码
     * @param stmp        smtp服务器
     * @return void
     * @author zebra
     * @date 2018/8/2 10:09
     */
    public static void sendText(SimpleMailMessage mailMessage, String from, String password, String stmp) {
        JavaMailSenderImpl sender = getSender(from, password, stmp);
        sender.send(mailMessage);
    }

    /**
     * 管理员发送普通文本邮件至多个收件人
     *
     * @param subject 主题
     * @param text    内容
     * @param to      收件人
     * @return void
     * @author zebra
     * @date 2018/8/2 10:11
     */
    public static void sendText(String subject, String text, String... to) {
        SimpleMailMessage mail = createMsg(USER_NAME, subject, text, to);
        sendText(mail, USER_NAME, PASS_WORD, HOST_NAME);
    }

    /**
     * 指定发件人发送普通文本邮件至多个收件人
     *
     * @param from     发件人
     * @param password 密码
     * @param stmp     stmp服务器
     * @param subject  主题
     * @param text     内容
     * @param to       收件人
     * @return void
     * @author zebra
     * @date 2018/8/2 10:13
     */
    public static void sendText(String from, String password, String stmp, String subject, String text, String... to) {
        SimpleMailMessage mail = createMsg(from, subject, text, to);
        sendText(mail, from, password, stmp);
    }

    /**
     * 管理员发送普通文本邮件至多个收件人并抄送多人
     *
     * @param subject 主题
     * @param text    文本
     * @param cc      抄送人
     * @param bcc     密送人
     * @param to      收件人
     * @return void
     * @author zebra
     * @date 2018/8/2 10:15
     */
    public static void sendText(String subject, String text, String[] cc, String[] bcc, String... to) {
        SimpleMailMessage mail = createMsg(USER_NAME, subject, text, to);
        // 抄送列表
        mail.setCc(cc);
        // 添加密送列表
        mail.setBcc(bcc);
        sendText(mail, USER_NAME, PASS_WORD, HOST_NAME);
    }

    /**
     * 指定发件人发送普通文本邮件至多个收件人并抄送多人
     *
     * @param subject  主题
     * @param text     内容
     * @param cc       抄送人
     * @param to       收件人
     * @return void
     * @author zebra
     * @date 2018/8/2 10:15
     */
    public static void sendText( String subject, String text,String[] to, String[] cc) {
        SimpleMailMessage mail = createMsg(USER_NAME, subject, text, to);
        // 抄送列表
        mail.setCc(cc);
		sendText(mail, USER_NAME, PASS_WORD, HOST_NAME);
    }

    /**
     * 创建邮件消息
     *
     * @param from    发件人
     * @param subject 主题
     * @param text    内容
     * @param to      收件人
     * @return org.springframework.mail.SimpleMailMessage
     * @author zebra
     * @date 2018/8/2 10:16
     */
    private static SimpleMailMessage createMsg(String from, String subject, String text, String... to) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(from);
        mail.setSubject(subject);
        mail.setText(text);
        mail.setTo(to);
        return mail;
    }

    /**
     * 管理员发送html邮件至多个收件人
     *
     * @param subject 主题
     * @param text    内容
     * @param to      收件人
     * @return void
     * @author zebra
     * @date 2018/8/2 10:17
     */
    public static void sendHtml(String subject, String text, String... to) {
        JavaMailSenderImpl sender = getSender(USER_NAME, PASS_WORD, HOST_NAME);
        MimeMessage mimeMessage = sender.createMimeMessage();
        createMsgHelper(mimeMessage, USER_NAME, subject, text, to);
        sender.send(mimeMessage);
    }

    /**
     * 指定发件人发送html邮件至多个收件人
     *
     * @param from     发件人
     * @param password 密码
     * @param stmp     stmp服务器
     * @param subject  主题
     * @param text     内容
     * @param to       收件人
     * @return void
     * @author zebra
     * @date 2018/8/2 10:17
     */
    public static void sendHtml(String from, String password, String stmp, String subject, String text, String... to) {
        JavaMailSenderImpl sender = getSender(from, password, stmp);
        MimeMessage mimeMessage = sender.createMimeMessage();
        createMsgHelper(mimeMessage, from, subject, text, to);
        sender.send(mimeMessage);
    }

    /**
     * 管理员发送html邮件至多人，可选抄送，可选密送，可选背景图片，可选附件
     *
     * @param subject         主题
     * @param text            内容
     * @param imgFiles        背景图片
     * @param attachmentFiles 附件
     * @param cc              抄送人
     * @param bcc             密送人
     * @param to              收件人
     * @return void
     * @author zebra
     * @date 2018/8/2 10:18
     */
    public static void sendHtml(String subject, String text, Map<String, File> imgFiles, Map<String, File> attachmentFiles, String[] cc, String[] bcc, String... to) {
        JavaMailSenderImpl sender = getSender(USER_NAME, PASS_WORD, HOST_NAME);
        MimeMessage mimeMessage = sender.createMimeMessage();
        MimeMessageHelper messageHelper = createMsgHelper(mimeMessage, USER_NAME, subject, text, to);
        // 设置可选项
        setOptions(messageHelper, imgFiles, attachmentFiles, cc, bcc);
        sender.send(mimeMessage);
    }

    /**
     * 指定发送者发送html邮件至多人，可选抄送，可选密送，可选背景图片，可选附件
     *
     * @param from            发件人
     * @param password        密码
     * @param stmp            stmp服务器
     * @param subject         主题
     * @param text            内容
     * @param imgFiles        背景图片
     * @param attachmentFiles 附件
     * @param cc              抄送人
     * @param bcc             密送人
     * @param to              收件人
     * @return void
     * @author zebra
     * @date 2018/8/2 10:19
     */
    public static void sendHtml(String from, String password, String stmp, String subject, String text, Map<String, File> imgFiles, Map<String, File> attachmentFiles, String[] cc, String[] bcc, String... to) {
        JavaMailSenderImpl sender = getSender(from, password, stmp);
        MimeMessage mimeMessage = sender.createMimeMessage();
        MimeMessageHelper messageHelper = createMsgHelper(mimeMessage, from, subject, text, to);
        // 设置可选项
        setOptions(messageHelper, imgFiles, attachmentFiles, cc, bcc);
        sender.send(mimeMessage);
    }

    /**
     * 设置可选项
     *
     * @param messageHelper   邮件
     * @param imgFiles        背景图片
     * @param attachmentFiles 附件
     * @param cc              抄送人
     * @param bcc             密送人
     * @return void
     * @author zebra
     * @date 2018/8/2 10:20
     */
    private static void setOptions(MimeMessageHelper messageHelper, Map<String, File> imgFiles, Map<String, File> attachmentFiles, String[] cc, String[] bcc) {
        if (MapUtils.isNotEmpty(imgFiles)) {
            // 添加资源
            addInline(messageHelper, imgFiles);
        }
        if (MapUtils.isNotEmpty(attachmentFiles)) {
            // 添加附件
            addAttachment(messageHelper, attachmentFiles);
        }
        try {
            if (ArrayUtils.isNotEmpty(cc)) {
                messageHelper.setCc(cc);
            }
            if (ArrayUtils.isNotEmpty(bcc)) {
                messageHelper.setBcc(bcc);
            }
        } catch (MessagingException e) {
            throw new RuntimeException("add cc or bcc to mail error:", e);
        }
    }

    /**
     * 添加附件
     *
     * @param messageHelper   邮件
     * @param attachmentFiles 附件
     * @return void
     * @author zebra
     * @date 2018/8/2 10:21
     */
    private static void addAttachment(MimeMessageHelper messageHelper, Map<String, File> attachmentFiles) {
        try {
            for (String attachmentFileName : attachmentFiles.keySet()) {
                messageHelper.addAttachment(attachmentFileName, attachmentFiles.get(attachmentFileName));
            }
        } catch (MessagingException e) {
            throw new RuntimeException("add attachment file to mail error:", e);
        }
    }

    /**
     * 添加邮件引用资源
     *
     * @param messageHelper 邮件
     * @param imgFiles      引入资源背景图片
     * @return void
     * @author zebra
     * @date 2018/8/2 10:21
     */
    private static void addInline(MimeMessageHelper messageHelper, Map<String, File> imgFiles) {
        try {
            for (String imgId : imgFiles.keySet()) {
                messageHelper.addInline(imgId, imgFiles.get(imgId));
            }
        } catch (MessagingException e) {
            throw new RuntimeException("add source to mail error:", e);
        }
    }

    /**
     * 创建Html邮件消息
     *
     * @param mimeMessage 邮件消息
     * @param from        发件人
     * @param subject     主题
     * @param text        内容
     * @param to          收件人
     * @return org.springframework.mail.javamail.MimeMessageHelper
     * @author zebra
     * @date 2018/8/2 10:22
     */
    private static MimeMessageHelper createMsgHelper(MimeMessage mimeMessage, String from, String subject, String text, String[] to) {
        MimeMessageHelper messageHelper = null;
        try {
            messageHelper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            // 设置发件人Email
            messageHelper.setFrom(from);
            // 设置邮件主题
            messageHelper.setSubject(subject);
            // 设置邮件主题内容
            messageHelper.setText(text, true);
            // 设定收件人Email
            messageHelper.setTo(to);
        } catch (MessagingException e) {
            throw new RuntimeException("set mail field error", e);
        }
        return messageHelper;
    }

    /**
     * 获取sender实现
     *
     * @param from     发件人
     * @param password 密码
     * @param stmp     stmp服务器
     * @return org.springframework.mail.javamail.JavaMailSenderImpl
     * @author zebra
     * @date 2018/8/2 10:23
     */
    public static JavaMailSenderImpl getSender(String from, String password, String stmp) {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(stmp);
        Properties properties = new Properties();
        properties.setProperty("mail.smtp.auth", "true");
        properties.setProperty("mail.smtp.timeout", "25000");
		properties.setProperty("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
		properties.put("mail.smtp.socketFactory.port", MailUtils.HOST_PORT);
		properties.put("mail.smtp.port", MailUtils.HOST_PORT);
        sender.setJavaMailProperties(properties);
        sender.setUsername(from);
        sender.setPassword(password);
        sender.setPort(MailUtils.HOST_PORT);
        return sender;
    }

    /**
     * 判断邮箱地址合法性
     *
     * @param emailAddress 邮箱地址
     * @return boolean
     * @author zebra
     * @date 2018/9/10 14:57
     */
    public static boolean emailAddressIsLegal(String emailAddress) {
        //判断邮箱地址的合法性
        String pattern1 = "^([a-z0-9A-Z]+[-|\\.]?)+[a-z0-9A-Z]@([a-z0-9A-Z]+(-[a-z0-9A-Z]+)?\\.)+[a-zA-Z]{2,}$";
        Pattern pattern = Pattern.compile(pattern1);
        Matcher mat = pattern.matcher(emailAddress);
        return mat.find();
    }
}
