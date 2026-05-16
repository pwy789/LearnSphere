package com.pwy.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pwy.common.Result;
import com.pwy.entity.pojo.Orders;
import com.pwy.enums.OrderStatusEnum;
import com.pwy.repository.OrderRepository;
import com.pwy.service.OrderStatisticsSseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/order/orderStatistics")
public class OrderStatisticsController {
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderStatisticsSseService sseService;

    //渲染“本周收益”部分数据
    @GetMapping("/sysWeekIncome")
    public Result getSysWeekIncome(){
        List<Map<String, Object>> sysWeekIncomeStatistics = orderRepository.getSysWeekIncomeStatistics();
        Map<String, BigDecimal> weekIncomeMap = null;

        // 3. 遍历处理（空安全、不报错）
        if (sysWeekIncomeStatistics != null && !sysWeekIncomeStatistics.isEmpty()) {
            weekIncomeMap=new LinkedHashMap<>();
            for (Map<String, Object> map : sysWeekIncomeStatistics) {
                // 日期
                String day = String.valueOf(map.get("theDay"));

                // 金额（处理 null，自动转 0）
                BigDecimal totalAmount = map.get("totalAmount") == null
                        ? BigDecimal.ZERO
                        : new BigDecimal(map.get("totalAmount").toString());

                weekIncomeMap.put(day, totalAmount);
            }
        }
        // 4. 返回给前端
        return Result.success(weekIncomeMap);
    }
    //获取今日收益
    @GetMapping("/todayIncome")
    public Result getTodayIncome(){
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(23, 59, 59);
        LambdaQueryWrapper<Orders> lqw=new LambdaQueryWrapper<>();
        lqw.ge(Orders::getCreateTime,todayStart);
        lqw.le(Orders::getCreateTime,todayEnd);
        lqw.eq(Orders::getStatus, OrderStatusEnum.ALREADY_PAY.getCode());
        List<Orders> todayOrders = orderRepository.selectList(lqw);
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Orders order : todayOrders) {
            totalAmount=totalAmount.add(order.getPrice());
        }
        return Result.success(totalAmount);
    }
    //渲染“实时订单”部分数据，建立sse链接
    @GetMapping("/sse-connect")
    public SseEmitter sseConnect(){
          return sseService.connect();
    }

    //关闭sse连接
    @PostMapping("/sse-close")
    public void sseClose(){
        sseService.close();
    }
}
