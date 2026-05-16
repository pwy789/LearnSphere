package com.pwy.feign;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pwy.clients.CourseClient;
import com.pwy.common.CustomException;
import com.pwy.common.Result;
import com.pwy.entity.CourseFeignVo;
import com.pwy.entity.OrderFeignVo;
import com.pwy.entity.dto.CreateOrderOption;
import com.pwy.entity.pojo.Orders;
import com.pwy.enums.PayWayEnum;
import com.pwy.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/feign/order")
public class OrderFeign {
     @Autowired
     private OrderService orderService;

     @Autowired
     private CourseClient courseClient;
    //根据订单号查询订单
    @GetMapping("/getByOrderNo")
    public OrderFeignVo getByOrderNo(@RequestParam("orderNo") String orderNo){
        LambdaQueryWrapper<Orders> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Orders::getOrderNo,orderNo);
        Orders orders = orderService.getOne(lqw);
        if(orders==null) return null;
        return BeanUtil.copyProperties(orders,OrderFeignVo.class);
    }
    //创建订单
    @PostMapping("/create")
    public Object createOrder(@RequestBody Map<String,Object> params){
        if(params==null) throw new RuntimeException("请提供订单创建参数!");
        String payWay = (String) params.get("payWay");
        if(payWay==null||payWay.equals("")) throw new CustomException("请选择支付方式!");
        if(!PayWayEnum.isPayWayLegal(payWay)) throw new CustomException("请选择合法的支付方式!");
        String courseId = (String) params.get("courseId");
        if(courseId==null||courseId.equals("")) throw new CustomException("请选择要购买的课程!");
        String studentId = (String) params.get("studentId");
        if(studentId==null) throw new CustomException("请选择购买人!");
        CourseFeignVo courseInfo = courseClient.getById(courseId);
        if(courseInfo==null) throw new CustomException("未找到该课程!");
        //开始创建订单
       CreateOrderOption coo=new CreateOrderOption();
        coo.setPayWay(payWay);
        coo.setCourseId(courseId);
        Result result = orderService.orderHandler(coo, courseInfo, studentId);
        if(result.getCode()<200||result.getCode()>=300) throw new CustomException(result.getMessage());
        //说明订单创建成功了
        Object paymentPage = result.getData(); //支付页面前端代码*/
        return Result.success(paymentPage,"订单创建成功!");
    }
    //根据订单号取消订单
    @PutMapping("/cancelByOrderNo")
    public Object cancelByOrderNo(@RequestParam("orderNo") String orderNo){
      LambdaQueryWrapper<Orders> lqw=new LambdaQueryWrapper<>();
      lqw.eq(Orders::getOrderNo,orderNo);
      String orderId = orderService.getOne(lqw).getId();
        return orderService.cancel(orderId);
    }


}
