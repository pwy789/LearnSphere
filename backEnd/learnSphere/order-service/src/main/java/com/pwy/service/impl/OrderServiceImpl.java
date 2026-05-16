package com.pwy.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.json.JSONUtil;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.domain.AlipayTradeCloseModel;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.domain.AlipayTradeRefundModel;
import com.alipay.api.domain.GoodsDetail;
import com.alipay.api.request.AlipayTradeCloseRequest;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeRefundRequest;
import com.alipay.api.response.AlipayTradeCloseResponse;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.alipay.api.response.AlipayTradeRefundResponse;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.clients.CourseClient;
import com.pwy.clients.LearnClient;
import com.pwy.clients.UserClient;
import com.pwy.common.CustomException;
import com.pwy.common.PaginationRequest;
import com.pwy.common.PaginationResult;
import com.pwy.common.Result;
import com.pwy.config.AlipayProperties;
import com.pwy.constants.RabbitMqConstant;
import com.pwy.constants.RedisConstant;
import com.pwy.entity.CourseFeignVo;
import com.pwy.entity.CourseToCache;
import com.pwy.entity.StudentVo;
import com.pwy.entity.dto.CreateOrderOption;
import com.pwy.entity.dto.OrderQueryAdminDto;
import com.pwy.entity.dto.OrderQueryDto;
import com.pwy.entity.dto.RefundDto;
import com.pwy.entity.pojo.Orders;
import com.pwy.entity.TeacherVo;
import com.pwy.entity.vo.CourseConfirmOrder;
import com.pwy.entity.vo.OrderEventVo;
import com.pwy.entity.vo.OrderQueryForAdmin;
import com.pwy.entity.vo.OrderQueryForStudent;
import com.pwy.enums.OrderEventEnum;
import com.pwy.enums.OrderStatusEnum;
import com.pwy.enums.PayWayEnum;
import com.pwy.repository.OrderRepository;
import com.pwy.service.OrderService;
import com.pwy.utils.SecurityContext;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.aop.framework.AopContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderRepository, Orders> implements OrderService {

    private final CourseClient courseClient;

    private final UserClient userClient;

    private final StringRedisTemplate redisTemplate;

    private final AlipayProperties alipayProperties;

    private final AlipayClient alipayClient;

    private final LearnClient learnClient;

    private final RedissonClient redissonClient;

    private final RabbitTemplate rabbitTemplate;

    private static final DefaultRedisScript<Long> ORDER_CREATE_UNLOCK_SCRIPT;

    static {
        ORDER_CREATE_UNLOCK_SCRIPT=new DefaultRedisScript<>();
        ORDER_CREATE_UNLOCK_SCRIPT.setLocation(new ClassPathResource("Order-Create-Unlock.lua"));
        ORDER_CREATE_UNLOCK_SCRIPT.setResultType(Long.class);
    }

    @Override
    public Result confirmOrder(String courseId) {
        CourseConfirmOrder cco;
        //查询缓存中是否存在
        String courseInfoInCache = redisTemplate.opsForValue().get(RedisConstant.COURSE_DETAIL_KEY_PRE + courseId);
        if(courseInfoInCache!=null){
             cco = BeanUtil.copyProperties(JSONUtil.toBean(courseInfoInCache, CourseToCache.class), CourseConfirmOrder.class);
        }else {
            CourseFeignVo course = courseClient.getById(courseId);
            if(course==null){
                return Result.error("没有这个课程!");
            }
            TeacherVo teacher = userClient.getTeacherById(course.getTeacherId());
            cco = BeanUtil.copyProperties(course, CourseConfirmOrder.class);
            cco.setTeacherName(teacher.getName());
            cco.setSchool(teacher.getSchool());
        }
        Map<String,Object> result=new HashMap<>();
        String studentId = SecurityContext.getUser().getId();
        boolean isHaveCourse = learnClient.isHaveCourse(studentId, courseId);
        if(isHaveCourse){
            //该学生已经有这个课程,就不返回token凭证了,不让他去创建订单
            result.put("courseInfo",cco);
            result.put("total",cco.getPrice()); //这里只购买一件商品,因此该商品的价格就是订单的总价
            return Result.success(result);
        }
        //生成订单创建凭证token(设置有效期为30分钟)
        String identityToken = UUID.randomUUID().toString(true);
        redisTemplate.opsForValue().set(RedisConstant.ORDER_IDENTITY_KEY_PRE+identityToken,"0",RedisConstant.ORDER_IDENTITY_KEY_TTL, TimeUnit.MINUTES);
        result.put("identityToken",identityToken);
        result.put("courseInfo",cco);
        result.put("total",cco.getPrice()); //这里只购买一件商品,因此该商品的价格就是订单的总价
        return Result.success(result);
    }
    @Override
    public Result orderHandler(CreateOrderOption option, CourseFeignVo course,String studentId) {
        if(course==null) return Result.error("课程不存在!");
        BigDecimal price = course.getPrice();
        if(price==null) return Result.error("该课程为免费课程，创建订单失败!");
        LocalDateTime startTime = course.getStartTime();
        if(startTime.isAfter(LocalDateTime.now())) return Result.error("课程暂未开发,不允许购买!");
        String courseId = course.getId();
        boolean haveCourse = learnClient.isHaveCourse(studentId, courseId);
        if(haveCourse){
            return Result.error("您已拥有该课程,创建订单失败!");
        }
        LambdaQueryWrapper<Orders> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Orders::getCourseId,courseId);
        lqw.eq(Orders::getStudentId,studentId);
        lqw.eq(Orders::getStatus,OrderStatusEnum.PENDING_PAY.getCode());
        Orders haveOrders = getOne(lqw);
        if(haveOrders!=null){
            return Result.error("您还有未完成的订单,请勿重复创建!");
        }
        //没有还未完成的该课程订单,允许创建,只让一个线程去创建
        String lockKey = RedisConstant.ORDER_CREATE_LOCK_PRE + studentId + ":" + courseId;
        RLock lock = redissonClient.getLock(lockKey);
        try {

            if(lock.tryLock(100,TimeUnit.MILLISECONDS)){
                //拿到了锁，允许创建订单
                OrderService proxy =(OrderService) AopContext.currentProxy();
                Orders order = proxy.createOrder(course, option.getPayWay(), studentId);  //创建订单
                String orderAndPaymentPage = proxy.createPaymentPage(course,order); //创建支付页面
                //将订单加入zSet集合中
                long millisecond = order.getCreateTime().atZone(ZoneId.of("UTC"))
                        .toInstant()
                        .toEpochMilli();
                redisTemplate.opsForZSet().add(RedisConstant.PENDING_PAYMENT_ZSET_KEY,order.getId(), (double) millisecond);
                return Result.success(orderAndPaymentPage,"");
            }else {
                return Result.error("请勿重复创建订单!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            if(e instanceof DuplicateKeyException){
                throw new CustomException("请勿重复创建订单!");
            }else if(e instanceof AlipayApiException){
                throw new CustomException("阿里支付服务异常!");
            }
            throw new CustomException("服务器异常");
        } finally {
            if(lock.isHeldByCurrentThread()){
                lock.unlock();
            }

        }
    }
    @Transactional(rollbackFor = Exception.class)
    public Orders createOrder(CourseFeignVo course, String payWay, String studentId) {
        String courseId = course.getId();
        String orderNo=orderNoWorker();//生成订单号
        //dblCheck
        LambdaQueryWrapper<Orders> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Orders::getCourseId,courseId);
        lqw.eq(Orders::getStudentId, studentId);
        lqw.eq(Orders::getStatus,OrderStatusEnum.PENDING_PAY.getCode());
        Orders alreadyHaveOrders = getOne(lqw);
        if(alreadyHaveOrders!=null){
            throw new DuplicateKeyException("订单已经创建!");
        }
        Orders order=new Orders();
        order.setStatus(OrderStatusEnum.PENDING_PAY.getCode()); //将订单状态修改为待支付
        order.setCreateTime(LocalDateTime.now()); //订单创建时间
        order.setCourseId(courseId); //课程id
        order.setPrice(course.getPrice()); //订单总金额
        order.setStudentId(studentId); //购买人
        order.setOrderNo(orderNo); //订单号
        order.setPayWay(PayWayEnum.getEnumCodeByWay(payWay));
        save(order);
        //将该订单id发送至mq队列中
        rabbitTemplate.convertAndSend(RabbitMqConstant.PENDING_PAYMENT_EXCHANGE,
                RabbitMqConstant.PENDING_PAYMENT_ROUTING_KEY, order.getId(), message -> {
                    message.getMessageProperties().setExpiration("1800000"); //30分钟
                    return message;
                });
        //发送实时订单
        OrderEventVo orderEventVo = new OrderEventVo();
        orderEventVo.setOrderId(order.getId());
        orderEventVo.setOrderNo(orderNo);
        orderEventVo.setCourseId(courseId);
        orderEventVo.setPrice(course.getPrice().longValue());
        orderEventVo.setCourseName(course.getName());
        orderEventVo.setUserId(studentId);
        orderEventVo.setOperation(OrderEventEnum.ORDER_GENERATION.getDesc());
        rabbitTemplate.convertAndSend(RabbitMqConstant.REAL_TIME_ORDERS_EXCHANGE,
                "",orderEventVo);
        return order;
    }

    @Override
    public Result listForAdmin(PaginationRequest<OrderQueryAdminDto> dto) {
        PaginationResult<OrderQueryForAdmin> res=new PaginationResult<>();
        Page<Orders> p=new Page<>(dto.getPage(),dto.getPageSize());
        OrderQueryAdminDto condition = dto.getCondition();
        //校验订单状态枚举值是否合法
        String status = condition.getStatus();
        if(StringUtils.isNotBlank(status)){
            if (!OrderStatusEnum.checkLegal(Short.parseShort(status))) {
                throw new CustomException("订单状态不合法！");
            }
        }
        LambdaQueryWrapper<Orders> lqw=new LambdaQueryWrapper<>();
        String courseId = condition.getCourseId();
        if(StringUtils.isNotBlank(courseId)){
            lqw.eq(Orders::getCourseId,courseId);
        }else {
            String subCategoryId = condition.getSubCategoryId();
            if(StringUtils.isNotBlank(subCategoryId)){
                //查出该子分类下的课程
                List<String> courses = courseClient.getCourseListBySubId(subCategoryId).stream().map(CourseFeignVo::getId).toList();
                if(!courses.isEmpty()){
                    lqw.in(Orders::getCourseId,courses);
                }

            }
        }
        if(StringUtils.isNotBlank(status)){
            lqw.eq(Orders::getStatus,status);
        }
        String studentPhone = condition.getStudentPhone();
        if(StringUtils.isNotBlank(studentPhone)){
            StudentVo student = userClient.getStudentByPhone(studentPhone);
            if(student!=null){
                lqw.eq(Orders::getStudentId,student.getId());
            }else {
                return Result.success(res);
            }
        }
        LocalDate startTime = condition.getStartTime();
        LocalDate endTime = condition.getEndTime();
        if(startTime != null && endTime != null){
            lqw.ge(Orders::getCreateTime,startTime.atStartOfDay());
            lqw.le(Orders::getCreateTime,endTime.plusDays(1).atStartOfDay());
        }
        //查询未删除的订单数据
        lqw.eq(Orders::getIsDel,0);
        Page<Orders> pageRes = this.page(p, lqw);

        res.setTotal(pageRes.getTotal());
        List<Orders> records = pageRes.getRecords();
        List<OrderQueryForAdmin> orders=new ArrayList<>();
        for (Orders record : records) {
            OrderQueryForAdmin orderQueryForAdmin = BeanUtil.copyProperties(record, OrderQueryForAdmin.class);
            String cid = orderQueryForAdmin.getCourseId();
            String courseName = courseClient.getById(cid).getName();
            orderQueryForAdmin.setCourseName(courseName);
            String sid = orderQueryForAdmin.getStudentId();
            StudentVo stu = userClient.getStudentById(sid);
            String nickname = stu.getNickname();
            orderQueryForAdmin.setStudentNickname(nickname);
            orderQueryForAdmin.setStudentPhone(stu.getPhone());
            orders.add(orderQueryForAdmin);
        }
        res.setData(orders);
        return Result.success(res);
    }

    @Override
    public Result deleteOrder(String orderId) {
        LambdaUpdateWrapper<Orders> luw=new LambdaUpdateWrapper<>();
        luw.eq(Orders::getId,orderId);
        luw.set(Orders::getIsDel,1);
        update(luw);
        return Result.success();
    }

    @Override
    public Result getTodayOrders() {
        // 1. 获取今天的日期（只包含年月日，不含时分秒）
        LocalDate today = LocalDate.now();
        // 2. 今天 00:00:00（一天的开始）
        LocalDateTime startOfDay = today.atStartOfDay();
        // 3. 今天 23:59:59（一天的结束）
        LocalDateTime endOfDay = LocalDateTime.of(today, LocalTime.MAX);
        LambdaQueryWrapper<Orders> lqw=new LambdaQueryWrapper<>();
        lqw.ge(Orders::getCreateTime,startOfDay);
        lqw.le(Orders::getCreateTime,endOfDay);
        List<Orders> orders = this.list(lqw);
        Map<String,Object> res=new HashMap<>();
        res.put("orderNumber",orders.size());
        List<Orders> alreadyPayOrders = orders.stream().filter(o -> o.getStatus().equals(OrderStatusEnum.ALREADY_PAY.getCode())).toList();
        res.put("CompletedOrders",alreadyPayOrders.size());
        BigDecimal sum=new BigDecimal(0);
        for (Orders alreadyPayOrder : alreadyPayOrders) {
            sum=sum.add(new BigDecimal(alreadyPayOrder.getPrice().toString()));
        }
        res.put("total",sum);
        return Result.success(res);
    }

    public String createPaymentPage(CourseFeignVo course, Orders order) throws AlipayApiException {
        String courseId = course.getId();
        String orderNo = order.getOrderNo();
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setReturnUrl(alipayProperties.getReturn_url());
        request.setNotifyUrl(alipayProperties.getNotify_url());
        AlipayTradePagePayModel model = new AlipayTradePagePayModel();
        GoodsDetail gd=new GoodsDetail();
        gd.setGoodsId(courseId);
        gd.setGoodsName(course.getName()); // 商品名称
        gd.setQuantity(1L); // 购买数量
        gd.setPrice(course.getPrice().toString()); // 商品单价
        List<GoodsDetail> gdList=new ArrayList<>();
        gdList.add(gd);
        model.setGoodsDetail(gdList);//设置商品信息数据
        model.setOutTradeNo(orderNo); //设置订单号
        model.setTimeExpire(order.getCreateTime().plusMinutes(30).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))); //设置订单超时时间(30分钟)
        // 设置订单标题
        model.setSubject(course.getName());
        // 设置产品码
        model.setProductCode("FAST_INSTANT_TRADE_PAY");
        model.setTotalAmount(order.getPrice().toString());
        model.setPassbackParams(order.getId()); //将订单业务id传递过去
        // 设置PC扫码支付的方式
        request.setBizModel(model);
        AlipayTradePagePayResponse response = alipayClient.pageExecute(request, "POST");
        return response.getBody();
    }

    @Override
    public Result getOrderData(PaginationRequest<OrderQueryDto> condition) {
        Integer page = condition.getPage();
        Integer pageSize = condition.getPageSize();
        IPage<Orders> p=new Page<>(page,pageSize);
        String studentId = SecurityContext.getUser().getId();
        LambdaQueryWrapper<Orders> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Orders::getStudentId,studentId);
        String orderNo = condition.getCondition().getOrderNo();
        lqw.like(StringUtils.isNotBlank(orderNo),Orders::getOrderNo,orderNo);
        LocalDate startTime = condition.getCondition().getStartTime();
        lqw.ge(startTime!=null,Orders::getCreateTime,startTime);
        LocalDate endTime = condition.getCondition().getEndTime();
        lqw.le(endTime!=null,Orders::getCreateTime,endTime);
        Short status = condition.getCondition().getStatus();
        lqw.eq(status!=null,Orders::getStatus,status);
        lqw.eq(Orders::getIsDel,0);
        IPage<Orders> pageRes = this.page(p, lqw);
        long total = pageRes.getTotal();
        List<Orders> records = pageRes.getRecords();
        PaginationResult<OrderQueryForStudent> pr=new PaginationResult<>();
       if(records.isEmpty()){
           pr.setTotal(0L);
           pr.setData(Collections.emptyList());
           return Result.success(pr);
       }
       List<OrderQueryForStudent> result=new ArrayList<>();
        for (Orders record : records) {
            String courseId = record.getCourseId();
            String courseName = courseClient.getById(courseId).getName();
            OrderQueryForStudent orderQueryForStudent = BeanUtil.copyProperties(record, OrderQueryForStudent.class);
            orderQueryForStudent.setCourseName(courseName);
            result.add(orderQueryForStudent);
        }
        pr.setData(result);
        pr.setTotal(total);
        return Result.success(pr);
    }

    @Override
    public Result batchDelOrders(String[] orderIds) {
        LambdaUpdateWrapper<Orders> luw=new LambdaUpdateWrapper<>();
        String studentId = SecurityContext.getUser().getId();
        luw.eq(Orders::getStudentId,studentId);
        luw.set(Orders::getIsDel,1);
        luw.in(Orders::getId,Arrays.asList(orderIds));

        return update(luw)?Result.success("删除成功!"):Result.error("删除失败,请稍后重试!");
    }

    @Transactional
    @Override
    public Result cancel(String orderId) {
        Orders orders = getById(orderId);
       Short status = orders.getStatus();
        //只有状态为待支付的订单才可以取消
        if(!status.equals(OrderStatusEnum.PENDING_PAY.getCode())) return Result.error("该订单不能取消!");
        //将订单状态修改为已取消
        orders.setStatus(OrderStatusEnum.ALREADY_CANCEL.getCode());
        updateById(orders);
        //支付宝关闭交易
        AlipayTradeCloseRequest request = new AlipayTradeCloseRequest();
        AlipayTradeCloseModel model = new AlipayTradeCloseModel();
        model.setOutTradeNo(orders.getOrderNo()); //传递订单号
        request.setBizModel(model);
        Result result;
        try {
            AlipayTradeCloseResponse response = alipayClient.execute(request);
            if(response.isSuccess()){

                result= Result.success("订单取消成功");
            }else {
                String code = response.getCode();
                if(code.equals("40004")){
                    //交易不存在,由于用户没有扫码或者进行账号登录,阿里那边是没有创建订单的,因此直接返回正常就行了

                    result= Result.success("订单取消成功");
                }else {
                    throw new CustomException("其他错误!");
                }

            }

        }catch (Exception e){
            e.printStackTrace();
            throw new CustomException("支付宝关单服务异常!");
        }
        OrderEventVo orderEventVo = new OrderEventVo();
        orderEventVo.setOrderId(orderId);
        orderEventVo.setOrderNo(orders.getOrderNo());
        orderEventVo.setCourseId(orders.getCourseId());
        orderEventVo.setPrice(orders.getPrice().longValue());
        orderEventVo.setUserId(orders.getStudentId());
        orderEventVo.setOperation(OrderEventEnum.CANCEL_ORDER.getDesc());
        rabbitTemplate.convertAndSend(RabbitMqConstant.REAL_TIME_ORDERS_EXCHANGE,
                "",orderEventVo);
        return result;
    }

    @Override
    public Result refund(RefundDto refundDto) {
        String orderId = refundDto.getOrderId(); //订单主键id
        String reason = refundDto.getReason();   //退款原因
        if(StringUtils.isBlank(reason)) return  Result.error("请输入退款理由!");
        if(reason.length()>100) return  Result.error("退款原因不能超过100字!");
        Orders orders = getById(orderId);
        Short status = orders.getStatus();
        //只有已支付并且订单支付时间不多于2小时的订单才可以退款
        if(!status.equals(OrderStatusEnum.ALREADY_PAY.getCode())) return Result.error("该订单不允许退款!");
        LocalDateTime payTime = orders.getPayTime();
        if(payTime.plusHours(2).isBefore(LocalDateTime.now())) return Result.error("订单支付时间超过2小时,不允许退款!");
        //执行退款操作
        RLock lock = redissonClient.getLock(RedisConstant.ORDER_REFUND_LOCK_PRE + orderId);
        try {
            if(lock.tryLock(50,TimeUnit.MILLISECONDS)){
                OrderService proxy =(OrderService) AopContext.currentProxy();
                proxy.refundHandle(refundDto);
            }else {
                return Result.error("请勿重复操作!");
            }
        }catch (Exception e){
            if(e instanceof CustomException&&e.getMessage().equals("支付宝退款错误!")){
                //支付宝服务异常,继续向上抛出
                throw new CustomException("支付宝退款错误!");
            }
            //如果不是支付宝的异常,此时钱已经退了,但是自身服务有问题,需要记录日志
            log.info("自身服务异常");
            throw new CustomException("服务异常，请稍后重试!");
        }finally {
            if(lock.isHeldByCurrentThread()){
                lock.unlock();
            }
        }
        OrderEventVo orderEventVo = new OrderEventVo();
        orderEventVo.setOrderId(orderId);
        orderEventVo.setOrderNo(orders.getOrderNo());
        orderEventVo.setCourseId(orders.getCourseId());
        orderEventVo.setPrice(orders.getPrice().longValue());
        orderEventVo.setUserId(orders.getStudentId());
        orderEventVo.setOperation(OrderEventEnum.ORDER_REFUND.getDesc());
        rabbitTemplate.convertAndSend(RabbitMqConstant.REAL_TIME_ORDERS_EXCHANGE,
                "",orderEventVo);
        return Result.success("已成功退款!");
    }
    @GlobalTransactional
     //执行退款分布式事务
    public void  refundHandle(RefundDto refundDto){
        String orderId = refundDto.getOrderId();
        String reason = refundDto.getReason();
        Orders orders = getById(orderId);
        if(orders.getStatus().equals(OrderStatusEnum.ALREADY_REFUND.getCode())) return;
        //退还钱
        AlipayTradeRefundRequest request = new AlipayTradeRefundRequest();
        AlipayTradeRefundModel model = new AlipayTradeRefundModel();
        model.setOutTradeNo(orders.getOrderNo());
        model.setRefundReason(refundDto.getReason());
        model.setRefundAmount(orders.getPrice().toString());
        request.setBizModel(model);
        try {
            AlipayTradeRefundResponse response = alipayClient.execute(request);
            log.info("response：{}",response.getBody());
            if(!response.isSuccess()){
                throw new CustomException("支付宝退款错误!");
            }
        }catch (AlipayApiException e){
            throw new CustomException("支付宝退款异常!");
        }

        //修改订单的状态以及添加退款原因
        orders.setStatus(OrderStatusEnum.ALREADY_REFUND.getCode());
        orders.setRefundReason(reason);
        orders.setRefundTime(LocalDateTime.now());
        updateById(orders);
        //将订单对应的课程从"我的课程"中移除
        Map<String,String> removeOption=new HashMap<>();
        removeOption.put("studentId",orders.getStudentId());
        String courseId = orders.getCourseId();
        removeOption.put("courseId",courseId);
        learnClient.removeFromWarehouse(removeOption);
        //减少课程的参与人数
        courseClient.joinNumberChange(courseId,-1);
    }

    @Override
    public Result goPay(String orderId) {
        //只有状态为待支付的订单才能去支付
        Orders orders = getById(orderId);
        Short status = orders.getStatus();
        if(!status.equals(OrderStatusEnum.PENDING_PAY.getCode())) return Result.error("该订单不允许去支付!");
        //创建支付页面
        CourseFeignVo cfv = courseClient.getById(orders.getCourseId());
        try {
            String paymentPage = createPaymentPage(cfv, orders);
            return Result.success(paymentPage,"");
        }catch (AlipayApiException e){
            throw new CustomException("支付页面生成失败!");
        }


    }

    //生成唯一订单号
    private String orderNoWorker(){
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return "ORD" + datePart + IdWorker.getId();
    }

}
