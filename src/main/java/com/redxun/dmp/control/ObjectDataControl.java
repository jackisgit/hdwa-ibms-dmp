package com.redxun.dmp.control;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.entity.param.ObjectParam;
import com.redxun.dmp.service.ObjectDataService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author abao
 * @since 2023/7/19
 * 对象数据
 */
@RequestMapping("/objectData")
@RestController
public class ObjectDataControl {

    @Autowired
    private ObjectDataService objectDataService;

    /**
     * 加载对象数据
     *
     * @return
     */
    @PostMapping("/loadObjectData")
    public Object loadObjectData(@RequestBody ObjectParam param) {
        return objectDataService.loadObjectData(param);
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
     * 查询对象数据列表Feign
     *
     * @param param
     * @return
     */
    @PostMapping("/listObjectDataFeign")
    public Object listObjectDataFeign(@RequestBody ObjectParam param) {

        if (StringUtils.isEmpty(param.getProjectId())) {
            return new RuntimeException(BaseDecConstant.PROJECT_ID + "：属性不存在");
        }
        if (!param.getCondition().containsKey(BaseDecConstant.CRITERIA_2)) {
            return new RuntimeException(BaseDecConstant.CRITERIA_2 + "：属性不存在");
        }
        if (((Map) (param.getCondition().get(BaseDecConstant.CRITERIA_2))).size() == 0) {
            return new RuntimeException(BaseDecConstant.CRITERIA_2 + "：参数不能为空jsonObject");
        }
        return objectDataService.listObjectData(param);
    }


    /**
     * 根据id查询对象数据Feign
     *
     * @param param
     * @return
     */
    @PostMapping("/getObjectDataByIdFeign")
    public Object getObjectDataByIdFeign(@RequestBody ObjectParam param) {

        if (StringUtils.isEmpty(param.getProjectId())) {
            return new RuntimeException(BaseDecConstant.PROJECT_ID + "：属性不存在");
        }

        if (StringUtils.isEmpty(param.getId())) {
            return new RuntimeException(BaseDecConstant.ID + "：属性不存在");
        }
        //参数
        JSONObject criteria = new JSONObject();
        criteria.put(BaseDecConstant.ID, param.getId());
        param.getCondition().put(BaseDecConstant.CRITERIA_2, criteria);

        Map<String, Object> map = objectDataService.listObjectData(param);
        if (((JSONArray) map.get(BaseDecConstant.DATA)).size() > 0) {
            map.put(BaseDecConstant.DATA, ((JSONArray) map.get(BaseDecConstant.DATA)).get(0));
        }
        return map;
    }

}
