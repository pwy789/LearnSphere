package com.pwy.tools;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.clients.CourseClient;
import com.pwy.clients.OrderClient;
import com.pwy.common.CustomException;
import com.pwy.constants.RedisConstant;
import com.pwy.entity.CourseFeignVo;
import com.pwy.entity.OrderFeignVo;
import com.pwy.entity.vo.OrderAIVo;
import com.pwy.enums.OrderStatusEnum;
import com.pwy.enums.PayWayEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class OrdersTools {
    @Autowired
    private OrderClient orderClient;

    @Autowired
    private StringRedisTemplate redisTemplate;


    @Value(value = "${natapp.URL}")
    private String ORDER_PAYMENT_PAGE_OBTAIN_DOMAIN; //获取订单支付页面的域名

    @Autowired
    private CourseClient courseClient;
    @Tool(description = "查询订单,请将所有相关数据都进行返回,值为null的不返回")
    public OrderAIVo getOrderByOrderNo(@ToolParam(description = "订单号") String orderNo){
        OrderFeignVo orders = orderClient.getByOrderNo(orderNo);
        if(orders==null||orders.getIsDel()==1) return null;
        OrderAIVo result = BeanUtil.copyProperties(orders, OrderAIVo.class, "payWay");
        Short status = orders.getStatus();
        result.setOrderStatus(OrderStatusEnum.getName(status));
        result.setPayWay(PayWayEnum.getDesc(orders.getPayWay()));
        String courseId = orders.getCourseId();
        CourseFeignVo course = courseClient.getById(courseId);
        result.setCourseName(course.getName());
        return result;
    }
    @Tool(description = "获取当前的时间")
    public String getNow(){
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm"));
    }

    @Tool(description = "购买课程,创建订单。必须先调用searchCourses方法获取到用户想要购买的课程id，不允许编造一个。返回一个支付url链接")
    public String createOrder(@ToolParam(description = "支付方式,务必询问用户的支付方式") PayWayEnum payWay,
                            @ToolParam(description = "需要购买的课程id,请先调用searchCourses方法获取到用户想要购买的课程id") String courseId,
                            @ToolParam(description = "学生id") String studentId)
    {
        Map<String,Object> params=new HashMap<>();
        params.put("payWay",payWay.getWay());
        params.put("courseId",courseId);
        params.put("studentId", studentId);
        try {
            LinkedHashMap<String,Object> Result = (LinkedHashMap<String, Object>) orderClient.createOrder(params);
            int code =(int) Result.get("code");
            if(code<200||code>=300){
                //说明执行失败
                String  ErrorMessage= (String)Result.get("message");
                throw new CustomException(ErrorMessage);
            }
            //说明订单创建成功
            String paymentPage =(String) Result.get("data"); //订单支付前端页面
            //生成一个唯一id与该支付页面绑定存入redis中
            String idStr = IdWorker.getIdStr();
            redisTemplate.opsForValue().set(
                    RedisConstant.ORDER_PAYMENTPAGE_KEY_PRE+idStr,
                    paymentPage,
                    RedisConstant.ORDER_PAYMENTPAGE_KEY_TTL,
                    TimeUnit.MINUTES
            );
            //返回一个接口地址给大模型，大模型将这个接口返回给前端，前端点击后跳转至订单支付页
            //使用a标签进行包裹
            return ORDER_PAYMENT_PAGE_OBTAIN_DOMAIN+"/order/payment/obtain"+"?token="+idStr;
        }catch (Exception e){
            e.printStackTrace();
            throw new CustomException(e.getMessage());
        }
    }
    @Tool(description = "取消订单,调用前必须询问用户订单号")
    public Object cancel(@ToolParam(description = "订单号") String orderNo){
        if(StringUtils.isBlank(orderNo)) throw new CustomException("请提供订单号");
        LinkedHashMap<String,Object> Result= (LinkedHashMap<String, Object>) orderClient.cancelByOrderNo(orderNo);
        int code =(int) Result.get("code");
        if(code<200||code>=300){
            //说明执行失败
            String  ErrorMessage= (String)Result.get("message");
            throw new CustomException(ErrorMessage);
        }
        return Result.get("message");
    }

}
