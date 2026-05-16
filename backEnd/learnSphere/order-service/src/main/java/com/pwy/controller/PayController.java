package com.pwy.controller;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.alipay.api.AlipayApiException;
import com.alipay.api.internal.util.AlipaySignature;
import com.pwy.common.CustomException;
import com.pwy.config.AlipayProperties;
import com.pwy.entity.dto.AliPaySuccessParams;
import com.pwy.service.PayService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.util.Map;


@Slf4j
@RestController
@RequestMapping("/order/pay")
@AllArgsConstructor
public class PayController {

  private AlipayProperties alipayProperties;

  private PayService payService;

    //用户支付完成后，阿里客户端异步调用的接口
   @PostMapping("/notify")
    public String toSuccessPageCallback(@RequestParam Map<String, String> paramsMap) {
       log.info("接收到支付宝异步回调");
      //验签
       try {
           boolean isAliPost = AlipaySignature.rsaCheckV1(paramsMap, alipayProperties.getAlipay_public_key(), alipayProperties.getCharset(), alipayProperties.getSign_type());
           if(!isAliPost){
               //验签不通过，说明不是支付宝发来的请求，忽略掉
               return "fail";
           }
       }catch (AlipayApiException e){
           e.printStackTrace();
           throw new CustomException("验签不通过!");
       }

       AliPaySuccessParams params = BeanUtil.mapToBean(paramsMap, AliPaySuccessParams.class, false, CopyOptions.create());
       String trade_status = params.getTrade_status(); //订单状态
       if(!trade_status.equals("TRADE_SUCCESS")&&!trade_status.equals("TRADE_FINISHED")){
           return "fail";
       }
       //支付成功,执行分布式事务
       payService.orderPaySuccessHandle(params.getPassback_params());
    return "success";
   }
    //用户支付宝支付成功后,阿里客户端同步调用的接口,即当前网页会跳转到我指定的url或者是视图
    @GetMapping("/return/toSuccess")
    public void returnToSuccess(HttpServletResponse response) throws IOException {
        response.sendRedirect("http://localhost:5175/course");
    }
}
