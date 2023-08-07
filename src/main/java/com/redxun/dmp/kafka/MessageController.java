package com.redxun.dmp.kafka;

import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author cgd
 * @Description: 测试消息发送
 * @date 2023/8/7 9:17 AM
 */
@RequestMapping("/msg")
@RestController
public class MessageController {

    @Autowired
    private KafkaProducer kafkaProducer;

    @PostMapping("/send")
    public JsonResult sendMsg(@RequestBody MessageDto msg) {
        kafkaProducer.sendMessage(msg);
        return JsonPageResult.getSuccess("返回数据成功!");
    }
}
