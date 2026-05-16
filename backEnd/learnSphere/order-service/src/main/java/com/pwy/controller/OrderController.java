package com.pwy.controller;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.authorization.LearnSphereAuthorize;
import com.pwy.clients.CourseClient;
import com.pwy.common.PaginationRequest;
import com.pwy.common.Result;
import com.pwy.constants.RedisConstant;
import com.pwy.entity.CourseFeignVo;
import com.pwy.entity.dto.CreateOrderOption;
import com.pwy.entity.dto.OrderQueryAdminDto;
import com.pwy.entity.dto.OrderQueryDto;
import com.pwy.entity.dto.RefundDto;
import com.pwy.enums.OrderStatusEnum;
import com.pwy.enums.PayWayEnum;
import com.pwy.service.OrderService;
import com.pwy.utils.SecurityContext;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    private final StringRedisTemplate redisTemplate;
    //防止重复创建订单脚本
    private static final DefaultRedisScript<Long> ORDER_CREATE_SCRIPT;

    private final CourseClient courseClient;

    static {
        ORDER_CREATE_SCRIPT=new DefaultRedisScript<>();
        ORDER_CREATE_SCRIPT.setResultType(Long.class);
        ORDER_CREATE_SCRIPT.setLocation(new ClassPathResource("Order-Create.lua"));
    }

    //确认订单接口
    @GetMapping("/confirmOrder")
    public Result confirmOrder(@RequestParam("courseId") String courseId){
        return orderService.confirmOrder(courseId);
    }
    @LearnSphereAuthorize(authorities = "order:create")
    //创建订单
    @PostMapping("/create")
    public Result createOrder(@RequestBody CreateOrderOption option){
        String payWay = option.getPayWay();
        if(!PayWayEnum.isPayWayLegal(payWay)){
            return Result.error("支付方式不合法!");
        }
        String identityToken = option.getIdentityToken();
        if(StringUtils.isBlank(identityToken)){
            return Result.error("您没有订单创建凭证!");
        }
        String key= RedisConstant.ORDER_IDENTITY_KEY_PRE+identityToken;
        Long executeRes = redisTemplate.execute(ORDER_CREATE_SCRIPT, Collections.singletonList(key));
        if(executeRes==0){
            return Result.error("订单资源变更,请重新操作!");
        }
        String courseId = option.getCourseId();
        CourseFeignVo course = courseClient.getById(courseId);
        String studentId = SecurityContext.getUser().getId();
        return orderService.orderHandler(option,course,studentId);
    }
   //分页获取订单数据
   @PostMapping("/listForStudent")
   public Result getOrderData(@RequestBody PaginationRequest<OrderQueryDto> condition){
       Short status = condition.getCondition().getStatus();
       if (status!=null&&!OrderStatusEnum.checkLegal(status)) {
           return Result.error("订单状态值不合法!");
       }
       LocalDate endTime = condition.getCondition().getEndTime();
       LocalDate startTime = condition.getCondition().getStartTime();
       if(startTime!=null&&endTime!=null&&startTime.isAfter(endTime)) return Result.error("起始时间应大于结束时间!");
       return orderService.getOrderData(condition);
   }
   //删除订单
    @DeleteMapping("/delete/{orderId}")
    public Result deleteOrder(@PathVariable("orderId") String orderId){
        return orderService.deleteOrder(orderId);
    }
    @LearnSphereAuthorize(authorities = "order:del")
    //批量逻辑删除订单数据
    @DeleteMapping("/batchDel")
    public Result batchDelOrders(@RequestBody Map<String,String[]> dto){
        String[] orderIds= dto.get("orderIds");
        if(orderIds==null||orderIds.length==0) return Result.error("请选择要删除的订单!");
        return orderService.batchDelOrders(orderIds);
    }
    @LearnSphereAuthorize(authorities = "order:cancel")
    //取消订单
    @PostMapping("/cancel")
    public Result cancel(@RequestBody Map<String,String> params){
        String orderId = params.get("orderId");
        if(orderId==null) return Result.error("请选择要取消的订单!");
        return orderService.cancel(orderId);
    }
    @LearnSphereAuthorize(authorities = "order:refund")
    //申请退款
    @PostMapping("/refund")
    public Result refund(@RequestBody RefundDto refundDto){

        return orderService.refund(refundDto);
    }
    //用户在我的订单页面中去支付未完成的订单
    @PostMapping("/goPay")
    public Result goPay(@RequestBody Map<String,Object> params){
        String orderId = (String) params.get("orderId");
        if(orderId==null) return Result.error("请选择要支付的订单!");
        return orderService.goPay(orderId);
    }
    //获取订单支付页
    @GetMapping("/payment/obtain")
    public void obtainPayment(@RequestParam("token") String token, HttpServletResponse response) throws IOException {
         if(StringUtils.isBlank(token)){
             response.setContentType("text/plain;charset=UTF-8");
             response.getWriter().print("无申请令牌，获取支付页失败！");
             return;
         }
        String paymentPage = redisTemplate.opsForValue().get(RedisConstant.ORDER_PAYMENTPAGE_KEY_PRE + token); //支付页
        if (StringUtils.isBlank(paymentPage)) {
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().print("链接已失效，请前往个人中心手动处理");
            return;
        }
        response.setContentType("text/html;charset=UTF-8"); // 指定 MIME 类型为 HTML
        response.setCharacterEncoding(StandardCharsets.UTF_8.name()); // 防止中文乱码
        response.setStatus(HttpServletResponse.SC_OK);
        // 将 HTML 代码写入响应流，返回给浏览器
        response.getWriter().write(paymentPage);
        response.getWriter().flush();
    }
    //管理员查询订单数据
    @PostMapping("/listForAdmin")
    public Result listForAdmin(@RequestBody PaginationRequest<OrderQueryAdminDto> dto){
      return orderService.listForAdmin(dto);
    }
    //今日订单
    @GetMapping("/today/orders")
    public Result getTodayOrders(){
        return orderService.getTodayOrders();
    }
}
