package com.redxun.dmp.kafka;

import com.alibaba.nacos.api.config.annotation.NacosValue;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.springframework.util.concurrent.FailureCallback;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.SuccessCallback;

/**
 * @author cgd
 * @date 2023年08月07日 9:06 AM
 */
@Slf4j
@Component
public class KafkaProducer {

    @NacosValue(value = "${kafka.topic.dmpToSdk}", autoRefreshed = true)
    private String topic;

    @Autowired
    private KafkaTemplate kafkaTemplate;


    public <K, T> void sendMessage(T message) {
        // TODO: 2023/8/8 测试先从请求中去topic 
        String topic = ((MessageDto) message).getTopic();
        log.info("send kafka message,topic:{},message:{}", topic, message);
        ListenableFuture<SendResult<K, T>> listenableFuture = kafkaTemplate.send(topic, message);

        //成功回调
        SuccessCallback<SendResult<K, T>> successCallback = result -> log.info("发送成功,topic:{},message:{}", topic, message);

        //失败回调
        FailureCallback failureCallback = e -> {
            log.error("发送失败,topic:{},message:{}", topic, message);
            throw new RuntimeException(e);
        };
        listenableFuture.addCallback(successCallback, failureCallback);
    }
}
