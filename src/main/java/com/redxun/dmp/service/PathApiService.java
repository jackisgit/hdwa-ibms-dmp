package com.redxun.dmp.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.entity.param.PathApiParam;
import com.redxun.dmp.entity.repository.PathDataContainer;
import com.redxun.dmp.entity.repository.RepositoryImpl;
import com.redxun.dmp.entity.scene.SceneDataPrimitive;
import com.redxun.dmp.entity.scene.SceneDataSet;
import com.redxun.dmp.entity.scene.SceneDataValue;
import com.redxun.dmp.utils.QueryAssist;
import com.redxun.dmp.utils.QueryUtil;
import com.redxun.dmp.utils.fresh.CalculateApiJsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @author abao
 * @since 2023/8/2
 * 路径接口方式查询服务
 */
@Slf4j
@Service
public class PathApiService {

    /**
     * 路径查询
     *
     * @param param
     * @return
     */
    public Object post(PathApiParam param) {
        try {
            JSONArray valuePath = param.getPath();
            RepositoryImpl repository = PathDataContainer.projectMap.get(param.getProjectId());
            if (repository == null) {
                return "null";
            }
            if (valuePath.size() == 0) {
                return repository.objectData.toJSON(1);
            }
            Object valueObject = CalculateApiJsonUtil.getValueObject(repository, valuePath);

            return CalculateApiJsonUtil.getValueJson(valueObject);
        } catch (Exception e) {
            log.error("按路径查询接口出现异常", e);
        }
        return null;
    }

    /**
     * sql查询物理世界
     *
     * @param queryJson
     * @return
     */
    public Map<String, Object> queryRwd(JSONObject queryJson) throws Exception {
        Object queryResult = query(queryJson);
        Map<String, Object> result = new HashMap<>(16);
        //只查询数量
        if (queryJson.containsKey(BaseDecConstant.ONLY_COUNT) && queryJson.getBooleanValue(BaseDecConstant.ONLY_COUNT)) {
            result.put(BaseDecConstant.COUNT, queryResult);
        } else {
            JSONArray data = (JSONArray) queryResult;
            result.put(BaseDecConstant.COUNT, data.size());
            result.put(BaseDecConstant.DATA, data);
        }
        return result;
    }

    /**
     * sql查询物理世界，一条数据
     *
     * @param queryJson
     * @return
     */
    public JSONObject getQueryRwdOne(JSONObject queryJson) throws Exception {
        Object queryResult = query(queryJson);
        JSONArray data = (JSONArray) queryResult;
        if (data != null && data.size() > 0) {
            return (JSONObject) data.get(0);
        } else {
            return null;
        }
    }


    /**
     * sql查询
     *
     * @param sqlJson
     * @return
     */
    private Object query(JSONObject sqlJson) throws Exception {
        try {
            Object content;
            String projectId = (String) sqlJson.get(BaseDecConstant.PROJECT_ID);
            RepositoryImpl repository = PathDataContainer.projectMap.get(projectId);
            if (repository == null) {
                return new JSONArray();
            }
            Integer level = (Integer) sqlJson.get(BaseDecConstant.READ_LEVEL);
            level = level == null ? 4 : level;
            Object queryResult = QueryUtil.query(repository, null, sqlJson, new QueryAssist());
            if (queryResult instanceof SceneDataSet) {
                SceneDataSet sdvList = (SceneDataSet) queryResult;
                SceneDataValue sdv = new SceneDataValue(null, null, null, null);
                sdv.value_array = sdvList;
                content = sdv.toJSON(true, level == 0 ? -1 : level);
            } else if (queryResult instanceof SceneDataValue) {
                SceneDataValue sdv = (SceneDataValue) queryResult;
                content = sdv.toJSON(true, level == 0 ? -1 : level);
            } else {
                content = ((SceneDataPrimitive) queryResult).value;
            }
            return content;
        } catch (Exception e) {
            log.error("sql查询出现异常sqlJson：{}", sqlJson.toString());
            throw e;

        }
    }

}
