package com.redxun.dmp.Entity;

import lombok.Data;

/**
 * @author abao
 * @since 2023/7/24
 * 基础属性类
 */
@Data
public class BasePropertySec {

    /**
     * 属性名称
     */
    private String propertyName;

    /**
     * 是否启用
     */
    private boolean propertyVisible;

    /**
     * 属性值类型
     * JSONObject、JSONArray、string、double、int、boolean
     */
    private String propertyValueSchema;

    /**
     * 属性类型
     * static、query、custom、demon
     */
    private String propertyValueType;

    /**
     * 查询条件
     */
    private String filterRule;

    /**
     * 0表示递归全部、其他正整数表示层次
     */
    private String readLevel;

    /**
     * 偏移量
     */
    private String offsetLevel;

    /**
     * 1表示通过，0表示截断
     */
    private String allowPass;

    /**
     * 定制对象
     */
    private BaseObjectSec customObject;

    /**
     * type=static
     */
    private String staticValue;

    /**
     * 静态查询
     */
    private BaseObjectSec[] staticArray;

    /**
     * sql语句
     */
    private String querySql;

    /**
     * 附加查询
     */
    public BasePropertySec[] queryAttached;
}
