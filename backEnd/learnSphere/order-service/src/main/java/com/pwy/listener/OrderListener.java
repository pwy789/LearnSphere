package com.pwy.listener;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.clients.CourseClient;
import com.pwy.clients.UserClient;
import com.pwy.constants.RabbitMqConstant;
import com.pwy.entity.pojo.Orders;
import com.pwy.entity.vo.OrderEventVo;
import com.pwy.enums.OrderStatusEnum;
import com.pwy.service.OrderService;
import com.pwy.service.OrderStatisticsSseService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

@Slf4j
@Component
public class OrderListener {

  @Resource
  private OrderService orderService;
  @Resource
  private OrderStatisticsSseService sseService;
  @Resource
  private CourseClient courseClient;
  @Resource
  private UserClient userClient;
  //处理超时的订单
  @RabbitListener(queues = RabbitMqConstant.PAYMENT_TIMEOUT_QUEUE)
    public void handleTimeOutOrder(String orderId){
      log.info("订单id为：{}的订单已超时取消",orderId);
    Orders orders = orderService.getById(orderId);
    if(orders==null||!orders.getStatus().equals(OrderStatusEnum.PENDING_PAY.getCode())){
      return;
    }
    //修改订单状态为已超时取消
    orders.setStatus(OrderStatusEnum.ALREADY_CANCEL.getCode());
    orderService.updateById(orders);
  }
  //监听订单事件
    @RabbitListener(queues = RabbitMqConstant.REAL_TIME_ORDERS_QUEUE)
    public void handleRealTimeOrders(OrderEventVo eventVo) throws IOException {
        String courseName = eventVo.getCourseName();
        if(StringUtils.isBlank(courseName)){
            //获取课程名称
             courseName = courseClient.getById(eventVo.getCourseId()).getName();
             eventVo.setCourseName(courseName);
        }
        String userName = eventVo.getUserName();
        if(StringUtils.isBlank(userName)){
            //获取用户名
            String nickname = userClient.getStudentById(eventVo.getUserId()).getNickname();
            eventVo.setUserName(nickname);
        }
        SseEmitter sseInstance = sseService.get();
        if(sseInstance!=null){
            sseInstance.send(SseEmitter.event().name("orderFlow").data(eventVo).build());
        }
    }
}
