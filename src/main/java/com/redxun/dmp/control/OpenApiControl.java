package com.redxun.dmp.control;

import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.entity.param.*;
import com.redxun.dmp.kafka.KafkaProducer;
import com.redxun.dmp.kafka.MessageDto;
import com.redxun.dmp.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author abao
 * @since 2023/9/11
 * 边端程序调用白名单
 */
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


}
