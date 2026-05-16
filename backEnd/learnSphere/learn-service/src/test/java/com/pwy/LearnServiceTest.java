package com.pwy;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.MybatisMapWrapperFactory;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.pwy.entity.XxlJobInfo;
import com.pwy.entity.XxlJobResponse;
import com.xxl.job.core.context.XxlJobHelper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


@SpringBootTest(classes = LearnServiceApplication.class)
public class LearnServiceTest {
    @Autowired
    private RestTemplate restTemplate;
    @Value(value = "${xxl.job.admin.addresses}")
    private String domain; //请求基本路径
    @Value(value = "${xxl.job.admin.accessToken}")
    private String accessToken; //访问权限

    //测试创建一个任务
    @Test
    public void testCreateTask() {
        String url = domain + "/jobinfo/add"; //请求路径
        //  构造请求头
        HttpHeaders headers = new HttpHeaders();
        headers.set("XXL-JOB-ACCESS-TOKEN", accessToken);
        headers.set("Cookie","sidebar_status=open;xxl_job_login_token=eyJ1c2VySWQiOiIyIiwiZXhwaXJlVGltZSI6MCwic2lnbmF0dXJlIjoiOTk2OTQwYThkM2IwNDcwMGEyOTY2NTkxNjk4OGM5NDgifQ");
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        // 构造请求体
        XxlJobInfo xxlJobInfo = new XxlJobInfo(); //请求头参数
        xxlJobInfo.setJobGroup(4); //执行器主键ID
        xxlJobInfo.setJobDesc("通过api添加任务");
        Date now = new Date();
        xxlJobInfo.setAddTime(now);
        xxlJobInfo.setUpdateTime(now);
        xxlJobInfo.setAuthor("admin"); //负责人
        xxlJobInfo.setAlarmEmail("1716536037@qq.com"); //报警邮箱
        xxlJobInfo.setScheduleType("CRON"); //调度类型
        xxlJobInfo.setScheduleConf("0/5 0/1 * * * ?"); //调度配置 CRON表达式
        xxlJobInfo.setExecutorRouteStrategy("FIRST"); // 执行器路由策略
        xxlJobInfo.setExecutorHandler("testHandler"); //任务handler名称
        xxlJobInfo.setExecutorParam("pwy"); //任务参数
        xxlJobInfo.setMisfireStrategy("DO_NOTHING"); //调度过期策略
        xxlJobInfo.setExecutorBlockStrategy("SERIAL_EXECUTION");// 阻塞处理策略
        xxlJobInfo.setGlueType("BEAN");
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();

        Map<String, Object> map = BeanUtil.beanToMap(xxlJobInfo);
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if(value!=null){
                params.set(key,value.toString());
            }

        }
        RequestEntity<Object> requestEntity = new RequestEntity<>(params, headers, HttpMethod.POST, URI.create(url));
        ResponseEntity<XxlJobResponse> response = restTemplate.exchange(requestEntity, XxlJobResponse.class);
        System.out.println(response.getBody().getContent());

    }

    //登录xxl-job
    @Test
    public void testLoginXxlJob() {
        String url = domain + "/auth/doLogin?userName={userName}&password={password}";
        String userName = "bosspwy";
        String password = "123456";
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, null, String.class, Map.of("userName", userName, "password", password));
        String loginRes = response.getHeaders().get("Set-Cookie").get(0);
        String regex = "xxl_job_login_token=.*?;";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(loginRes);
        if (!matcher.find()) return;
        String group = matcher.group();
        String token = group.substring(20, group.length() - 1);
        System.out.println(token);
    }
    //测试运行任务
    @Test
    public void testRun(){
        String url = domain + "/jobinfo/start";
        HttpHeaders headers = new HttpHeaders();
        headers.set("XXL-JOB-ACCESS-TOKEN", accessToken);
        headers.set("Cookie","sidebar_status=open;xxl_job_login_token=eyJ1c2VySWQiOiIyIiwiZXhwaXJlVGltZSI6MCwic2lnbmF0dXJlIjoiNjA2MzA3NWQ2YmE0NDQzNmFiM2ZhNDI5Yjg5MDcwMjUifQ");
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String,Integer> map=new LinkedMultiValueMap<>();
        map.set("id",17);
        RequestEntity<Object> requestEntity=new RequestEntity<>(map,headers,HttpMethod.POST,URI.create(url));
        String res = restTemplate.postForObject(url, requestEntity, String.class);
        System.out.println(res);
    }


}
