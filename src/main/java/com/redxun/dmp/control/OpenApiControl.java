package com.redxun.dmp.control;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.api.config.annotation.NacosValue;
import com.baomidou.mybatisplus.extension.api.R;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.constant.CacheConstant;
import com.redxun.dmp.entity.param.*;
import com.redxun.dmp.kafka.KafkaProducer;
import com.redxun.dmp.kafka.MessageDto;
import com.redxun.dmp.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author abao
 * @since 2023/9/11
 * 边端程序调用白名单
 */
@Slf4j
@RestController
@RequestMapping("/openApi")
public class OpenApiControl {

    @Autowired
    private ClassDefinerService classDefinerService;

    @Autowired
    private ObjectDataService objectDataService;

    @Autowired
    private PathApiService pathApiService;

    @Autowired
    private PointDefinerService pointDefinerService;

    @Autowired
    private RelationService relationService;

    @Autowired
    private KafkaProducer kafkaProducer;

    @Autowired
    private FuseDataAndInterfaceService fuseDataAndInterfaceService;

    @NacosValue(value = "${kafka.topic.dmpToSdk}", autoRefreshed = true)
    private String dmpToSdkTopic;

    @NacosValue(value = "${kafka.topic.dmpToDmp}", autoRefreshed = true)
    private String dmpToDmpTopic;

    @NacosValue(value = "${kafka.topic.buildToDmp}", autoRefreshed = true)
    private String buildToDmp;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private ConfigApiService configApiService;

    @Autowired
    private ConfigEnginInfoDeviceMappingService configEnginInfoDeviceMappingService;

    /**
     * 查询类型定义数据
     *
     * @param param
     * @return
     */
    @PostMapping("/listClassDefiner")
    public Object listClassDefiner(@RequestBody ClassDefinerParam param) {
        return classDefinerService.listClassDefiner(param);
    }

    /**
     * 查询点位定义数据
     *
     * @param param
     * @return
     */
    @RequestMapping("/listPointDefiner")
    public Object listPointDefiner(@RequestBody PointDefinerParam param) {
        return pointDefinerService.listPointDefiner(param);
    }

    /**
     * 查询对象数据
     *
     * @param param
     * @return
     */
    @PostMapping("/listObjectData")
    public Object listObjectData(@RequestBody ObjectParam param) {
        return objectDataService.listObjectData(param);
    }

    /**
     * 查询sdk接口数据
     *
     * @param param
     * @return
     */
    @PostMapping("/getConfigApi")
    public Object getConfigApi(@RequestBody ConfigApiParam param) {
        return configApiService.getConfigApi(param);
    }

    /**
     * 查询关系数据
     *
     * @param param
     * @return
     */
    @RequestMapping("/listRelationData")
    public Object listRelationData(@RequestBody RelationParam param) {
        return relationService.listRelationData(param);
    }


