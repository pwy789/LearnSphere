package com.pwy;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.domain.AlipayTradeQueryModel;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.pwy.config.AlipayProperties;
import com.pwy.constants.RabbitMqConstant;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

@Slf4j
@SpringBootTest
public class OrderServiceTest {

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private RabbitTemplate rabbitTemplate;

   @Autowired
   private AlipayProperties alipayProperties;

    @Autowired
    private AlipayClient alipayClient;
    @Test
    void testRedisson(){
        System.out.println(redissonClient);
    }

    @Test
    void testRabbitMq(){
        System.out.println(rabbitTemplate.convertSendAndReceive(RabbitMqConstant.PENDING_PAYMENT_EXCHANGE,
                RabbitMqConstant.PENDING_PAYMENT_ROUTING_KEY,
                "hello"));
    }
    //测试发送一条过期消息
    @Test
    void testDlxMessage(){
        rabbitTemplate.convertAndSend(RabbitMqConstant.PENDING_PAYMENT_EXCHANGE,
                RabbitMqConstant.PENDING_PAYMENT_ROUTING_KEY,
                "hello",
                message -> {
                    message.getMessageProperties().setExpiration("30000"); //30s
                    return message;
                });
    }
    //再次去支付
    @Test
    void paymentAgain() throws AlipayApiException {

        AlipayTradePagePayRequest alipayRequest = new AlipayTradePagePayRequest();
// 设置订单号等相关参数
        String returnUrl = alipayProperties.getReturn_url();
        String notifyUrl = alipayProperties.getNotify_url();
    /*    AlipayTradePagePayModel model=new AlipayTradePagePayModel();
       model.setOutTradeNo("ORD202507301950399875300581372");
        model.setTotalAmount("88.80");
        model.setSubject("elasticsearch分布式搜索引擎课程概述");
        model.setProductCode("FAST_INSTANT_TRADE_PAY");
        model.setQrPayMode("2");
        alipayRequest.setBizModel(model);*/
        alipayRequest.setBizContent("{\"out_trade_no\":\"ORD202507301950399875300581379\",\"total_amount\":\"88.80\",\"subject\":\"Iphone6 16G\",\"body\":\"Iphone6 16G\",\"product_code\":\"FAST_INSTANT_TRADE_PAY\"}");
        alipayRequest.setReturnUrl(returnUrl);
        alipayRequest.setNotifyUrl(notifyUrl);
        try {
            AlipayTradePagePayResponse response = alipayClient.pageExecute(alipayRequest);
            // 这里的response.getBody()就是支付页面的HTML代码，可将其返回给前端展示，用户点击相关按钮即可进入支付页面
            System.out.println(response.getBody());
        } catch (AlipayApiException e) {
            e.printStackTrace();
        }
    }
    //查询订单状态
    @Test
    void testQueryOrderStatus() throws AlipayApiException {
        AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
        AlipayTradeQueryModel model = new AlipayTradeQueryModel();
        model.setOutTradeNo("ORD202508021951574702883340289");
        request.setBizModel(model);
        AlipayTradeQueryResponse response = alipayClient.execute(request);
        System.out.println("---------");
        System.out.println(response.getBody());
    }
    //生成支付页面
    @Test
    void testCreatePaymentPage() throws AlipayApiException {
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        AlipayTradePagePayModel model = new AlipayTradePagePayModel();
        model.setOutTradeNo("ORD202508021951576078380171265");
        model.setTotalAmount("88.80");
        model.setSubject("计算机视觉入门到项目实战");
        model.setProductCode("FAST_INSTANT_TRADE_PAY");
        request.setBizModel(model);
        AlipayTradePagePayResponse response = alipayClient.pageExecute(request, "POST");
        String pageRedirectionData = response.getBody();
        System.out.println(pageRedirectionData);
    }
    @Test //测试获取nacos的配置
    void getConfig(@Value(value = "${alipay.notify_url}") String URL){
        System.out.println(URL);
    }
}
