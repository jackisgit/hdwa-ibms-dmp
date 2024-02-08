package com.redxun.dmp.control;

import com.baomidou.mybatisplus.extension.api.R;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.entity.param.ObjectParam;
import com.redxun.dmp.service.ObjectDataService;
import org.apache.commons.lang.StringUtils;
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
        if (((Map<?, ?>) (param.getCondition().get(BaseDecConstant.CRITERIA_2))).size() == 0) {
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
        Map<String, Object> map = new HashMap<>(16);
        map.put(BaseDecConstant.DATA, objectDataService.getObjectDataByIdFeign(param));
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
            return R.failed(BaseDecConstant.PROJECT_ID + BaseDecConstant.ATTRIBUTE_NOT_PRESENT);
        }
        if (param.getIds() == null || param.getIds().length == 0) {
            return R.failed(BaseDecConstant.IDS + BaseDecConstant.THE_PARAMETER_CANNOT_BE_NULL);
        }
        return objectDataService.listObjectDataByIdsFeign(param);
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
        Map<?, ?> criteriaMap = ((Map<?, ?>) (param.getCondition().get(BaseDecConstant.CRITERIA_2)));
        if (criteriaMap.size() == 0) {
            return R.failed(BaseDecConstant.CRITERIA_2 + BaseDecConstant.THE_PARAMETER_CANNOT_BE_AN_EMPTY_JSON_OBJECT);
        }
        return objectDataService.listObjectDataByRelationFeign(param, criteriaMap);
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
        return objectDataService.listLightingCircuitByIdsFeign(param);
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
        if ("1".equals(param.getType())) {
            listClassCode = BaseDecConstant.PUBLIC_LIGHTING_TYPE;
        } else if ("2".equals(param.getType())) {
            listClassCode = BaseDecConstant.NOCTURNE_LIGHTING_TYPE;
        } else {
            return R.failed(BaseDecConstant.TYPE + BaseDecConstant.THE_PARAMETER_CANNOT_BE_NULL);
        }
        return objectDataService.listLightingCircuitByTypeFeign(param, listClassCode);
    }

    /**
     * 根据名称（localName）模糊查询设备数据（当前只返回id字段）
     *
     * @param param 对象参数
     * @return 返回对象数据
     */
    @PostMapping("/listObjectDataByNameFeign")
    public Object listObjectDataByNameFeign(@RequestBody ObjectParam param) {
        // 判断项目ID是否为空
        if (StringUtils.isEmpty(param.getProjectId())) {
            return R.failed(BaseDecConstant.PROJECT_ID + BaseDecConstant.ATTRIBUTE_NOT_PRESENT);
        }
        // 判断本地名称是否为空
        if (StringUtils.isEmpty(param.getLocalName())) {
            return R.failed(BaseDecConstant.LOCAL_NAME + BaseDecConstant.ATTRIBUTE_NOT_PRESENT);
        }
        // 调用对象数据服务的方法获取对象数据
        return objectDataService.listObjectDataByNameFeign(param);
    }

}
