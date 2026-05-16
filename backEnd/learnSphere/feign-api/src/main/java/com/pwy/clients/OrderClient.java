package com.pwy.clients;

import com.pwy.entity.OrderFeignVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(value = "OrderService",path = "/feign/order")
public interface OrderClient {
    //根据订单号查询订单
    @GetMapping("/getByOrderNo")
    OrderFeignVo getByOrderNo(@RequestParam("orderNo") String orderNo);
    //创建订单
    @PostMapping("/create")
    Object createOrder(@RequestBody Map<String,Object> params);
    @PutMapping("/cancelByOrderNo")
    Object cancelByOrderNo(@RequestParam("orderNo") String orderNo);
}
