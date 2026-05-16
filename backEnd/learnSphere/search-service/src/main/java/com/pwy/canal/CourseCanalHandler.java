package com.pwy.canal;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.UpdateRequest;
import com.alibaba.otter.canal.client.CanalConnector;
import com.alibaba.otter.canal.client.CanalConnectors;
import com.alibaba.otter.canal.protocol.CanalEntry;
import com.alibaba.otter.canal.protocol.Message;
import com.google.protobuf.ByteString;
import com.google.protobuf.InvalidProtocolBufferException;
import com.pwy.constants.RedisConstant;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.client.RequestOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class CourseCanalHandler {

    private static final CanalConnector canalConnector;

    @Autowired
    private ElasticsearchClient esClient;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Value(value = "${es.course-index}")
    private String INDEX_NAME;
    static {
        canalConnector= CanalConnectors.newSingleConnector(
                new InetSocketAddress("192.168.204.133",11111),
                "example","",""
        );
        canalConnector.connect();
        canalConnector.subscribe("ls_course.course"); //监控课程表
    }
    @Async
    public void run() {
        while (true){
            try {
                Message message = canalConnector.get(100); //一次获取100条数据变更事件
                List<CanalEntry.Entry> entries = message.getEntries();
                if(entries.isEmpty()){
                    Thread.sleep(500);
                    continue;
                }
                for (CanalEntry.Entry event : entries) {
                    String tableName = event.getHeader().getTableName(); //表名
                    CanalEntry.EntryType entryType = event.getEntryType(); //事件类型
                    if(entryType.equals(CanalEntry.EntryType.ROWDATA)){   //当事件类型为"ROWDATA"时代表是数据行变化,我们正是监听这个事件
                        ByteString storeValue = event.getStoreValue(); //二进制数据
                        //反序列化
                        CanalEntry.RowChange rowChange = CanalEntry.RowChange.parseFrom(storeValue);
                        CanalEntry.EventType eventType = rowChange.getEventType(); //操作类型,增删改等
                        List<CanalEntry.RowData> rowDatasList = rowChange.getRowDatasList();
                        for (CanalEntry.RowData rowData : rowDatasList) {
                            List<CanalEntry.Column> beforeColumnsList = rowData.getBeforeColumnsList(); //变化之前的数据
                            Map<String,Object> beforeMap=new HashMap<>();
                            for (CanalEntry.Column before : beforeColumnsList) {
                                String name = before.getName();
                                String value = before.getValue();
                                beforeMap.put(name,value);
                            }
                            List<CanalEntry.Column> afterColumnsList = rowData.getAfterColumnsList(); //变化之后的数据
                            Map<String,Object> afterMap=new HashMap<>();
                            for (CanalEntry.Column after : afterColumnsList) {
                                String name = after.getName();
                                String value = after.getValue();
                                afterMap.put(name,value);
                            }

                            log.info("操作表：{},操作类型：{}",tableName,eventType);
                            String before_join_number = (String) beforeMap.get("join_number");
                            String after_join_number =(String) afterMap.get("join_number"); //课程参与人数
                            log.info("变化前参与人数：{}",before_join_number);
                            log.info("变化后参与人数：{}",after_join_number);
                            String before_remark_count =(String) beforeMap.get("remark_count");
                            String after_remark_count =(String)afterMap.get("remark_count"); //课程评论人数
                            log.info("变化前评论人数：{}",before_remark_count);
                            log.info("变化后评论人数：{}",after_remark_count);
                            Map<String,Object> synMap=new HashMap<>();
                            if(before_join_number!=null&&!after_join_number.equals(before_join_number)){
                                synMap.put("joinNumber",after_join_number);
                            }
                            if(before_remark_count!=null&&!after_remark_count.equals(before_remark_count)){
                                synMap.put("remarkCount",after_remark_count);
                            }
                            //参与人数发生了变化,同步到es和redis
                            String courseId =(String) afterMap.get("id");
                            if(!synMap.isEmpty()) synchronousEsAndRedis(courseId,synMap);

                            Thread.sleep(200);
                        }
                    }

                }

            }catch (Exception e){
                e.printStackTrace();
            }

        }
    }
    public void synchronousEsAndRedis(String courseId, Map<String, Object> data) {
        // 8.x 使用 UpdateRequest.of() 构建器
        UpdateRequest<Map<String, Object>, Map<String, Object>> request = UpdateRequest.of(u -> u
                .index(INDEX_NAME)
                .id(courseId)
                .doc(data)
        );

        String key = RedisConstant.COURSE_CHANGEFUL_KEY_PRE + courseId;
        try {
            redisTemplate.opsForHash().putAll(key, data);
            // 8.x 使用 ElasticsearchClient 直接执行，无需 RequestOptions
            esClient.update(request, Map.class);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
