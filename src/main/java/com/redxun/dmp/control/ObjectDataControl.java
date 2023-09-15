package com.redxun.dmp.control;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.api.R;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.entity.param.ObjectParam;
import com.redxun.dmp.entity.param.RelationParam;
import com.redxun.dmp.service.ObjectDataService;
import com.redxun.dmp.service.RelationService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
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

    @Autowired
    private RelationService relationService;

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
            return R.failed(BaseDecConstant.PROJECT_ID + "：属性不存在");
        }
        if (!param.getCondition().containsKey(BaseDecConstant.CRITERIA_2)) {
            return R.failed(BaseDecConstant.CRITERIA_2 + "：属性不存在");
        }
        if (((Map) (param.getCondition().get(BaseDecConstant.CRITERIA_2))).size() == 0) {
            return R.failed(BaseDecConstant.CRITERIA_2 + "：参数不能为空jsonObject");
        }
        return objectDataService.listObjectDataFeign(param);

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
            return R.failed(BaseDecConstant.PROJECT_ID + "：属性不存在");
        }

        if (StringUtils.isEmpty(param.getId())) {
            return R.failed(BaseDecConstant.ID + "：属性不存在");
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

    /**
     * 根据id集合查询对象数据
     *
     * @param param
     * @return
     */
    @PostMapping("/listObjectDataByIdsFeign")
    public Object listObjectDataByIdsFeign(@RequestBody ObjectParam param) {
        if (StringUtils.isEmpty(param.getProjectId())) {
            return R.failed(BaseDecConstant.PROJECT_ID + "：属性不存在");
        }
        if (param.getIds() == null || param.getIds().length == 0) {
            return R.failed(BaseDecConstant.IDS + "：参数不能为空");
        }
        JSONObject criteria = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        for (String id : param.getIds()) {
            criteria.put(BaseDecConstant.ID, id);
            param.getCondition().put(BaseDecConstant.CRITERIA_2, criteria);
            JSONArray data = (JSONArray) objectDataService.listObjectData(param).get(BaseDecConstant.DATA);
            if (data.size() > 0) {
                jsonArray.add(data.get(0));
            }
        }
        Map<String, Object> map = new HashMap<>(16);
        map.put(BaseDecConstant.DATA, jsonArray);
        map.put(BaseDecConstant.COUNT, jsonArray.size());
        return map;
    }


    /**
     * 根据关系查询对象
     *
     * @param param
     * @return
     */
    @PostMapping("/listObjectDataByRelationFeign")
    public Object listObjectDataByRelationFeign(@RequestBody ObjectParam param) {
        //先查询对象
        if (StringUtils.isEmpty(param.getProjectId())) {
            return R.failed(BaseDecConstant.PROJECT_ID + "：属性不存在");
        }
        if (!param.getCondition().containsKey(BaseDecConstant.CRITERIA_2)) {
            return R.failed(BaseDecConstant.CRITERIA_2 + "：属性不存在");
        }
        Map criteriaMap = ((Map) (param.getCondition().get(BaseDecConstant.CRITERIA_2)));
        if (criteriaMap.size() == 0) {
            return R.failed(BaseDecConstant.CRITERIA_2 + "：参数不能为空jsonObject");
        }
        RelationParam relationParam = new RelationParam();
        BeanUtils.copyProperties(param, relationParam);
        Map<String, Object> resultMap = relationService.listRelationData(relationParam);
        //查询对象数据
        JSONObject criteria = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        param.setCondition(new JSONObject());
        for (Object o : (JSONArray) resultMap.get(BaseDecConstant.DATA)) {
            if (criteriaMap.containsKey(BaseDecConstant.OBJ_FROM)) {
                criteria.put(BaseDecConstant.ID, ((JSONObject) o).get(BaseDecConstant.OBJ_TO));
            } else {
                criteria.put(BaseDecConstant.ID, ((JSONObject) o).get(BaseDecConstant.OBJ_FROM));
            }
            param.getCondition().put(BaseDecConstant.CRITERIA_2, criteria);

            JSONArray data = (JSONArray) objectDataService.listObjectDataFeign(param).get(BaseDecConstant.DATA);
            if (data.size() > 0) {
                jsonArray.add(data.get(0));
            }
        }
        Map<String, Object> map = new HashMap<>(16);
        map.put(BaseDecConstant.DATA, jsonArray);
        map.put(BaseDecConstant.COUNT, jsonArray.size());
        return map;
    }

}
