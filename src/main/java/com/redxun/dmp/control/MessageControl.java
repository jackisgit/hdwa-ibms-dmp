package com.redxun.dmp.control;

import com.alibaba.nacos.api.config.annotation.NacosValue;
import com.baomidou.mybatisplus.extension.api.R;
import com.redxun.dmp.kafka.KafkaProducer;
import com.redxun.dmp.kafka.MessageDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author abao
 * @since 2023/9/19
 * 消息控制器
 */
@Slf4j
@RestController
@RequestMapping("/message")
public class MessageControl {

    @Autowired
    private KafkaProducer kafkaProducer;

    @NacosValue(value = "${kafka.topic.dmpToSdk}", autoRefreshed = true)
    private String dmpToSdkTopic;

    /**
     * 云端系统调用发送消息给边端下载最新数据，目前是逻辑编组调用，边端只下载逻辑编组数据
     *
     * @param messageDto
     * @return
     */
    @PostMapping("/sendSdkPullDataMgsFeign")
    public Object sendSdkPullDataMgsFeign(@RequestBody MessageDto messageDto) {
        log.warn(messageDto.getProjectId() + "=======接口调用-通知业务接口服务拉取数据");
        messageDto.setTopic(dmpToSdkTopic);
        messageDto.setProjectId(messageDto.getProjectId());
        messageDto.setMessage("接口调用-下载最新数据");
        messageDto.setMsgType("1");
        kafkaProducer.sendMessage(messageDto);
        return R.ok("ok");
    }
}
