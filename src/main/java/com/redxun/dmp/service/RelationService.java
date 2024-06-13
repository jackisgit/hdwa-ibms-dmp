package com.redxun.dmp.service;

import cn.hutool.core.io.resource.ClassPathResource;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.constant.CacheConstant;
import com.redxun.dmp.entity.enums.RelationModel;
import com.redxun.dmp.entity.param.RelationParam;
import com.redxun.dmp.feign.DonstructionClient;
import com.redxun.dmp.utils.QueryConvert;
import com.redxun.dmp.utils.fresh.ExcelDisposeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author abao
 * @since 2023/7/24
 * 加载关系数据
 */
@Slf4j
@Service
public class RelationService {


    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private PathApiService pathApiService;

    @Autowired
    private DonstructionClient donstructionClient;

    /**
     * 加载关系数据
     *
     * @return
     */
    public boolean loadRelationData(RelationParam param) {
        long startTime = System.currentTimeMillis();
        log.warn(param.getProjectId() + "*****开始下载-关系数据");
        try {
            //存放关系数据集合，key为关系编码---value为此关系的数据
            Map<String, JSONArray> relCodeToRelDataMap = new HashMap<>(16);

            //查询项目构建机电关系数据
            JsonResult jsonResult = donstructionClient.getRelationListByProjectId(param.getProjectId());
            JSONArray relationArray;
            if (jsonResult.isSuccess()) {
                relationArray = JSONArray.parseArray(JSON.toJSONString(jsonResult.getData()));
                if (relationArray.size() < 1) {
                    log.error(param.getProjectId() + "：构建平台未查询到数据");
                    return false;
                }
            } else {
                log.error(param.getProjectId() + "：构建平台数据异常：" + jsonResult);
                return false;
            }

            //添加属性
            for (Object o : relationArray) {
                JSONObject jsonObject = (JSONObject) o;
                RelationModel relationModel = RelationModel.getRelation((String) jsonObject.get(BaseDecConstant.REL_CODE));
                jsonObject.put(BaseDecConstant.GRAPH_CODE, relationModel == null ? null : relationModel.getGraphCode());
            }

            //关系模版
            for (RelationModel.Rel rel : RelationModel.listRelation()) {
                JSONArray newJSONArray = relationArray.stream()
                        .filter(item -> ((JSONObject) item).get(BaseDecConstant.GRAPH_CODE) != null)
                        .filter(item -> rel.getRelCode().equals(((JSONObject) item).getString(BaseDecConstant.REL_CODE)))
                        .collect(Collectors.toCollection(JSONArray::new));
                if (newJSONArray.size() < 1) {
                    continue;
                }
                relCodeToRelDataMap.put(rel.getRelCode(), newJSONArray);
            }

            //写入缓存
            redisTemplate.opsForValue().set(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.RELATION, JSON.toJSONString(relCodeToRelDataMap));
            log.warn(param.getProjectId() + "*****结束下载-关系数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
            return true;
        } catch (Exception e) {
            log.error(param.getProjectId() + "*****下载关系数据异常", e);
            return false;
        }
    }

    /**
     * 查询关系数据
     *
     * @param param
     * @return
     */
    public Map<String, Object> listRelationData(RelationParam param) {
        try {
            JSONObject sqlJson = new JSONObject();
            sqlJson.put(BaseDecConstant.PROJECT_ID, param.getProjectId());
            QueryConvert.parseQuery(param.getCondition(), sqlJson, BaseDecConstant.RELATION);
            return pathApiService.queryRwd(sqlJson);
        } catch (Exception e) {
            log.error("查询关系数据异常", e);
            throw new RuntimeException(e);
        }
    }


    /**
     * 查询关系数据，只查询一条
     *
     * @param param
     * @return
     */
    public JSONObject getRelationData(RelationParam param) {
        try {
            JSONObject sqlJson = new JSONObject();
            sqlJson.put(BaseDecConstant.PROJECT_ID, param.getProjectId());
            QueryConvert.parseQuery(param.getCondition(), sqlJson, BaseDecConstant.RELATION);
            return pathApiService.getQueryRwdOne(sqlJson);
        } catch (Exception e) {
            log.error("查询关系数据，只查询一条", e);
            throw new RuntimeException(e);
        }
    }


    /**
     * 加载关系模版（暂不使用）
     */
    public List<Map<String, String>> loadRelModel() {
        ClassPathResource resource = new ClassPathResource("config/object_relation_model.xlsx");
        return ExcelDisposeUtil.parseExcelToList(resource.getAbsolutePath());
    }
}
