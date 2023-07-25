package com.redxun.dmp.service;

import cn.hutool.core.io.resource.ClassPathResource;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.redxun.dmp.Entity.repository.RepositoryImpl;
import com.redxun.dmp.Entity.repository.RepositoryProject;
import com.redxun.dmp.Entity.scene.SceneObject;
import com.redxun.dmp.Entity.scene.SceneProperty;
import com.redxun.dmp.Utils.BaseSecUtil;
import com.redxun.dmp.Utils.FastJsonUtil;
import com.redxun.dmp.Utils.JsonUtil;
import com.redxun.dmp.constant.BaseDecConstant;
import org.springframework.stereotype.Service;

/**
 * @author abao
 * @since 2023/7/24
 * 加载动态接口
 */
@Service
public class LoadDynamicInterfaceService {

    /**
     * 加载接口
     */
    public Object loadInterface() {

        try {
            // TODO: 2023/7/25  RepositoryProject
            RepositoryImpl repository = new RepositoryImpl(new RepositoryProject("",""), false, false, 1, 1L);

            //不同的广场 加载不同的json文件
            ClassPathResource resource = new ClassPathResource("config/10001_BASE.json");
            JSONObject jsonObject = JsonUtil.loadJsonFileToJsonObject(resource.getAbsolutePath());
            if (jsonObject == null) {
                return null;
            }
            // 将 JSON 对象转换为 Java 实体类
            //SceneObject baseObjectSec = new Gson().fromJson(jsonObject.toJSONString(), SceneObject.class);
            System.out.println();
            SceneObject baseObjectSec = new SceneObject();
            FastJsonUtil.Set_JavaObject(jsonObject, baseObjectSec);
            //基础
            SceneProperty basePropertySec = BaseSecUtil.getPropertyByName(BaseDecConstant.BASE, baseObjectSec);
            //产品模块
            SceneProperty productModuleSec = BaseSecUtil.getPropertyByName(BaseDecConstant.PRODUCT_MODULE, basePropertySec);
            for (SceneObject objSec : productModuleSec.getStatic_array()) {
                //管理对象
                SceneProperty managedObjectSec = BaseSecUtil.getPropertyByName(BaseDecConstant.MANAGED_OBJECT, objSec);
                for (SceneObject managed : managedObjectSec.getStatic_array()) {
                    //清单
                    SceneProperty detailSec = BaseSecUtil.getPropertyByName(BaseDecConstant.DETAILED_LIST, managed);
                    //清单-查询语句
                    JSONObject detailSql = JSON.parseObject(detailSec.getQuery_sql());
                    System.out.println("-----解析前：" + detailSql);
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
                    detailSec.setQuery_sql(BaseSecUtil.jsonObjectToString(detailSql));

                    System.out.println("======解析后：" + detailSec.getQuery_sql());
                }
            }
            //存入对象

            return productModuleSec;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