    /**
     * 路径查询接口
     *
     * @param param
     * @return
     */
    @PostMapping(path = {"/post"})
    public Object post(@RequestBody PathApiParam param) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(BaseDecConstant.DATA, pathApiService.post(param));
        return jsonObject;
    }


    /**
     * 模拟实施端发送消息
     *
     * @param msg
     * @return
     */
    @PostMapping("/send")
    public Object sendMsg(@RequestBody MessageDto msg) {
        kafkaProducer.sendMessage(msg);
        return "ok";
    }

    /**
     * 融合物理世界数据和动态接口数据
     *
     * @return
     */
    @PostMapping("/fuseDataAndApi")
    public Object fuseDataAndApi(@RequestBody Map<String, String> map) {
        InterfaceParam param = new InterfaceParam(map.get(BaseDecConstant.GROUP_CODE), map.get(BaseDecConstant.PROJECT_ID));
        return fuseDataAndInterfaceService.fuseDataAndApi(param);
    }

    /**
     * 全流程步骤
     *
     * @return
     */
    @PostMapping("/allMain")
    public Object allMain(@RequestBody Map<String, String> map) {
        InterfaceParam param = new InterfaceParam(map.get(BaseDecConstant.GROUP_CODE), map.get(BaseDecConstant.PROJECT_ID));
        return fuseDataAndInterfaceService.allMain(param);
    }


    /**
     * 通知云端所有广场所有节点重新加载数据，主要是加载新的接口数据，同时边端接口也会下载最新数据
     *
     * @return
     */
    @GetMapping("/sendDmpApiMgsAll")
    public Object sendDmpApiMgsAll() {
        log.warn("=======DMP-所有广场-计算数据");
        String[] isd = getProjectIds().split(",");
        for (String s : isd) {
            MessageDto messageDto = new MessageDto();
            messageDto.setTopic(dmpToDmpTopic);
            messageDto.setProjectId(s);
            messageDto.setGroupCode(BaseDecConstant.WD);
            messageDto.setMessage("DMP-所有广场-计算数据");
            kafkaProducer.sendMessage(messageDto);
        }
        return R.ok("ok");
    }

    /**
     * 云端单个广场计算数据
     *
     * @param projectId
     * @return
     */
    @GetMapping("/sendDmpApiMgs")
    public Object sendDmpApiMgs(String projectId) {
        log.warn("=======DMP-单个广场-计算数据");
        MessageDto messageDto = new MessageDto();
        messageDto.setTopic(dmpToDmpTopic);
        messageDto.setProjectId(projectId);
        messageDto.setGroupCode(BaseDecConstant.WD);
        messageDto.setMessage("DMP-单个广场-计算数据");
        kafkaProducer.sendMessage(messageDto);
        return R.ok("ok");
    }

    /**
     * 通知云端所有广场下载最新数据，同时边端接口也会下载最新数据
     *
     * @return
     */
    @GetMapping("/sendDmpMgsAll")
    public Object sendDmpMgsAll() {
        log.warn("=======DMP-所有广场-全流程");
        String[] isd = getProjectIds().split(",");
        for (String s : isd) {
            MessageDto messageDto = new MessageDto();
            messageDto.setTopic(buildToDmp);
            messageDto.setProjectId(s);
            messageDto.setGroupCode(BaseDecConstant.WD);
            messageDto.setMessage("DMP-所有广场-全流程");
            kafkaProducer.sendMessage(messageDto);
        }
        return R.ok("ok");
    }

    /**
     * 单个广场全流程
     *
     * @return
     */
    @GetMapping("/sendDmpMgs")
    public Object sendDmpMgs(String projectId) {
        log.warn("=======DMP-单个广场-全流程");
        MessageDto messageDto = new MessageDto();
        messageDto.setTopic(buildToDmp);
        messageDto.setProjectId(projectId);
        messageDto.setGroupCode(BaseDecConstant.WD);
        messageDto.setMessage("DMP-单个广场-全流程");
        kafkaProducer.sendMessage(messageDto);
        return R.ok("ok");
    }


    /**
     * 通知边端所有广场下载接口数据
     *
     * @return
     */
    @GetMapping("/sendSdkApiMgsAll")
    public Object sendSdkApiMgsAll() {
        log.warn("=======SDK-所有广场-数据更新-下载接口数据");
        String[] isd = getProjectIds().split(",");
        for (String s : isd) {
            MessageDto messageDto = new MessageDto();
            messageDto.setTopic(dmpToSdkTopic);
            messageDto.setProjectId(s);
            messageDto.setMessage("SDK-所有广场-数据更新-下载API数据");
            messageDto.setMsgType("2");
            kafkaProducer.sendMessage(messageDto);
        }
        return R.ok("ok");
    }

    /**
     * 通知边端单个广场下载接口数据
     *
     * @return
     */
    @GetMapping("/sendSdkApiMgs")
    public Object sendSdkApiMgs(String projectId) {
        log.warn("=======SDK-单个广场-数据更新-下载API数据");
        MessageDto messageDto = new MessageDto();
        messageDto.setTopic(dmpToSdkTopic);
        messageDto.setProjectId(projectId);
        messageDto.setMessage("SDK-单个广场-数据更新-下载API数据");
        messageDto.setMsgType("2");
        kafkaProducer.sendMessage(messageDto);
        return R.ok("ok");
    }


    /**
     * 通知边端所有广场下载所有数据
     *
     * @return
     */
    @GetMapping("/sendSdkMgsAll")
    public Object sendSdkMgsAll() {
        log.warn("=======SDK-所有广场-数据更新-下载ALL数据");
        String[] isd = getProjectIds().split(",");
        for (String s : isd) {
            MessageDto messageDto = new MessageDto();
            messageDto.setTopic(dmpToSdkTopic);
            messageDto.setProjectId(s);
            messageDto.setMessage("SDK-所有广场-数据更新-下载ALL数据");
            messageDto.setMsgType("0");
            kafkaProducer.sendMessage(messageDto);
        }
        return R.ok("ok");
    }


    /**
     * 通知边端单个广场下载所有数据
     *
     * @return
     */
    @GetMapping("/sendSdkMgs")
    public Object sendSdkMgs(String projectId) {
        log.warn("=======SDK-单个广场-数据更新-下载ALL数据");
        MessageDto messageDto = new MessageDto();
        messageDto.setTopic(dmpToSdkTopic);
        messageDto.setProjectId(projectId);
        messageDto.setMessage("SDK-单个广场-数据更新-下载ALL数据");
        messageDto.setMsgType("0");
        kafkaProducer.sendMessage(messageDto);
        return R.ok("ok");
    }

    /**
     * 工程信息化设备映射
     *
     * @param projectId 单个广场设备映射，不携带所有广场设备映射
     * @return
     */
    @GetMapping("/enginInfoDeviceMapping")
    public Object enginInfoDeviceMapping(String projectId) {
        if (StringUtils.isNotEmpty(projectId)) {
            configEnginInfoDeviceMappingService.batchBiz(projectId);
        } else {
            String[] isd = getProjectIds().split(",");
            for (String s : isd) {
                configEnginInfoDeviceMappingService.batchBiz(s);
            }
        }
        return R.ok("ok");
    }

    /**
     * 获取项目ids
     *
     * @return
     */
    public String getProjectIds() {
        String s = redisTemplate.opsForValue().get(CacheConstant.WD_PROJECT_IDS);
        if (StringUtils.isEmpty(s)) {
            return "";
        }
        return s;
    }

}
