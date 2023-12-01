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
     * 加载关系数据（老接口）
     *
     * @return
     */
    /*public Map<String, JSONArray> loadRelationData(RelationParam param) {
        long startTime = System.currentTimeMillis();
        log.warn(param.getProjectId() + "*****开始下载-关系数据");
        try {
            OkHttpClient httpClient = new OkHttpClient();
            //存放关系数据集合，key为关系编码---value为此关系的数据
            Map<String, JSONArray> relCodeToRelDataMap = new HashMap<>(16);
            //关系模版
            List<RelationModel.Rel> relList = RelationModel.listRelation();
            for (RelationModel.Rel rel : relList) {
                //图类型
                String type = rel.getGraphCode();
                //关系编码
                String relCode = rel.getRelCode();
                //查询数据
                JSONObject paramTemp = new JSONObject();
                paramTemp.put(BaseDecConstant.GRAPH_CODE, type);
                paramTemp.put(BaseDecConstant.REL_CODE, relCode);

                JSONObject requestBody = new JSONObject();
                requestBody.put(BaseDecConstant.CRITERIA, paramTemp);
                //url的拼接参数
                String urlParam = "projectId=" + param.getProjectId() + "&groupCode=" + param.getGroupCode();
                RequestBody res = RequestBody.create(okhttp3.MediaType.parse(MediaType.APPLICATION_JSON), requestBody.toJSONString());
                // 创建 POST 请求
                Request request = new Request.Builder()
                        .url(BaseDecConstant.LOAD_RELATION_URL + urlParam)
                        .post(res)
                        .header(BaseDecConstant.AUTHORIZATION, BaseDecConstant.TOKEN)
                        .build();
                // 执行 POST 请求并接收响应
                Response response = httpClient.newCall(request).execute();

                // 获取响应状态码和响应数据
                if (response.code() != 200) {
                    return null;
                }

                String responseBody = null;
                if (response.body() != null) {
                    responseBody = response.body().string();
                }
                JSONArray pointArray = JSONObject.parseObject(responseBody).getJSONArray("data");
                relCodeToRelDataMap.put(relCode, pointArray);
            }

            //写入缓存
            redisTemplate.opsForValue().set(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.RELATION, JSON.toJSONString(relCodeToRelDataMap));
            log.warn(param.getProjectId() + "*****结束加载-关系数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
            return relCodeToRelDataMap;
        } catch (Exception e) {
            log.error(param.getProjectId() + "加载关系数据异常", e);
        }
        return null;
    }*/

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
