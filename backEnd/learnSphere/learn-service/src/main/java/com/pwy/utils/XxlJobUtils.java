package com.pwy.utils;

import cn.hutool.core.bean.BeanUtil;
import com.pwy.common.CustomException;
import com.pwy.entity.XxlJobInfo;
import com.pwy.entity.XxlJobResponse;
import com.pwy.enums.XxlJobScheduleTypeEnum;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

//@Component
public class XxlJobUtils {

    private final RestTemplate restTemplate;

    public XxlJobUtils(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    //登录token
    private String token;
    //XxlJob基路径
    @Value(value = "${xxl.job.admin.addresses}")
    private String baseURL;

    //AccessToken
    @Value(value="${xxl.job.admin.accessToken}")
    private String accessToken;
    @Value(value = "${executor.id}")
    //执行器Id
    private Integer executorId;

    //登录请求url
    private String loginURL;

    //添加任务请求url
    private String addTaskURL;

    //删除任务请求url
    private String removeURL;

    //运行一个任务请求url
    private String runTaskURL;

    @PostConstruct
    public void init() {
        //请求路径赋值
        loginURL = baseURL + "/auth/doLogin?userName={userName}&password={password}";
        addTaskURL = baseURL + "/jobinfo/add";
        runTaskURL = baseURL + "/jobinfo/start";
        removeURL=baseURL+"/jobinfo/remove";
        //token赋值
        token = "sidebar_status=open;xxl_job_login_token="+loginXxlJob();
    }

    //登录
    private String loginXxlJob() {
        //XxlJob登录用户名
        String userName = "bosspwy";
        //XxlJob登录密码
        String password = "123456";
        ResponseEntity<String> response = restTemplate.exchange(loginURL, HttpMethod.POST, null, String.class, Map.of("userName", userName, "password", password));
        String loginRes = Objects.requireNonNull(response.getHeaders().get("Set-Cookie")).get(0);
        String regex = "xxl_job_login_token=.*?;";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(loginRes);
        if (!matcher.find()) throw new CustomException("XxlJob登录请求失败！");
        String group = matcher.group();
        return group.substring(20, group.length() - 1);
    }
    //创建一个任务并执行
    public void createAndRun(XxlJobScheduleTypeEnum scheduleType,String jobDesc,String scheduleConf,String executorHandler,String executorParam){
        XxlJobInfo xxlJobInfo=new XxlJobInfo();
        xxlJobInfo.setJobGroup(executorId); //执行器主键ID
        xxlJobInfo.setJobDesc(jobDesc);
        Date now = new Date();
        xxlJobInfo.setAddTime(now);
        xxlJobInfo.setUpdateTime(now);
        xxlJobInfo.setAuthor("admin"); //负责人
        xxlJobInfo.setAlarmEmail("1716536037@qq.com"); //报警邮箱
        xxlJobInfo.setScheduleType(scheduleType.getCode()); //调度类型
        xxlJobInfo.setScheduleConf(scheduleConf); //调度配置 CRON表达式或者是一个速值
        xxlJobInfo.setExecutorRouteStrategy("FIRST"); // 执行器路由策略
        xxlJobInfo.setExecutorHandler(executorHandler); //任务handler名称
        xxlJobInfo.setExecutorParam(executorParam); //任务参数,这里可以传递对象的json格式等信息
        xxlJobInfo.setMisfireStrategy("DO_NOTHING"); //调度过期策略
        xxlJobInfo.setExecutorBlockStrategy("SERIAL_EXECUTION");// 阻塞处理策略
        xxlJobInfo.setGlueType("BEAN");
        Map<String, Object> map = BeanUtil.beanToMap(xxlJobInfo);
        MultiValueMap<String, Object> params = new LinkedMultiValueMap<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if(value!=null){
                params.set(key,value.toString());
            }

        }
        XxlJobResponse res = Post(params, addTaskURL);
        String taskId =  Objects.requireNonNull(res.getContent()).toString(); //这里拿到的是新创建的任务id
        //使用这个拿到的任务id去运行任务
        runTask(taskId);
    }
    //发送请求
    private XxlJobResponse Post(MultiValueMap<String,Object> body,String url) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("XXL-JOB-ACCESS-TOKEN", accessToken);
        headers.set("Cookie",token);
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        RequestEntity<Object> requestEntity=new RequestEntity<>(body,headers,HttpMethod.POST,URI.create(url));
        return restTemplate.postForObject(url, requestEntity, XxlJobResponse.class);
    }
    //运行任务
    public void runTask(String taskId){
        MultiValueMap<String,Object> body=new LinkedMultiValueMap<>();
        body.set("id",taskId);
        Post(body,runTaskURL);

    }
    //删除任务
    public void removeTask(Long taskId){
        MultiValueMap<String,Object> body=new LinkedMultiValueMap<>();
        body.set("id",taskId);
        Post(body,removeURL);
    }
}
