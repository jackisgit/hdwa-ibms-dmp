package com.redxun.dmp.kafka;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.api.config.annotation.NacosValue;
import com.redxun.core.util.redis.RedisLock;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.constant.CacheConstant;
import com.redxun.dmp.entity.param.InterfaceParam;
import com.redxun.dmp.service.ConfigEnginInfoDeviceMappingService;
import com.redxun.dmp.service.FuseDataAndInterfaceService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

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
    private KafkaProducer kafkaProducer;

    @NacosValue(value = "${kafka.topic.dmpToDmp}", autoRefreshed = true)
    private String dmpToDmpTopic;

    @NacosValue(value = "${kafka.topic.dmpToSdk}", autoRefreshed = true)
    private String dmpToSdkTopic;

    @NacosValue(value = "${kafka.cache.consumeFlagTimOut}", autoRefreshed = true)
    private Integer cacheKafkaConsumeFlagTimOut;

    @NacosValue(value = "${kafka.cache.toSdkLockTimOut}", autoRefreshed = true)
    private Integer cacheKafkaToSdkLockTimeOut;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private ConfigEnginInfoDeviceMappingService configEnginInfoDeviceMappingService;

    /**
     * 监听实施端消息，只有一个节点消费数据，下载数据
     */
    @KafkaListener(topics = {"${kafka.topic.buildToDmp}"}, groupId = "${spring.kafka.consumer.properties.group.dmp}")
    public void downLoadData(ConsumerRecord<String, String> record) {
        log.warn("=======开始消费实施端消息：{}", record.value());
        MessageDto msg = JSONObject.parseObject(record.value(), MessageDto.class);
        //验证广场id是否在配置中
        String projectIds = redisTemplate.opsForValue().get(CacheConstant.WD_PROJECT_IDS);
        if (StringUtils.isEmpty(projectIds)) {
            log.warn("=======项目id配置不存在=======");
            return;
        }
        if (!projectIds.contains(msg.getProjectId())) {
            log.warn(msg.getProjectId() + "=======此次同步不执行，项目id未配置");
            return;
        }
        //同一个广场，限制消费频率
        String key = BaseDecConstant.WD + "_" + msg.getProjectId() + "_" + CacheConstant.KAFKA_CONSUME_FLAG;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            log.warn(msg.getProjectId() + "=======此次同步不执行，限制同步间隔" + cacheKafkaConsumeFlagTimOut + "秒");
            return;
        } else {
            RedisLock.lock(key, cacheKafkaConsumeFlagTimOut);
        }
        Runnable task = () -> {
            //下载数据到redis
            boolean flag = fuseDataAndInterfaceService.downLoadData(new InterfaceParam(BaseDecConstant.WD, msg.getProjectId()));
            //下载操作没有异常才进行计算
            if (flag) {
                log.warn(msg.getProjectId() + "=======通知所有dmp节点刷新数据");
                MessageDto messageDto = new MessageDto();
                messageDto.setTopic(dmpToDmpTopic);
                messageDto.setProjectId(msg.getProjectId());
                messageDto.setGroupCode(BaseDecConstant.WD);
                messageDto.setMessage("重新计算接口数据");
                kafkaProducer.sendMessage(messageDto);
            } else {
                log.error("=======" + msg.getProjectId() + "：下载数据库数据到redis失败=======");
            }
        };
        //执行异步任务
        taskExecutor.execute(task);
    }

    /**
     * 监听自己消息，所有节点需要重新计算数据
     */
    @KafkaListener(topics = {"${kafka.topic.dmpToDmp}"}, groupId = "${spring.kafka.consumer.properties.group.id}")
    public void receiveSsMsg(ConsumerRecord<String, String> record) {
        log.warn("=======开始消费dmp消息：{}", record.value());
        MessageDto msg = JSONObject.parseObject(record.value(), MessageDto.class);
        Runnable task = () -> {
            //融合物理世界数据和动态接口数据
            boolean flag = fuseDataAndInterfaceService.fuseDataAndApi(new InterfaceParam(msg.getGroupCode(), msg.getProjectId()));
            if (flag) {
                //使用分布式锁实现只有一个节点给边端发消息
                String key = BaseDecConstant.WD + "_" + msg.getProjectId() + "_" + BaseDecConstant.DMP_LOCK;
                if (RedisLock.lock(key, cacheKafkaToSdkLockTimeOut)) {
                    log.warn(msg.getProjectId() + "=======通知sdk拉取数据");
                    MessageDto messageDto = new MessageDto();
                    messageDto.setTopic(dmpToSdkTopic);
                    messageDto.setProjectId(msg.getProjectId());
                    messageDto.setGroupCode(msg.getGroupCode());
                    messageDto.setMessage("下载最新数据");
                    kafkaProducer.sendMessage(messageDto);

                    //更新工程信息化数据映射
                    configEnginInfoDeviceMappingService.batchBiz(msg.getProjectId());
                }
            } else {
                log.error("=======" + msg.getProjectId() + "：重新计算数据失败=======");
            }
        };
        //执行异步任务
        taskExecutor.execute(task);
    }


    /**
     * @Description 监听业务接口消息（暂不启用）
     * @author cgd
     * @date 2023/8/7 1:42 PM
     */
  /*  @KafkaListener(topics = {"${kafka.topic.sdkToDmp}"}, groupId = "${spring.kafka.consumer.properties.group.id}")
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
    }*/

}
