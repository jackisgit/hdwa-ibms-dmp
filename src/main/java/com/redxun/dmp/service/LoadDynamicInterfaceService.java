package com.redxun.dmp.service;

import cn.hutool.core.io.resource.ClassPathResource;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.Entity.repository.RepositoryImpl;
import com.redxun.dmp.Entity.scene.SceneObject;
import com.redxun.dmp.Entity.scene.SceneProperty;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.utils.FastJsonUtil;
import com.redxun.dmp.utils.fresh.AnalysisApiJsonUtil;
import com.redxun.dmp.utils.fresh.BaseApiUtil;
import com.redxun.dmp.utils.fresh.CalculateApiJsonUtil;
import com.redxun.dmp.utils.fresh.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author abao
 * @since 2023/7/24
 * 加载动态接口
 */
@Slf4j
@Service
public class LoadDynamicInterfaceService {

    @Autowired
    private LoadPhysicalWorldService loadPhysicalWorldService;

    /**
     * 加载接口
     */
    public Object loadInterface(RepositoryImpl repository) {

       //加载数据
        loadPhysicalWorldService.loadPhysicalWorld(repository);

        analysisConfig(repository, "config/10001_BASE.json");

        repository.property2SDV_enable = true;
        repository.property2SDV.clear();

        analysisData(repository);


        return null;
    }


    /**
     * 解析接口
     *
     * @param repository
     * @param path
     */
    private void analysisConfig(RepositoryImpl repository, String path) {
        long startTime = System.currentTimeMillis();
        log.warn("*****开始-解析config.json");
        try {
            // TODO: 2023/8/1 不同的广场 加载不同的json文件
            ClassPathResource resource = new ClassPathResource(path);
            JSONObject jsonObject = JsonUtil.loadJsonFileToJsonObject(resource.getAbsolutePath());
            // 将 JSON 对象转换为 Java 实体类
            SceneObject baseObjectSec = new SceneObject();
            FastJsonUtil.Set_JavaObject(jsonObject, baseObjectSec);
            //基础
            SceneProperty basePropertySec = BaseApiUtil.getPropertyByName(BaseDecConstant.BASE, baseObjectSec);
            //产品模块
            SceneProperty productModuleSec = BaseApiUtil.getPropertyByName(BaseDecConstant.PRODUCT_MODULE, basePropertySec);
            for (SceneObject objSec : productModuleSec.getStatic_array()) {
                //管理对象
                SceneProperty managedObjectSec = BaseApiUtil.getPropertyByName(BaseDecConstant.MANAGED_OBJECT, objSec);
                for (SceneObject managed : managedObjectSec.getStatic_array()) {
                    //清单
                    SceneProperty detailSec = BaseApiUtil.getPropertyByName(BaseDecConstant.DETAILED_LIST, managed);
                    //清单-查询语句
                    JSONObject detailSql = JSON.parseObject(detailSec.getQuery_sql());
                    //查询条件
                    JSONObject newCriteria = new JSONObject();
                    newCriteria.put(BaseDecConstant.LOGIC_OPERATOR, BaseDecConstant.AND);
                    JSONArray newCriteriaArray = new JSONArray();

                    JSONObject criteria = detailSql.getJSONObject(BaseDecConstant.CRITERIA);
                    if (criteria.size() > 0) {
                        newCriteriaArray.add(criteria);
                    }
                    newCriteria.put(BaseDecConstant.CRITERIAS, newCriteriaArray);
                    detailSql.put(BaseDecConstant.CRITERIA, newCriteria);
                    detailSec.setQuery_sql(BaseApiUtil.jsonObjectToString(detailSql));
                }
            }
            repository.sceneJSON = jsonObject;
            repository.sceneObject = baseObjectSec;
        } catch (Exception e) {
            log.error("解析-config.json-出现错误", e);
        }
        log.warn("*****结束-解析config.json-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
    }

    /**
     * 解析对象和属性
     *
     * @param repository
     */
    private void analysisData(RepositoryImpl repository) {
        long startTime = System.currentTimeMillis();
        log.warn("*****开始-解析计算对象和属性");
        try {
            AnalysisApiJsonUtil.analysisMain(repository);
            List<List<SceneProperty>> propertyList = CalculateApiJsonUtil.calculateProperty(repository);
            CalculateApiJsonUtil.calculateAll(repository, propertyList);
            System.out.println(1111);

        } catch (Exception e) {
            log.error("解析-解析计算对象和属性-出现错误", e);
        }
        log.warn("*****结束-解析计算对象和属性-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
    }


}
