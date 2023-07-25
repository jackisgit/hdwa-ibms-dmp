package com.redxun.dmp.Utils;

import com.redxun.dmp.Entity.BaseObjectSec;
import com.redxun.dmp.Entity.BasePropertySec;

/**
 * @author abao
 * @since 2023/7/24
 * 动态接口工具类
 */
public class BaseSecUtil {

    /**
     * 根据属性名称，基础对象 查询属性
     * @param name
     * @param objectSec
     * @return
     */
    public static BasePropertySec getPropertyByName(String name, BaseObjectSec objectSec){
        BasePropertySec base = new BasePropertySec();
        for (BasePropertySec property : objectSec.getPropertyList()) {
            if (name.equals(property.getPropertyName())) {
                base = property;
                break;
            }
        }
        return base;
    }


    /**
     * 根据属性名称，基础属性 查询属性
     * @param name
     * @param propertySec
     * @return
     */
    public static BasePropertySec getPropertyByName( String name,BasePropertySec propertySec) {
        BasePropertySec basePropertySec = new BasePropertySec();
        if (propertySec.getCustomObject() != null) {
            basePropertySec = getPropertyByName(name, propertySec.getCustomObject());
        }
        return basePropertySec;
    }

}
