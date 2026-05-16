package com.pwy.service.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.extra.qrcode.QrCodeUtil;
import cn.hutool.extra.qrcode.QrConfig;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.common.PaginationRequest;
import com.pwy.common.PaginationResult;
import com.pwy.common.Result;
import com.pwy.config.WxLoginProperties;
import com.pwy.constants.RedisConstant;
import com.pwy.constants.WxLoginConstant;
import com.pwy.entity.SystemRole;
import com.pwy.entity.dto.StudentRegistryDto;
import com.pwy.entity.dto.StudentSearch;
import com.pwy.entity.dto.UpdatePasswordForm;
import com.pwy.entity.pojo.Student;
import com.pwy.entity.pojo.SysPermission;
import com.pwy.entity.pojo.WxStudentBindInfo;
import com.pwy.entity.vo.DoubleToken;
import com.pwy.entity.vo.QrcodeVo;
import com.pwy.entity.vo.StudentDetail;
import com.pwy.entity.vo.StudentInfo;
import com.pwy.enums.GenderEnum;
import com.pwy.enums.SystemRoleEnum;
import com.pwy.repository.StudentRepository;
import com.pwy.service.EmailAsyncService;
import com.pwy.service.StudentService;
import com.pwy.service.SysPermissionService;
import com.pwy.service.WxStudentBindInfoService;
import com.pwy.utils.JwtUtils;
import com.pwy.utils.PasswordUtils;
import com.pwy.utils.SecurityContext;
import jakarta.mail.MessagingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class StudentServiceImpl extends ServiceImpl<StudentRepository, Student> implements StudentService {

    @Autowired
    private WxLoginProperties wxLoginProperties;

    @Autowired
    private EmailAsyncService emailAsyncService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final DefaultRedisScript<Long> WX_BIND_CREATE_CACHE_SCRIPT;

    @Autowired
    private WxStudentBindInfoService wxStudentBindInfoService;

    @Autowired
    private SysPermissionService sysPermissionService;

    static {
        WX_BIND_CREATE_CACHE_SCRIPT = new DefaultRedisScript<>();
        WX_BIND_CREATE_CACHE_SCRIPT.setResultType(Long.class);
        WX_BIND_CREATE_CACHE_SCRIPT.setLocation(new ClassPathResource("WxBind-CreateCache.lua"));
    }

    private final String QQ_EMAIL_REGEX = "^[a-zA-Z]*[1-9]\\d{4,10}@qq\\.com$";

    @Override
    public Result registry(StudentRegistryDto dto) {
        String phoneRegex = "^1[3-9]\\d{9}$";
        String phone = dto.getPhone();
        if (!phone.matches(phoneRegex)) return Result.error("请输入正确的手机格式!");
        //判断当前手机号是否已经存在了
        LambdaQueryWrapper<Student> lqwForPhone = new LambdaQueryWrapper<>();
        lqwForPhone.eq(Student::getPhone, phone);
        Student studentIsExist = getOne(lqwForPhone);
        if (studentIsExist != null) return Result.error("该手机号已注册!");
        String qqEmail = dto.getQqEmail();
        if (!qqEmail.matches(QQ_EMAIL_REGEX)) return Result.error("请输入合法的QQ邮箱!");
        //检验邮箱是否已经注册过了
        LambdaQueryWrapper<Student> lqwForEmail = new LambdaQueryWrapper<>();
        lqwForEmail.eq(Student::getQqEmail, qqEmail);
        Student isExist = getOne(lqwForEmail);
        if (isExist != null) return Result.error("该邮箱已经注册过了,换一个吧!");
        String codeStore = redisTemplate.opsForValue().get(RedisConstant.STUDENT_CAPTCHA_KEY_PRE + qqEmail);
        if (codeStore == null) return Result.error("验证码已过期!");
        String captcha = dto.getCaptcha();
        if (!codeStore.equals(captcha)) return Result.error("验证码错误!");

        //执行注册流程
        Student student = new Student();
        //生成随机昵称
        int length = RandomUtil.randomInt(4, 7); // 生成 4-6 的随机字符
        String randomStr = RandomUtil.randomString(length);
        student.setNickname("学成寰宇用户" + randomStr);
        student.setPhone(phone);
        student.setQqEmail(qqEmail);
        student.setRegisterTime(LocalDateTime.now());
        String password = dto.getPassword();

        //给密码再加密
        String saltedPassword = PasswordUtils.getHashSaltedPassword(password);
        student.setPassword(saltedPassword);
        save(student);
        //生成token,存入redis
        SystemRole sr = new SystemRole();
        sr.setId(student.getId());
        sr.setRole(SystemRoleEnum.SYSTEM_STUDENT.getValue());
        List<SysPermission> permissions = sysPermissionService.getUserPermission(student.getId(), SystemRoleEnum.SYSTEM_STUDENT);
        sr.setAuthorities(permissions.stream().map(SysPermission::getCode).collect(Collectors.toSet()));
        String accessToken = JwtUtils.createToken(sr);
        String refreshToken = UUID.randomUUID().toString(true);
        redisTemplate.opsForHash().put(RedisConstant.REFRESH_TOKEN_STUDENT_KEY_PRE + refreshToken, student.getId(), SystemRoleEnum.SYSTEM_STUDENT.getValue());
        redisTemplate.expire(RedisConstant.REFRESH_TOKEN_STUDENT_KEY_PRE + refreshToken, RedisConstant.REFRESH_TOKEN_TTL, TimeUnit.MINUTES);
        //存入学生刷新token
        redisTemplate.opsForValue().set(RedisConstant.STUDENT_TOKEN_KEY_PRE + accessToken, student.getId(), RedisConstant.STUDENT_TOKEN_TTL, TimeUnit.MINUTES);
        DoubleToken doubleToken = new DoubleToken(accessToken, refreshToken);
        return Result.success(doubleToken, "登录成功");
    }

    @Override
    public Result sendCaptcha(String qqEmail) {

        //校验qq邮箱是否合法
        if (!qqEmail.matches(QQ_EMAIL_REGEX)) return Result.error("请输入合法的QQ邮箱!");
        String codeIsExist = redisTemplate.opsForValue().get(RedisConstant.STUDENT_CAPTCHA_KEY_PRE + qqEmail);
        if (codeIsExist != null) return Result.error("请勿重复获取验证码!");
        //生成验证码
        String code = CaptchaUtil.createLineCaptcha(200, 100, 6, 10).getCode();

        LambdaQueryWrapper<Student> lqw = new LambdaQueryWrapper<>();
        lqw.eq(Student::getQqEmail, qqEmail);
        Student student = getOne(lqw);
        if (student == null) {
            return Result.error("用户不存在！");
        }
        try {
            emailAsyncService.sendMessageAsync(qqEmail, student.getNickname(), code);
            redisTemplate.opsForValue().set(RedisConstant.STUDENT_CAPTCHA_KEY_PRE + qqEmail, code, RedisConstant.STUDENT_CAPTCHA_TTL, TimeUnit.MINUTES);
        } catch (MessagingException e) {
            e.printStackTrace();
            return Result.error("邮箱发送失败,请稍后重试!");
        }
        return Result.success("验证码已发送至邮箱,请稍等片刻");
    }


    @Override
    public Result getPersonInfo() {
        String userId = SecurityContext.getUser().getId();
        Student student = getById(userId);
        StudentInfo studentInfo = BeanUtil.copyProperties(student, StudentInfo.class);
        studentInfo.setBindWeChat(StringUtils.isNotBlank(student.getOpenid()));
        return Result.success(studentInfo);
    }

    @Override
    public Result updateUserInfo(Student student) {
        LambdaUpdateWrapper<Student> lqw = new LambdaUpdateWrapper<>();
        lqw.set(Student::getNickname, student.getNickname());
        lqw.set(Student::getGender, student.getGender());
        String introduction = student.getIntroduction();
        if (StringUtils.isBlank(introduction)) {
            lqw.set(Student::getIntroduction, null);
        } else {
            lqw.set(Student::getIntroduction, introduction);
        }
        lqw.eq(Student::getId, SecurityContext.getUser().getId());

        return update(lqw) ? Result.success("修改成功") : Result.error("修改失败,请稍后重试!");
    }

    @Override
    public Result updateUserAvatar(String avatar) {
        String studentId = SecurityContext.getUser().getId();
        LambdaUpdateWrapper<Student> lqw = new LambdaUpdateWrapper<>();
        lqw.eq(Student::getId, studentId);
        lqw.set(Student::getAvatar, avatar);
        return update(lqw) ? Result.success("修改成功!") : Result.error("修改失败,请稍后重试!");
    }

    @Override
    public Result updateUserPassword(UpdatePasswordForm form) {
        String studentId = SecurityContext.getUser().getId();
        Student student = getById(studentId);
        String storePassword = student.getPassword();
        String oldPassword = form.getOldPassword();
        if (!PasswordUtils.verifyPassword(oldPassword, storePassword)) {
            return Result.error("旧密码输入错误！");
        }
        String newPassword = PasswordUtils.getHashSaltedPassword(form.getNewPassword());
        student.setPassword(newPassword);
        return updateById(student) ? Result.success("修改成功!") : Result.error("修改失败,请稍后重试!");
    }

    @Override
    public Result wxBindGetQrCode() {
        String studentId = SecurityContext.getUser().getId();
        //判断是否已经绑定过了
        if (StringUtils.isNotBlank(getById(studentId).getOpenid())) return Result.error("该账号已经绑定了微信!");
        QrConfig qrConfig = new QrConfig(200, 200);
        qrConfig.setImg(FileUtil.file("qrLogo.jpg"));
        //生成二维码的唯一标识
        String qrCodeId = UUID.randomUUID().toString(true);
        String content = "https://open.weixin.qq.com/connect/oauth2/authorize?appid=your_appid&redirect_uri=" +
                "your_redirect_uri&response_type=code&scope=snsapi_userinfo&state=your_state#wechat_redirect";
        content = content.replace("your_appid", wxLoginProperties.getAppId())
                .replace("your_redirect_uri", wxLoginProperties.getDomain() + wxLoginProperties.getRedirectUri())
                .replace("your_state", qrCodeId);
        String base64 = QrCodeUtil.generateAsBase64(content, qrConfig, "png");
        QrcodeVo qrcodeVo = new QrcodeVo(base64, qrCodeId);
        //将二维码唯一标识,用户id绑定并存入redis
        String key = WxLoginConstant.QRCODE_KEY_PRE + qrCodeId;
        redisTemplate.execute(WX_BIND_CREATE_CACHE_SCRIPT,
                Collections.singletonList(key),
                WxLoginConstant.QRCODE_KEY_TTL.toString(), studentId);
        return Result.success(qrcodeVo);
    }

    @Override
    public Result bindWxInfoToAccount() {
        Student myAccount = getById(SecurityContext.getUser().getId());
        String myOpenId = myAccount.getOpenid();
        WxStudentBindInfo bindInfo = wxStudentBindInfoService.getById(myOpenId);
        myAccount.setNickname(bindInfo.getNickname());
        myAccount.setAvatar(bindInfo.getAvatar());
        myAccount.setGender(bindInfo.getGender());
        return updateById(myAccount) ? Result.success("修改成功！") : Result.error("修改失败，请稍后重试！");
    }

    @Override
    public Result getDetail(String userId) {
        Student student = getById(userId);
        if (student == null) return Result.error("未查询到用户！");
        return Result.success(BeanUtil.copyProperties(student, StudentDetail.class));
    }

    @Override
    public Result getStudentList(PaginationRequest<StudentSearch> request) {
        PaginationResult<Student> pr = new PaginationResult<>();
        Page<Student> p = new Page<>(request.getPage(), request.getPageSize());
        StudentSearch condition = request.getCondition();
        LambdaQueryWrapper<Student> lqw = new LambdaQueryWrapper<>();
        lqw.like(StringUtils.isNotBlank(condition.getNickname()), Student::getNickname, condition.getNickname());
        lqw.like(StringUtils.isNotBlank(condition.getPhone()), Student::getPhone, condition.getPhone());
        if (condition.getStartDate() != null && condition.getEndDate() != null) {
            lqw.ge(Student::getRegisterTime, condition.getStartDate());
            lqw.le(Student::getRegisterTime, condition.getEndDate());
        }
        Page<Student> pageRes = page(p, lqw);
        List<Student> records = pageRes.getRecords();
        pr.setTotal(pageRes.getTotal());
        pr.setData(records);
        return Result.success(pr);
    }

    @Override
    public Result updateByAdmin(Student student) {
        //禁止修改密码
        student.setPassword(null);
        Result baseInfoCheck = validateStudentInfo(student);
        if (baseInfoCheck.getCode() < 200 || baseInfoCheck.getCode() >= 300)
            return Result.error(baseInfoCheck.getMessage());
        String phone = student.getPhone();
        //验证手机号是否重复
        LambdaQueryWrapper<Student> lqw1 = new LambdaQueryWrapper<>();
        lqw1.eq(Student::getPhone, phone);
        Student isPhoneExist = getOne(lqw1);
        if (isPhoneExist != null&&!isPhoneExist.getId().equals(student.getId())) {
            return Result.error("账号已经存在，请重新创建！");
        }
        String qqEmail = student.getQqEmail();
        //检查邮箱的唯一性
       LambdaQueryWrapper<Student> lqw2=new LambdaQueryWrapper<>();
        lqw2.eq(Student::getQqEmail,qqEmail);
        Student isQqExist = getOne(lqw2);
        if(isQqExist!=null&&!isQqExist.getId().equals(student.getId())){
            return Result.error("邮箱已经存在，请重新创建！");
        }
        updateById(student);
        return Result.success("修改成功！");
    }

    private Result validateStudentInfo(Student student) {
        String nickname = student.getNickname();
        if (StringUtils.isBlank(nickname)) return Result.error("昵称不能为空");
        short gender = student.getGender();
        if (!Objects.equals(gender, GenderEnum.MAN.getCode()) && !Objects.equals(gender, GenderEnum.WOMAN.getCode())) {
            return Result.error("学生性别状态非法");
        }
        String phone = student.getPhone();
        String phoneRegex = "^1[3-9]\\d{9}$";
        if (!phone.matches(phoneRegex)) return Result.error("手机号格式非法！");

        String qqEmail = student.getQqEmail();
        String qqEmailRegex = "^[1-9]\\d{4,10}@qq\\.com$";
        if (!qqEmail.matches(qqEmailRegex)) {
            return Result.error("qq邮箱格式非法！");
        }
        return Result.success();
    }

    @Override
    public Result addStudent(Student student) {
        Result baseInfoCheck = validateStudentInfo(student);
        if (baseInfoCheck.getCode() < 200 || baseInfoCheck.getCode() >= 300)
            return Result.error(baseInfoCheck.getMessage());
        String id = student.getId();
        if (StringUtils.isNotBlank(id)) return Result.error("禁止自定义id"); //防止被恶意定义id
        String phone = student.getPhone();
        //验证手机号是否重复
        LambdaQueryWrapper<Student> lqw1 = new LambdaQueryWrapper<>();
        lqw1.eq(Student::getPhone, phone);
        Student isPhoneExist = getOne(lqw1);
        if (isPhoneExist != null) {
            return Result.error("账号已经存在，请重新创建！");
        }
        String qqEmail = student.getQqEmail();
        //检查邮箱的唯一性
        LambdaQueryWrapper<Student> lqw2=new LambdaQueryWrapper<>();
        lqw2.eq(Student::getQqEmail,qqEmail);
        Student isQqExist = getOne(lqw2);
        if(isQqExist!=null){
            return Result.error("邮箱已经存在，请重新创建！");
        }
        //对密码加密
        String password = student.getPassword();
        String saltedPassword = PasswordUtils.getHashSaltedPassword(password);
        student.setPassword(saltedPassword);
        student.setRegisterTime(LocalDateTime.now());
        return save(student) ? Result.success("添加成功") : Result.error("添加失败，请稍后重试");

    }

}
