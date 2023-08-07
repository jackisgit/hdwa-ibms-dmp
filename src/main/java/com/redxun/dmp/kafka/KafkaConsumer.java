package com.redxun.dmp.kafka;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * @author cgd
 * @date 2023年08月07日 9:06 AM
 */
@Slf4j
@Component
public class KafkaConsumer {


    /**
     * @Description:监听实施端消息
     * @author cgd
     * @date 2023/8/7 1:42 PM
     */
    @KafkaListener(topics = {"${kafka.topic.shishi}"}, groupId = "${spring.kafka.consumer.properties.group.id}")
    public void receiveSsMsg(ConsumerRecord<String, String> record) {
        log.info("接收到实施消息：{}", record.value());
        MessageDto msg = JSONObject.parseObject(record.value(), MessageDto.class);
    }


    /**
     * @Description:监听云端消息
     * @author cgd
     * @date 2023/8/7 1:42 PM
     */
    @KafkaListener(topics = {"${kafka.topic.huiyun}"}, groupId = "${spring.kafka.consumer.properties.group.id}")
    public void receiveHyMsp(ConsumerRecord<String, String> record) {
        log.info("接收到慧云消息：{}", record.value());
    }

}
