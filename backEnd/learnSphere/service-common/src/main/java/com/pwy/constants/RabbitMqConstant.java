package com.pwy.constants;

public class RabbitMqConstant {
    //发布课程交换机
    public static final String PUBLISH_COURSE_EXCHANGE="publish.fanout";
    //发布课程队列
    public static final String PUBLISH_COURSE_QUEUE="publish.queue";
    //发布课程业务消费者重试次数耗尽后接收这条消息的死信交换机
    public static final String PUBLISH_RETRY_EXHAUST_EXCHANGE="error.publish.dlx";
    //发布课程业务消费者重试次数耗尽后绑定的交换机下的队列
    public static final String PUBLISH_RETRY_EXHAUST_QUEUE="error.publish.queue";
    //发布课程业务消费者重试次数耗尽后绑定的交换机的routingKey
    public static final String PUBLISH_RETRY_EXHAUST_KEY="errorForPublish";

    //将课程数据加入缓存交换机
    public static final String COURSE_TO_CACHE_EXCHANGE="course_to_cache.fanout";
    //将课程数据加入缓存队列
    public static final String COURSE_TO_CACHE_QUEUE="course_to_cache.queue";
    //待支付订单队列
    public static final String PENDING_PAYMENT_QUEUE="pending.payment.queue";
    //待支付订单交换机
    public static final String PENDING_PAYMENT_EXCHANGE="pending.payment.direct";
    //待支付订单交换机routingKey
    public static final String PENDING_PAYMENT_ROUTING_KEY="pending-payment";
    //待支付订单死信交换机(订单超时时进入此死信交换机)
    public static final String PAYMENT_TIMEOUT_EXCHANGE="payment.timeout.dlx";
    //待支付订单死信交换机绑定的队列
    public static final String PAYMENT_TIMEOUT_QUEUE="payment.timeout.queue";

    //自动批阅考试交换机
    public static final String AUTO_READ_OVER_EXAM_EXCHANGE="auto.readOver.fanout";
    //自动批阅考试队列
    public static final String AUTO_READ_OVER_EXAM_QUEUE="auto.readOver.queue";

    //实时订单交换机
    public static final String REAL_TIME_ORDERS_EXCHANGE="real_time_orders.fanout";
    //实时订单队列
    public static final String REAL_TIME_ORDERS_QUEUE="real_time_orders.queue";


}
