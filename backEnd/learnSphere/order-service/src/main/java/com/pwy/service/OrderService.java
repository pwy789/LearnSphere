package com.pwy.service;

import com.alipay.api.AlipayApiException;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.common.PaginationRequest;
import com.pwy.common.Result;
import com.pwy.entity.CourseFeignVo;
import com.pwy.entity.dto.CreateOrderOption;
import com.pwy.entity.dto.OrderQueryAdminDto;
import com.pwy.entity.dto.OrderQueryDto;
import com.pwy.entity.dto.RefundDto;
import com.pwy.entity.pojo.Orders;

public interface OrderService extends IService<Orders> {
    Result confirmOrder(String courseId);

    Result orderHandler(CreateOrderOption option, CourseFeignVo course,String studentId);

//    String createOrderAndPaymentPage(CourseFeignVo course, String payWay,String studentId) throws AlipayApiException;

     String createPaymentPage(CourseFeignVo course, Orders order) throws AlipayApiException;

    Result getOrderData(PaginationRequest<OrderQueryDto> condition);

    Result batchDelOrders(String[] orderIds);

    Result cancel(String orderId);

    Result refund(RefundDto refundDto);

    void refundHandle(RefundDto refundDto);

    Result goPay(String orderId);

    Orders createOrder(CourseFeignVo course, String payWay, String studentId);

    Result listForAdmin(PaginationRequest<OrderQueryAdminDto> dto);

    Result deleteOrder(String orderId);

    Result getTodayOrders();
}

