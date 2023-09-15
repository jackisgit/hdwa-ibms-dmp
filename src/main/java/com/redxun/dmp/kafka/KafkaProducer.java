package com.redxun.dmp.kafka;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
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
        try {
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
        } catch (Exception e) {
            log.info("发送消息异常,消息内容:{} ,异常信息:{}", JSON.toJSONString(message), ExceptionUtils.getStackTrace(e));
        }
    }
}
