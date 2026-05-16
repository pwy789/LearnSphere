package com.pwy.jobs;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.domain.AlipayTradeQueryModel;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.pwy.config.AlipayProperties;
import com.pwy.constants.RedisConstant;
import com.pwy.constants.XxlJobConstant;
import com.pwy.entity.pojo.Orders;
import com.pwy.enums.OrderStatusEnum;
import com.pwy.service.OrderService;
import com.pwy.service.PayService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
public class OrderQueryJob {

    @Resource
    private OrderService orderService;

    @Resource
    private AlipayClient alipayClient;

    @Resource(name = "stringRedisTemplate")
    private StringRedisTemplate redisTemplate;
    @Resource
    private AlipayProperties alipayProperties;

    @Resource
    private PayService payService;

    private AlipayTradeQueryRequest request;


    public void init() {
        request = new AlipayTradeQueryRequest();
        request.setReturnUrl(alipayProperties.getReturn_url());
        request.setNotifyUrl(alipayProperties.getNotify_url());
    }

    // 每3分钟执行一次定时任务,查询订单状态为待支付的订单
    @XxlJob(value = XxlJobConstant.OrderStatusQueryHandler, init = "init")
    public void queryPendingPayOrder() {
        Set<String> orderIds = redisTemplate.opsForZSet().range(RedisConstant.PENDING_PAYMENT_ZSET_KEY, 0, 99); //一次取出100条订单
        if (orderIds == null||orderIds.isEmpty()) return; //没有订单则结束执行
        List<String> removeIds=new ArrayList<>(); //应该删除的ids
        int shardIndex = XxlJobHelper.getShardIndex();//分片索引
        int shardTotal = XxlJobHelper.getShardTotal(); //分片总数
        //集群部署的时候进行分片查询
        if (shardTotal > 1) {
            orderIds = orderIds.stream().filter(i -> Long.parseLong(i) % shardTotal == shardIndex).collect(Collectors.toSet());
            if(orderIds.isEmpty()) return; //可能当前分片没有拿到订单
        }
        List<Orders> ordersList = orderService.listByIds(orderIds);
        for (Orders orders : ordersList) {
            Short status = orders.getStatus();
            if (!status.equals(OrderStatusEnum.PENDING_PAY.getCode())) {
                //只处理状态为待支付的订单
                removeIds.add(orders.getId());
                continue;
            }
            LocalDateTime createTime = orders.getCreateTime(); //订单的创建时间
            LocalDateTime orderTTL = createTime.plusMinutes(30); //订单的最大有效时间
            if (orderTTL.isBefore(LocalDateTime.now())) {
                //说明订单已经超时了
                orders.setStatus(OrderStatusEnum.ALREADY_CANCEL.getCode());
                orderService.updateById(orders);
                removeIds.add(orders.getId());
                continue;
            }
            //订单没超时
            AlipayTradeQueryModel model = new AlipayTradeQueryModel();
            model.setOutTradeNo(orders.getOrderNo());
            request.setBizModel(model);
            try {
                AlipayTradeQueryResponse response = alipayClient.execute(request);
                JSONObject json = JSONObject.parseObject(response.getBody());
                JSONObject alipayTradeQueryResponse = json.getJSONObject("alipay_trade_query_response");
                if (alipayTradeQueryResponse.getString("code").equals("40004") &&
                        alipayTradeQueryResponse.getString("sub_code").equals("ACQ.TRADE_NOT_EXIST")) {
                    //没有查询到订单，即用户还未支付,这里不用管
                    continue;
                }
                String trade_status = alipayTradeQueryResponse.getString("trade_status");
                if (trade_status.equals("TRADE_SUCCESS")) {
                    //说明订单已经支付了
                    String orderId = orders.getId(); //订单业务主键id
                    log.info("订单id为：{}的订单已经支付!", orderId);
                    // TODO: 2025-07-28 执行分布式事务
                    payService.orderPaySuccessHandle(orderId);
                    removeIds.add(orders.getId());
                }
            } catch (AlipayApiException e) {
                XxlJobHelper.handleFail("阿里订单查询接口调用异常");
                e.printStackTrace();
                log.info("记录日志：阿里订单查询接口调用异常");
            }

        }
        //执行完成，删除zSet中的元素
        if(!removeIds.isEmpty()){
            redisTemplate.opsForZSet().remove(RedisConstant.PENDING_PAYMENT_ZSET_KEY,removeIds.toArray());
        }
        XxlJobHelper.handleSuccess();
    }
}
