package com.pwy.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.HashMap;
import java.util.Map;

@Service
public class EmailAsyncService {
    @Value(value = "${spring.mail.username}")
    private String from;

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine; // Thymeleaf模板引擎

    @Async(value = "emailExecutor")
    public void sendMessageAsync(String qqEmail,String name,String code) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
        helper.setFrom(from);
        helper.setTo(qqEmail);
        helper.setSubject("学成寰宇邮箱验证");
        //处理模版
        Context context = new Context();
        Map<String,Object> variables=new HashMap<>();
        variables.put("name",name);
        variables.put("captcha",code);
        context.setVariables(variables);
        String templateName = "email-template";
        String htmlContent = templateEngine.process(templateName,context);
        helper.setText(htmlContent,true);
        mailSender.send(mimeMessage);
    }
}
