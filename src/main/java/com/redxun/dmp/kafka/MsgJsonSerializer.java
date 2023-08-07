package com.redxun.dmp.kafka;

import com.alibaba.fastjson.JSON;
import org.apache.kafka.common.serialization.Serializer;

import java.util.Map;

/**
 * @author cgd
 * @Description:消息序列化
 * @date 2023/8/7 11:09 AM
 */
public class MsgJsonSerializer implements Serializer<MessageDto> {

    @Override
    public void configure(Map<String, ?> configs, boolean isKey) {

    }

    @Override
    public byte[] serialize(String topic, MessageDto msg) {
        return JSON.toJSONBytes(msg);
    }

    @Override
    public void close() {
    }
}

