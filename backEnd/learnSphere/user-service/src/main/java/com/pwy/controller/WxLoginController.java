package com.pwy.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.extra.qrcode.QrCodeUtil;
import cn.hutool.extra.qrcode.QrConfig;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.pwy.common.Result;
import com.pwy.config.WxLoginProperties;
import com.pwy.constants.RedisConstant;
import com.pwy.constants.WxLoginConstant;
import com.pwy.entity.SystemRole;
import com.pwy.entity.dto.AccessTokenInfo;
import com.pwy.entity.dto.UserBaseInfo;
import com.pwy.entity.dto.WeChatRequestDto;
import com.pwy.entity.other.WxLoginEndpoint;
import com.pwy.entity.pojo.Student;
import com.pwy.entity.pojo.SysPermission;
import com.pwy.entity.pojo.WxStudentBindInfo;
import com.pwy.entity.vo.QrcodeVo;
import com.pwy.enums.QrcodeStatusEnum;
import com.pwy.enums.SystemRoleEnum;
import com.pwy.service.StudentService;
import com.pwy.service.SysPermissionService;
import com.pwy.service.WxStudentBindInfoService;
import com.pwy.utils.JwtUtils;
import jakarta.websocket.Session;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


@Slf4j
@Controller
@RequestMapping("/wxLogin")
public class WxLoginController  {

    @Autowired
    private WxLoginProperties wxLoginProperties;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private WxLoginEndpoint endpoint;

    @Autowired
    private StudentService studentService;

    @Autowired
    private WxStudentBindInfoService wxStudentBindInfoService;
    @Autowired
    private SysPermissionService sysPermissionService;

    @Value(value = "${wx.login.domain}")
    private String redirect_url;

    private static final DefaultRedisScript<Long> QRCODE_CONSUME_SCRIPT;

    private static final DefaultRedisScript<Long> WX_LOGIN_CREATE_CACHE_SCRIPT;

     static {
         QRCODE_CONSUME_SCRIPT=new DefaultRedisScript<>();
         QRCODE_CONSUME_SCRIPT.setResultType(Long.class);
         QRCODE_CONSUME_SCRIPT.setLocation(new ClassPathResource("Qrcode-Consume.lua"));

         WX_LOGIN_CREATE_CACHE_SCRIPT=new DefaultRedisScript<>();
         WX_LOGIN_CREATE_CACHE_SCRIPT.setResultType(Long.class);
         WX_LOGIN_CREATE_CACHE_SCRIPT.setLocation(new ClassPathResource("WxLogin-CreateCache.lua"));
     }

