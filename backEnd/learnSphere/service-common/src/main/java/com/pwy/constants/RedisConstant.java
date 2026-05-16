package com.pwy.constants;



public class RedisConstant {
    //教师RefreshToken的key前缀
    public static final String REFRESH_TOKEN_TEACHER_KEY_PRE="Refresh:Token:Teacher:";
    //管理员RefreshToken的key前缀
    public static final String REFRESH_TOKEN_ADMIN_KEY_PRE="Refresh:Token:Admin:";
    //学生RefreshToken的key前缀
    public static final String REFRESH_TOKEN_STUDENT_KEY_PRE="Refresh:Token:Student:";
    //RefreshToken的有效期,设置为两小时
    public static final Long REFRESH_TOKEN_TTL=240L;

    //管理员端登录验证码key前缀
    public static final String ADMIN_LOGIN_CAPTCHA_KEY_PRE="Admin:Login:Captcha:";

    //管理员端登录验证码有效期
    public static final Long ADMIN_LOGIN_CAPTCHA_TTL=5L;

    //学生注册和登录验证码key前缀
    public static final String STUDENT_CAPTCHA_KEY_PRE="Student:Captcha:";
    //学生注册和登录验证码有效期
    public static final Long STUDENT_CAPTCHA_TTL=5L;
    //课程详情key前缀
    public static final String COURSE_DETAIL_KEY_PRE="Course:Detail:";
    //课程详情key的有效期,设置为2小时,这里单位是s
    public static final Long COURSE_DETAIL_KEY_TTL=7200L;
    //课程高频变更hash结构的key前缀
    public static final String COURSE_CHANGEFUL_KEY_PRE="Course:Changeful:";

    //课程高频变更hash结构的属性:joinNumber(参与人数)
    public static final String COURSE_CHANGEFUL_FIELD_JOINNUMBER="joinNumber";
    //课程高频变更hash结构的属性:remarkCount(评论数量)
    public static final String COURSE_CHANGEFUL_FIELD_REMARKCOUNT="remarkCount";
    //学生token前缀
    public static final String STUDENT_TOKEN_KEY_PRE="Student:Token:";
    //学生token有效期,设置为2小时
    public static final Long STUDENT_TOKEN_TTL=120L;

    //课程缓存重建锁标识前缀
    public static final String COURSE_CACHE_REBUILD_LOCK_PRE="Course:Rebuild:Lock:";

    //将课程加入到库锁标识前缀
    public static final String COURSE_TO_WAREHOUSE_LOCK_PRE="Course:ToWareHouse:Lock:";
    //将课程加入到库锁ttl
    public static final Long COURSE_TO_WAREHOUSE_LOCK_TTL=15L;

    //订单创建凭证token的key前缀(防止重复创建订单)
    public static final String ORDER_IDENTITY_KEY_PRE="Order:Identity:";
    //订单创建凭证token的key的ttl
    public static final Long ORDER_IDENTITY_KEY_TTL=15L;
    //创建订单锁前缀
    public static final String ORDER_CREATE_LOCK_PRE="Order:Create:Lock:";

    //订单支付成功后执行分布式事务锁前缀
    public static final String ORDER_PAY_SUCCESS_LOCK_PRE="Order:PaySuccess:Lock:";

    //退款分布式事务锁前缀
    public static final String ORDER_REFUND_LOCK_PRE="Order:Refund:Lock:";

    //订单支付页面Key前缀
    public static final String ORDER_PAYMENTPAGE_KEY_PRE="Order:PaymentPage:";
    //订单支付页面keyTTL
    public static final Long ORDER_PAYMENTPAGE_KEY_TTL=30L;
    //待支付订单ZSet的key
    public static final String PENDING_PAYMENT_ZSET_KEY="Order:Pending:Payment";
    //未开始考试ZSet的key
    public static final String UN_START_EXAM_ZSET_KEY="Exam:Unstart:Set";
}
