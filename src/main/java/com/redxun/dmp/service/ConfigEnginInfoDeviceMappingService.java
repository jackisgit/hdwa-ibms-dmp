package com.redxun.dmp.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.redxun.core.feign.ConfigFeignClient;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.entity.config.ConfigEnginInfoEquipMapping;
import com.redxun.dmp.entity.param.ClassDefinerParam;
import com.redxun.dmp.entity.param.ObjectParam;
import com.redxun.dmp.mapper.ConfigEnginInfoDeviceMappingMapper;
import groovy.util.logging.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 工程信息化设备映射服务
 *
 * @author abao
 * @since 2024/5/27
 */
@Slf4j
@Service
public class ConfigEnginInfoDeviceMappingService extends ServiceImpl<ConfigEnginInfoDeviceMappingMapper, ConfigEnginInfoEquipMapping> {

    @Autowired
    private ObjectDataService objectDataService;

    @Autowired
    private ClassDefinerService classDefinerService;

    @Autowired
    private ConfigFeignClient configFeignClient;

    /**
     * 不存在新增，存在修改
     *
     * @param projectId 项目id
     */
    public void batchBiz(String projectId) {
        log.warn("=====工程信息化设备映射-广场id：" + projectId);
        long startTime = System.currentTimeMillis();
        try {
            //查询plazaId
            Map<String, String> projectMap = configFeignClient.getProjectRelationMap();
            String plazaId = projectMap.get(projectId);
            if (StringUtils.isEmpty(plazaId)) {
                log.error("=====广场id：" + projectId + "，不存在plazaId");
                return;
            }

            //查询设备数据
            ObjectParam param = new ObjectParam(BaseDecConstant.WD, projectId);
            JSONObject criteria = new JSONObject();
            criteria.put(BaseDecConstant.OBJ_TYPE, BaseDecConstant.EQUIPMENT);
            param.getCondition().put(BaseDecConstant.CRITERIA_2, criteria);
            JSONArray data = (JSONArray) objectDataService.listObjectData(param).get(BaseDecConstant.DATA);

            List<ConfigEnginInfoEquipMapping> addList = new ArrayList<>();
            List<ConfigEnginInfoEquipMapping> updateList = new ArrayList<>();
            DateTimeFormatter formatter = new DateTimeFormatterBuilder()
                    .appendPattern("yyyy-MM-dd HH:mm:ss")
                    .toFormatter();
            data.forEach(o -> {
                JSONObject jsonObject = (JSONObject) o;
                ConfigEnginInfoEquipMapping newData = new ConfigEnginInfoEquipMapping();
                newData.setId(jsonObject.getString(BaseDecConstant.ID));
                newData.setLocalId(jsonObject.getString(BaseDecConstant.LOCAL_ID));
                newData.setLocalName(jsonObject.getString(BaseDecConstant.LOCAL_NAME));
                newData.setClassCode(jsonObject.getString(BaseDecConstant.CLASS_CODE));
                newData.setProjectId(projectId);
                newData.setPlazaId(plazaId);
                newData.setSysOrigin(BaseDecConstant.SYS_ORIGIN);
                newData.setState(BaseDecConstant.STATE);
                //查询设备类型名称
                ClassDefinerParam classDefinerParam = new ClassDefinerParam(BaseDecConstant.WD, projectId);
                classDefinerParam.setClassCode(newData.getClassCode());
                String className = classDefinerService.getClassDefinerByCode(classDefinerParam);
                newData.setClassName(className);

                ConfigEnginInfoEquipMapping old = getById(jsonObject.getString(BaseDecConstant.ID));
                //当前时间
                String time = LocalDateTime.now().format(formatter);
                if (old == null) {
                    newData.setCreateTime(time);
                    addList.add(newData);
                } else {
                    //原数据和新数据比较，不一样就更新
                    if (!(old.getLocalId().equals(newData.getLocalId()) && old.getLocalName().equals(newData.getLocalName()) && old.getClassCode().equals(newData.getClassCode()) && old.getProjectId().equals(newData.getProjectId()) && old.getPlazaId().equals(newData.getPlazaId()) && old.getClassName().equals(newData.getClassName()))) {
                        newData.setUpdateTime(time);
                        updateList.add(newData);
                    }
                }
            });
            if (addList.size() > 0) {
                super.saveBatch(addList);
            }
            if (updateList.size() > 0) {
                super.updateBatchById(updateList);
            }
            log.warn("=====广场id：" + projectId + "，plazaId：" + plazaId + "，新增：" + addList.size() + "条，修改：" + updateList.size() + "条，共用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
        } catch (Exception e) {
            log.error("=====工程信息化设备映射出现异常-广场id：" + projectId, e);
        }

    }

}
