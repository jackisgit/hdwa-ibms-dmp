package com.redxun.dmp.kafka;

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

    @Autowired
    private KafkaTemplate kafkaTemplate;


    /**
     * 发送kafka消息
     *
     * @param message
     * @param <K>
     * @param <T>
     */
    public <K, T> void sendMessage(T message) {
        String topic = ((MessageDto) message).getTopic();
        ListenableFuture<SendResult<K, T>> listenableFuture = kafkaTemplate.send(topic, message);
        //成功回调
        SuccessCallback<SendResult<K, T>> successCallback = result -> log.warn("发送成功,topic:{},message:{}", topic, message);
        //失败回调
        FailureCallback failureCallback = e -> {
            log.error("发送失败,topic:{},message:{}", topic, message);
            throw new RuntimeException(e);
        };
        listenableFuture.addCallback(successCallback, failureCallback);
    }

    /**
     * 发送kafka消息，带key
     *
     * @param message
     * @param <K>
     * @param <T>
     */
    public <K, T> void sendMessageAndKey(T message, String key) {
        String topic = ((MessageDto) message).getTopic();
        ListenableFuture<SendResult<K, T>> listenableFuture = kafkaTemplate.send(topic, key, message);
        //成功回调
        SuccessCallback<SendResult<K, T>> successCallback = result -> log.warn("发送成功,topic:{},key:{},message:{}", topic, key, message);
        //失败回调
        FailureCallback failureCallback = e -> {
            log.error("发送失败,topic:{},key{},message:{}", topic, key, message);
            throw new RuntimeException(e);
        };
        listenableFuture.addCallback(successCallback, failureCallback);
    }
}
