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
import java.util.List;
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
            return R.failed(BaseDecConstant.PROJECT_ID + BaseDecConstant.ATTRIBUTE_NOT_PRESENT);
        }
        if (!param.getCondition().containsKey(BaseDecConstant.CRITERIA_2)) {
            return R.failed(BaseDecConstant.CRITERIA_2 + BaseDecConstant.ATTRIBUTE_NOT_PRESENT);
        }
        if (((Map) (param.getCondition().get(BaseDecConstant.CRITERIA_2))).size() == 0) {
            return R.failed(BaseDecConstant.CRITERIA_2 + BaseDecConstant.THE_PARAMETER_CANNOT_BE_AN_EMPTY_JSON_OBJECT);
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
            return R.failed(BaseDecConstant.PROJECT_ID + BaseDecConstant.ATTRIBUTE_NOT_PRESENT);
        }

        if (StringUtils.isEmpty(param.getId())) {
            return R.failed(BaseDecConstant.ID + BaseDecConstant.ATTRIBUTE_NOT_PRESENT);
        }
        //参数
        JSONObject criteria = new JSONObject();
        criteria.put(BaseDecConstant.ID, param.getId());
        param.getCondition().put(BaseDecConstant.CRITERIA_2, criteria);

        return objectDataService.getObjectData(param);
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
            return R.failed(BaseDecConstant.PROJECT_ID + BaseDecConstant.ATTRIBUTE_NOT_PRESENT);
        }
        if (param.getIds() == null || param.getIds().length == 0) {
            return R.failed(BaseDecConstant.IDS + BaseDecConstant.THE_PARAMETER_CANNOT_BE_NULL);
        }
        JSONObject criteria = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        for (String id : param.getIds()) {
            criteria.put(BaseDecConstant.ID, id);
            param.getCondition().put(BaseDecConstant.CRITERIA_2, criteria);
            JSONObject data = objectDataService.getObjectData(param);
            if (data != null) {
                jsonArray.add(data);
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
            return R.failed(BaseDecConstant.PROJECT_ID + BaseDecConstant.ATTRIBUTE_NOT_PRESENT);
        }
        if (!param.getCondition().containsKey(BaseDecConstant.CRITERIA_2)) {
            return R.failed(BaseDecConstant.CRITERIA_2 + BaseDecConstant.ATTRIBUTE_NOT_PRESENT);
        }
        Map criteriaMap = ((Map) (param.getCondition().get(BaseDecConstant.CRITERIA_2)));
        if (criteriaMap.size() == 0) {
            return R.failed(BaseDecConstant.CRITERIA_2 + BaseDecConstant.THE_PARAMETER_CANNOT_BE_AN_EMPTY_JSON_OBJECT);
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
            JSONObject data = objectDataService.getObjectData(param);
            if (data != null) {
                jsonArray.add(data);
            }
        }
        Map<String, Object> map = new HashMap<>(16);
        map.put(BaseDecConstant.DATA, jsonArray);
        map.put(BaseDecConstant.COUNT, jsonArray.size());
        return map;
    }


    /**
     * 查询照明回路数据，附加配电箱和照明模块关系数据
     *
     * @param param
     * @return
     */
    @PostMapping("/listLightingCircuitByIdsFeign")
    public Object listLightingCircuitByIdsFeign(@RequestBody ObjectParam param) {
        if (StringUtils.isEmpty(param.getProjectId())) {
            return R.failed(BaseDecConstant.PROJECT_ID + BaseDecConstant.ATTRIBUTE_NOT_PRESENT);
        }
        if (param.getIds() == null || param.getIds().length == 0) {
            return R.failed(BaseDecConstant.IDS + BaseDecConstant.THE_PARAMETER_CANNOT_BE_NULL);
        }
        JSONObject criteria = new JSONObject();
        JSONArray jsonArray = new JSONArray();

        for (String id : param.getIds()) {
            criteria.put(BaseDecConstant.ID, id);
            param.getCondition().put(BaseDecConstant.CRITERIA_2, criteria);
            //查询对象数据
            JSONObject lightingCircuit = objectDataService.getObjectData(param);
            if (lightingCircuit == null) {
                continue;
            }
            //查询控制模块关系、对象
            RelationParam relationParam = new RelationParam();
            BeanUtils.copyProperties(param, relationParam);
            JSONObject temp = new JSONObject();
            temp.put(BaseDecConstant.OBJ_TO, id);
            temp.put(BaseDecConstant.REL_CODE, BaseDecConstant.EQ_CTRL);
            relationParam.getCondition().put(BaseDecConstant.CRITERIA_2, temp);
            JSONObject moduleRelation = relationService.getRelationData(relationParam);
            //objFrom为控制模块id
            param.setId(moduleRelation.getString(BaseDecConstant.OBJ_FROM));
            JSONObject module = (JSONObject) getObjectDataByIdFeign(param);
            if (module == null) {
                continue;
            }
            lightingCircuit.put(BaseDecConstant.OWNING_CONTROL_MODULE_OBJECT, module);
            //根据控制模块查询配电箱关系对象
            temp.put(BaseDecConstant.OBJ_TO, module.getString(BaseDecConstant.ID));
            temp.put(BaseDecConstant.REL_CODE, BaseDecConstant.EQ_NORMAL);
            relationParam.getCondition().put(BaseDecConstant.CRITERIA_2, temp);
            JSONObject distributionBoxRelation = relationService.getRelationData(relationParam);
            if (distributionBoxRelation == null) {
                continue;
            }
            param.setId(distributionBoxRelation.getString(BaseDecConstant.OBJ_FROM));
            JSONObject distributionBox = (JSONObject) getObjectDataByIdFeign(param);
            lightingCircuit.put(BaseDecConstant.OWNING_POWER_DISTRIBUTION_BOX_OBJECTS, distributionBox);

            jsonArray.add(lightingCircuit);
        }

        Map<String, Object> map = new HashMap<>(16);
        map.put(BaseDecConstant.DATA, jsonArray);
        map.put(BaseDecConstant.COUNT, jsonArray.size());
        return map;
    }


    /**
     * 根据类型查询所有照明回路数据
     * 0公共照明 1夜景照明
     *
     * @param param
     * @return
     */
    @PostMapping("/listLightingCircuitByTypeFeign")
    public Object listLightingCircuitByTypeFeign(@RequestBody ObjectParam param) {
        if (StringUtils.isEmpty(param.getProjectId())) {
            return R.failed(BaseDecConstant.PROJECT_ID + BaseDecConstant.ATTRIBUTE_NOT_PRESENT);
        }
        if (StringUtils.isEmpty(param.getType())) {
            return R.failed(BaseDecConstant.TYPE + BaseDecConstant.THE_PARAMETER_CANNOT_BE_NULL);
        }
        List<String> listClassCode;
        if (param.getType().equals("1")) {
            listClassCode = BaseDecConstant.PUBLIC_LIGHTING_TYPE;
        } else if (param.getType().equals("2")) {
            listClassCode = BaseDecConstant.NOCTURNE_LIGHTING_TYPE;
        } else {
            return R.failed(BaseDecConstant.TYPE + BaseDecConstant.THE_PARAMETER_CANNOT_BE_NULL);
        }
        JSONArray jsonArray = new JSONArray();
        listClassCode.forEach(o -> {
            JSONObject criteria = new JSONObject();
            criteria.put(BaseDecConstant.CLASS_CODE, o);
            param.getCondition().put(BaseDecConstant.CRITERIA_2, criteria);
            JSONArray data = (JSONArray) objectDataService.listObjectData(param).get(BaseDecConstant.DATA);
            if (data.size() > 0) {
                jsonArray.addAll(data);
            }
        });

        Map<String, Object> map = new HashMap<>(16);
        map.put(BaseDecConstant.DATA, jsonArray);
        map.put(BaseDecConstant.COUNT, jsonArray.size());
        return map;
    }

}
