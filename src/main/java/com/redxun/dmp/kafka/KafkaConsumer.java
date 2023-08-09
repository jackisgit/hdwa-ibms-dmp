package com.redxun.dmp.kafka;

import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.constant.CacheConstant;
import com.redxun.dmp.entity.param.InterfaceParam;
import com.redxun.dmp.entity.repository.PathDataContainer;
import com.redxun.dmp.service.FuseDataAndInterfaceService;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author cgd
 * @date 2023年08月07日 9:06 AM
 */
@Slf4j
@Component
public class KafkaConsumer {

    @Qualifier("taskExecutor")
    @Autowired
    private TaskExecutor taskExecutor;

    @Autowired
    private FuseDataAndInterfaceService fuseDataAndInterfaceService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    /**
     * @Description 监听实施端消息
     * @author cgd
     * @date 2023/8/7 1:42 PM
     */
    @KafkaListener(topics = {"${kafka.topic.buildToDmp}"}, groupId = "${spring.kafka.consumer.properties.group.id}")
    public void receiveSsMsg(ConsumerRecord<String, String> record) {
        log.warn("=======开始消费实施端消息：{}", record.value());
        MessageDto msg = JSONObject.parseObject(record.value(), MessageDto.class);
        Runnable task = () -> {
            //刷新数据
            fuseDataAndInterfaceService.allMain(new InterfaceParam(msg.getGroupCode(), msg.getProjectId()));
            // TODO: 2023/8/8 通知业务接口服务拉取数据
            log.warn(msg.getProjectId() + "通知业务接口服务拉取数据");
        };
        //执行异步任务
        taskExecutor.execute(task);
    }


    /**
     * @Description 监听业务接口消息
     * @author cgd
     * @date 2023/8/7 1:42 PM
     */
    @KafkaListener(topics = {"${kafka.topic.sdkToDmp}"}, groupId = "${spring.kafka.consumer.properties.group.id}")
    public void receiveHyMsp(ConsumerRecord<String, String> record) {
        log.warn("=======开始消费业务接口消息：{}", record.value());
        MessageDto msg = JSONObject.parseObject(record.value(), MessageDto.class);
        log.warn(msg.getProjectId() + "*********开始清理数据仓库*****");
        //清理数据仓库
        PathDataContainer.projectMap.remove(msg.getProjectId());
        //清理redis
        log.warn(msg.getProjectId() + "*********开始清理redis*****");
        List<String> redisKey = new ArrayList<>();
        redisKey.add(msg.getGroupCode() + "_" + msg.getProjectId() + "_" + CacheConstant.CLASS_DEFINER);
        redisKey.add(msg.getGroupCode() + "_" + msg.getProjectId() + "_" + CacheConstant.POINT_DEFINER);
        redisKey.add(msg.getGroupCode() + "_" + msg.getProjectId() + "_" + CacheConstant.OBJECT);
        redisKey.add(msg.getGroupCode() + "_" + msg.getProjectId() + "_" + CacheConstant.RELATION);
        redisTemplate.delete(redisKey);
    }

}
