package com.pwy.service.impl;

import com.pwy.clients.CourseClient;
import com.pwy.clients.LearnClient;
import com.pwy.common.CustomException;
import com.pwy.constants.RabbitMqConstant;
import com.pwy.constants.RedisConstant;
import com.pwy.entity.ToMyCourseDto;
import com.pwy.entity.pojo.Orders;
import com.pwy.entity.vo.OrderEventVo;
import com.pwy.enums.OrderEventEnum;
import com.pwy.enums.OrderStatusEnum;
import com.pwy.service.OrderService;
import com.pwy.service.PayService;
import io.seata.spring.annotation.GlobalTransactional;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;
@Slf4j
@Service
@RequiredArgsConstructor
public class PayServiceImpl implements PayService {


    private final OrderService orderService;

    private final LearnClient learnClient;

    private final CourseClient courseClient;

    private final RedissonClient redissonClient;
    @Resource
    @Lazy
    private PayService payService;

    @Resource
    private RabbitTemplate rabbitTemplate;

    @Override
    public void orderPaySuccessHandle(String OrderId){
        String lockKey= RedisConstant.ORDER_PAY_SUCCESS_LOCK_PRE+OrderId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            //这里使用锁是为了防止定时任务那里也执行到这个方法导致并发执行
            if(lock.tryLock(50, TimeUnit.MILLISECONDS)){
                payService.execute(OrderId);
            }
        }catch (InterruptedException e){
            e.printStackTrace();
        }finally {
            if(lock.isHeldByCurrentThread()){
                lock.unlock();
            }
        }
    }
    //分布式事务起点
    @GlobalTransactional
    public void execute(String orderId) {
        try {
            // TODO: 2025-07-28 将订单状态修改为已支付
            Orders myOrder = orderService.getById(orderId);
            if(myOrder.getStatus().equals(OrderStatusEnum.ALREADY_PAY.getCode())) return; //说明已经执行过一次了
            myOrder.setStatus(OrderStatusEnum.ALREADY_PAY.getCode());
            myOrder.setPayTime(LocalDateTime.now());
            orderService.updateById(myOrder);
            // TODO：2025-07-28 将该课程添加至”我的课程“中
            String courseId = myOrder.getCourseId();
            learnClient.addToWarehouse(new ToMyCourseDto(courseId,myOrder.getStudentId()));//
            // TODO: 2025-07-28 修改课程的参与人数(+1)
            courseClient.joinNumberChange(courseId,1);
            //发送订单事件（实时订单展示）
            OrderEventVo orderEventVo = new OrderEventVo();
            orderEventVo.setOrderId(orderId);
            orderEventVo.setOrderNo(myOrder.getOrderNo());
            orderEventVo.setCourseId(courseId);
            orderEventVo.setPrice(myOrder.getPrice().longValue());
            orderEventVo.setUserId(myOrder.getStudentId());
            orderEventVo.setOperation(OrderEventEnum.PAYMENT_COMPLETED.getDesc());
            rabbitTemplate.convertAndSend(RabbitMqConstant.REAL_TIME_ORDERS_EXCHANGE,
                    "",orderEventVo);
        }catch (Exception e){
            log.info("订单状态修改以及课程入库执行失败,人工处理");
            throw new CustomException("继续向上抛出异常，进行回滚");
        }

    }
}
