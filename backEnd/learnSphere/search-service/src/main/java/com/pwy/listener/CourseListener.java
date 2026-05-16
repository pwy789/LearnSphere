package com.pwy.listener;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.IndexRequest;
import com.pwy.clients.CourseClient;
import com.pwy.common.Result;
import com.pwy.constants.RabbitMqConstant;
import com.pwy.constants.RedisConstant;
import com.pwy.entity.CourseDetail;
import com.pwy.entity.CourseToCache;
import com.pwy.entity.CourseToIndex;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.client.RequestOptions;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;


@Slf4j
@Component
public class CourseListener {

    private static final DefaultRedisScript<Long> COURSE_TO_CACHE_SCRIPT;
    @Value("${es.course-index}")
    private String indexName;

    static {
        COURSE_TO_CACHE_SCRIPT=new DefaultRedisScript<>();
        COURSE_TO_CACHE_SCRIPT.setLocation(new ClassPathResource("CourseToCache.lua"));
        COURSE_TO_CACHE_SCRIPT.setResultType(Long.class);
    }

    @Autowired
    private ElasticsearchClient esClient;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private CourseClient courseClient;

    @RabbitListener(queues = RabbitMqConstant.PUBLISH_COURSE_QUEUE)
   //将课程添加至索引以及缓存
    public void addCourseIndexCache(Message message) throws IOException {
        byte[] body = message.getBody();
        String courseId = StrUtil.utf8Str(body);

        // TODO: 2025-06-29  首先获取到课程详情信息
        CourseDetail courseDetail = courseClient.getCourseDetail(courseId);
        // TODO: 2025-06-29  将课程信息加入到缓存
        CourseToCache courseToCache = BeanUtil.copyProperties(courseDetail, CourseToCache.class);
        courseToCache.setTeacherId(courseDetail.getTeacherInfo().getId());
        courseToCache.setTeacherName(courseDetail.getTeacherInfo().getName());
        courseToCache.setAvatar(courseDetail.getTeacherInfo().getAvatar());
        courseToCache.setSchool(courseDetail.getTeacherInfo().getSchool());
        //这里添加缓存以及设置有效期,需要保证原子性
        toCache(courseToCache);
        // TODO: 2025-06-29 将课程信息加入到索引库
        CourseToIndex courseToIndex = BeanUtil.copyProperties(courseDetail, CourseToIndex.class);
        courseToIndex.setSchool(courseDetail.getTeacherInfo().getSchool());
        courseToIndex.setTeacherName(courseDetail.getTeacherInfo().getName());
        courseToIndex.setAvatar(courseDetail.getTeacherInfo().getAvatar());
        courseToIndex.setTeacherId(courseDetail.getTeacherInfo().getId().toString());
        addCourseToIndex(courseToIndex);
        //发送执行成功回调
        courseClient.coursePublishCallback(Map.of("code","200","messageId",message.getMessageProperties().getMessageId()));
    }

    //课程缓存重建
    @RabbitListener(queues = RabbitMqConstant.COURSE_TO_CACHE_QUEUE)
    public void cacheRebuild(CourseToCache courseToCache){
         toCache(courseToCache);
    }

    private  void toCache( CourseToCache courseToCache) {
        String courseId=courseToCache.getId();
        List<String> keys=new ArrayList<>(); //包含两个键,一个是基本信息key,一个是变更频繁的hash结构key
        Collections.addAll(keys,RedisConstant.COURSE_DETAIL_KEY_PRE+ courseId,RedisConstant.COURSE_CHANGEFUL_KEY_PRE+ courseId);
        List<String> args=new ArrayList<>();
        //课程基本信息,这种不变的数据存入value数据结构即可,而购买人数这种经常变的数据,使用hash结构,适合修改变更
        String courseBaseInfoJson = JSONUtil.toJsonStr(courseToCache);
        args.add(RedisConstant.COURSE_DETAIL_KEY_TTL.toString()); //过期时间
        args.add(courseBaseInfoJson); //课程基本信息的json格式
        args.add(RedisConstant.COURSE_CHANGEFUL_FIELD_JOINNUMBER); //hash的field,参数人数field
        Integer joinNumber = courseToCache.getJoinNumber();  //参与人数值
        if(joinNumber==null){
            args.add("0");
        }else {
            args.add(joinNumber.toString());
        }
        args.add(RedisConstant.COURSE_CHANGEFUL_FIELD_REMARKCOUNT); //评论人数field
        args.add(courseToCache.getRemarkCount()); //评论人数值
        redisTemplate.execute(COURSE_TO_CACHE_SCRIPT,keys,args.toArray());
    }

    private void addCourseToIndex(CourseToIndex course) throws IOException {
        // 8.x 使用 IndexRequest.of() 构建器
        IndexRequest<CourseToIndex> request = IndexRequest.of(i -> i
                .index(indexName)
                .id(course.getId())
                .document(course)
        );

        // 8.x 使用 ElasticsearchClient 直接执行，无需 RequestOptions 和 JSON 手动序列化
        esClient.index(request);
    }

}
