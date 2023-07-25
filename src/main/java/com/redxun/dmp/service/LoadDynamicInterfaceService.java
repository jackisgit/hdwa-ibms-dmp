package com.redxun.dmp.service;

import cn.hutool.core.io.resource.ClassPathResource;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.redxun.dmp.Entity.BaseObjectSec;
import com.redxun.dmp.Entity.BasePropertySec;
import com.redxun.dmp.Utils.BaseSecUtil;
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
            //不同的广场 加载不同的json文件
            ClassPathResource resource = new ClassPathResource("config/10001_BASE.json");
            JSONObject jsonObject = JsonUtil.loadJsonFileToJsonObject(resource.getAbsolutePath());
            if (jsonObject == null) {
                return null;
            }

            // 将 JSON 对象转换为 Java 实体类
            BaseObjectSec baseObjectSec = new Gson().fromJson(jsonObject.toJSONString(), BaseObjectSec.class);

            //基础
            BasePropertySec basePropertySec = BaseSecUtil.getPropertyByName(BaseDecConstant.BASE, baseObjectSec);
            //产品模块
            BasePropertySec productModuleSec = BaseSecUtil.getPropertyByName(BaseDecConstant.PRODUCT_MODULE, basePropertySec);

            for (BaseObjectSec objSec : productModuleSec.getStaticArray()) {

                //BasePropertySec tempIbmsSceneCode = BaseSecUtil.getPropertyByName(BaseDecConstant.ID, objSec);
                //String ibmsSceneCode = tempIbmsSceneCode.getStaticValue();

                BasePropertySec managedObjectSec = BaseSecUtil.getPropertyByName(BaseDecConstant.MANAGED_OBJECT, objSec);
                return managedObjectSec;
            }
            //产品模块-id

            //System.out.println(Arrays.toString(model.getStaticArray()));

            return productModuleSec;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