    //此接口测试能否与微信建立连接
    @GetMapping("/wxCheck")
    @ResponseBody
    public String wxLogin(WeChatRequestDto dto){
       return dto.getEchostr();
    }
    //生成二维码返回给前端
    @GetMapping("/getQrCode")
    @ResponseBody
    public Result getQrCode(){
        QrConfig qrConfig=new QrConfig(200,200);
        qrConfig.setImg(FileUtil.file("qrLogo.jpg"));
        //生成二维码的唯一标识
        String qrCodeId = UUID.randomUUID().toString(true);
        String key=WxLoginConstant.QRCODE_KEY_PRE+qrCodeId;
        redisTemplate.execute(WX_LOGIN_CREATE_CACHE_SCRIPT,Collections.singletonList(key),WxLoginConstant.QRCODE_KEY_TTL.toString());
        String content="https://open.weixin.qq.com/connect/oauth2/authorize?appid=your_appid&redirect_uri="+
                "your_redirect_uri&response_type=code&scope=snsapi_userinfo&state=your_state#wechat_redirect";
        content=content.replace("your_appid",wxLoginProperties.getAppId())
                .replace("your_redirect_uri",wxLoginProperties.getDomain()+wxLoginProperties.getRedirectUri())
                .replace("your_state",qrCodeId);
        String base64 = QrCodeUtil.generateAsBase64(content, qrConfig, "png");
        QrcodeVo vo=new QrcodeVo(base64,qrCodeId);
        return Result.success(vo,"");
    }
    //接收微信的回调code
    @GetMapping(value = "/wxCallback")
    public String wxCallback(String code, String state, Model model) throws IOException {
        //这个state参数就是二维码的唯一标识
        String key=WxLoginConstant.QRCODE_KEY_PRE+state;
        long executeRes = redisTemplate.execute(QRCODE_CONSUME_SCRIPT, Collections.singletonList(key));
        if(executeRes==1){
            //二维码过期了,将这个消息发送给前端
            Session session = endpoint.getSession(state);
            if(session!=null) session.getBasicRemote().sendText(QrcodeStatusEnum.QRCODE_ALREADY_EXPIRED.getCode());
            return "expired";
        }else if(executeRes==2){
            //二维码已经被扫描过了
            return "already-scan";
        }
        //二维码有效,将这个消息通知前端并渲染页面
        Session session = endpoint.getSession(state);
        if(session==null){
            //连接都已经断开了话,那么这个二维码是不能再去使用了,直接返回二维码过期
            return "expired";
        }
        //向微信发起请求获取access_token
        Map<String,String> uriVariables=new HashMap<>();
        uriVariables.put("appId",wxLoginProperties.getAppId());
        uriVariables.put("secret",wxLoginProperties.getSecret());
        uriVariables.put("code",code);
        String url="https://api.weixin.qq.com/sns/oauth2/access_token?appid={appId}&secret={secret}&code={code}&grant_type=authorization_code";
        String response = restTemplate.getForEntity(url, String.class, uriVariables).getBody();
        AccessTokenInfo ati = JSONUtil.toBean(response, AccessTokenInfo.class);
        String accessToken = ati.getAccessToken(); //拿到了access_token
        String openId = ati.getOpenid();
        // TODO: 2025-07-05 接着可以利用这个access_token去获取用户信息了
        String getUserInfoUrl="https://api.weixin.qq.com/sns/userinfo?access_token={access_token}&openid={openid}&lang=zh_CN";
        String res = restTemplate.getForEntity(getUserInfoUrl, String.class, accessToken, openId).getBody();
        //如果有学生id,说明是执行的绑定业务，否则是微信扫码登录业务
        Boolean isBindWxBusiness = redisTemplate.opsForHash().hasKey(key, "studentId");
        UserBaseInfo userBaseInfo = JSONUtil.toBean(res, UserBaseInfo.class);
        userBaseInfo.setQrCodeId(state); //将二维码的唯一标识传递给confirmLogin页面
        userBaseInfo.setRedirect_url(redirect_url); //返回给模版回调域名,避免频繁去修改模版中的回调地址
        userBaseInfo.setBindWxBusiness(isBindWxBusiness); //返回给模板的参数,让模板知道是执行哪种业务
        String openid = userBaseInfo.getOpenid();
        LambdaQueryWrapper<Student> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Student::getOpenid,openid);
        if(studentService.getOne(lqw)==null&&redisTemplate.opsForHash().get(key,"studentId")==null){
            //执行到这里,说明用户没有绑定微信还想使用微信扫码登录
            Session s = endpoint.getSession(state);
            if(s!=null) session.getBasicRemote().sendText(QrcodeStatusEnum.QRCODE_ALREADY_CANCEL.getCode());
            return "notBind";
        }
        //提示前端展示待确认页面
        session.getBasicRemote().sendText(QrcodeStatusEnum.QRCODE_TO_BE_CONFIRM.getCode());
        //将openid与二维码进行绑定
        redisTemplate.opsForHash().put(key,"openid",openid);
        redisTemplate.opsForHash().put(key,"access_token",accessToken);
        model.addAttribute("user",userBaseInfo);
        return "confirmLogin";
    }
    //点击确认绑定微信按钮时触发的回调地址
    @GetMapping("/confirmBind")
    @ResponseBody
    public Result confirmBind(@RequestParam(value = "qrCodeId") String qrCodeId) throws IOException {
         String key=WxLoginConstant.QRCODE_KEY_PRE + qrCodeId;
        Result error = qrcodeCheck(key, qrCodeId);
        if (error != null) return error;
        //执行到这里,说明可以绑定了
        // TODO: 2025-07-14 首先将二维码的状态修改为已使用
        redisTemplate.opsForHash().put(key,"state",QrcodeStatusEnum.QRCODE_ALREADY_USED.getCode());
        // TODO: 2025-07-14 绑定该用户与微信
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(key);
        String studentId =(String) entries.get("studentId"); //学生id
        String openid = (String) entries.get("openid");
        LambdaUpdateWrapper<Student> lqw=new LambdaUpdateWrapper<>();
        lqw.eq(Student::getId,studentId);
        lqw.set(Student::getOpenid,openid);
        boolean isUpdateSuccess = studentService.update(lqw);
        if(!isUpdateSuccess) return Result.error("服务器异常,请稍后再试!");
        //将成功的消息通知给前端
        Session session = endpoint.getSession(qrCodeId); //将这个消息通知给前端
        session.getBasicRemote().sendText(QrcodeStatusEnum.QRCODE_ALREADY_USED.getCode());
        return Result.success("绑定成功！");
    }

    //点击取消按钮时触发的回调地址
    @GetMapping("/cancel")
    @ResponseBody
    public Result cancel(@RequestParam("qrCodeId") String qrCodeId) throws IOException {
        String key=WxLoginConstant.QRCODE_KEY_PRE + qrCodeId;
        Boolean isExist = redisTemplate.hasKey(key);
        if(!isExist){
            //二维码过期了
            Session session = endpoint.getSession(qrCodeId);
            if(session!=null){
                session.getBasicRemote().sendText(QrcodeStatusEnum.QRCODE_ALREADY_CANCEL.getCode());
            }
            return Result.success();
        }
        // TODO: 2025-07-14 将二维码的状态修改为已取消
        redisTemplate.opsForHash().put(key,"state",QrcodeStatusEnum.QRCODE_ALREADY_CANCEL.getCode());
        Session session = endpoint.getSession(qrCodeId);
        if(session!=null) session.getBasicRemote().sendText(QrcodeStatusEnum.QRCODE_ALREADY_CANCEL.getCode());
        return Result.success();
    }

    //点击确认登录按钮时触发的回调地址
    @GetMapping("/confirmLogin")
    @ResponseBody
    public Result confirmLogin(@RequestParam(value = "qrCodeId") String qrCodeId) throws IOException {
        String key=WxLoginConstant.QRCODE_KEY_PRE + qrCodeId;
        Result error = qrcodeCheck(key, qrCodeId);
        if (error != null) return error;
        //执行到这里,说明可以进行登录操作了
        // TODO: 2025-07-14 首先将二维码的状态修改为已使用
        redisTemplate.opsForHash().put(key,"state",QrcodeStatusEnum.QRCODE_ALREADY_USED.getCode());
        //生成pc端的token
        String openid = (String) redisTemplate.opsForHash().get(key, "openid");
        LambdaQueryWrapper<Student> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Student::getOpenid,openid);
        String studentId = studentService.getOne(lqw).getId();
        List<SysPermission> permissions =sysPermissionService.getUserPermission(studentId,SystemRoleEnum.SYSTEM_STUDENT);
        SystemRole sr=new SystemRole(studentId, SystemRoleEnum.SYSTEM_STUDENT.getValue(),permissions.stream().map(SysPermission::getCode).collect(Collectors.toSet()));
        String Token = JwtUtils.createToken(sr);
        //将accessToken返回给前端
        endpoint.getSession(qrCodeId).getBasicRemote().sendText("accessToken:"+Token);
        String refresh_token=UUID.randomUUID().toString(true); //refreshToken
        //将refreshToken写入redis
        redisTemplate.opsForHash().put(RedisConstant.REFRESH_TOKEN_STUDENT_KEY_PRE+refresh_token,studentId,SystemRoleEnum.SYSTEM_STUDENT.getValue());
        redisTemplate.expire(RedisConstant.REFRESH_TOKEN_STUDENT_KEY_PRE+refresh_token,RedisConstant.REFRESH_TOKEN_TTL, TimeUnit.MINUTES);
        //将refreshToken返回给前端
        endpoint.getSession(qrCodeId).getBasicRemote().sendText("refreshToken:"+refresh_token);
        //将微信用户信息保存到数据库
        String access_token = Objects.requireNonNull(redisTemplate.opsForHash().get(key, "access_token")).toString();
        if(access_token!=null){
            saveWxUserInfo(access_token,openid);
        }
        return Result.success("登录成功！");

    }
    //二维码基本信息校验
    private Result qrcodeCheck(String key, String qrCodeId) throws IOException {
        Boolean isExist = redisTemplate.hasKey(key);
        if(!isExist){
            //说明二维码过期了
            Session session = endpoint.getSession(qrCodeId);
            if(session!=null){
                session.getBasicRemote().sendText(QrcodeStatusEnum.QRCODE_ALREADY_EXPIRED.getCode());
            }
            return Result.error("二维码已过期,请重新扫描！");
        }
        //二维码没有过期,验证二维码的状态是否是待确认
        String state =(String) redisTemplate.opsForHash().get(key, "state");
        if(!Objects.equals(state, QrcodeStatusEnum.QRCODE_TO_BE_CONFIRM.getCode())){
            return Result.error("二维码未被扫描！");
        }
        return null;
    }

    //保存用户的微信信息,如昵称、性别、头像url到数据库中
    @Async
    public void saveWxUserInfo(String access_token,String openid){
        String getUserInfoUrl="https://api.weixin.qq.com/sns/userinfo?access_token={access_token}&openid={openid}&lang=zh_CN";
        String res = restTemplate.getForEntity(getUserInfoUrl, String.class, access_token, openid).getBody();
        UserBaseInfo userBaseInfo = JSONUtil.toBean(res, UserBaseInfo.class);
        String id = userBaseInfo.getOpenid();
        WxStudentBindInfo bind=new WxStudentBindInfo(id,userBaseInfo.getNickname(),userBaseInfo.getSex(),userBaseInfo.getHeadimgurl());
        WxStudentBindInfo wxStudentBindInfo = wxStudentBindInfoService.getById(id);
        if(wxStudentBindInfo==null){
            wxStudentBindInfoService.save(bind);
            return;
        }
        if(!wxStudentBindInfo.equals(bind)){
            wxStudentBindInfoService.updateById(bind);
        }

    }

}
