package com.redxun.dmp.entity.scene;

import lombok.Data;

/**
 * @author abao
 * @since 2023/7/25
 * 场景属性对象
 */
@Data
public class DataProperty {

    /**
     * 属性名称
     */
    public String propertyName;

    /**
     * 使用状态 0不使用，1启用
     */
    public boolean propertyVisible;

    /**
     * 查询后的返回数据值类型
     * JSONObject、JSONArray、string、double、int、boolean
     */
    public String propertyValueSchema;

    /**
     * 属性值种类
     * static、query、custom、deamon
     */
    public String propertyValueType;

    /**
     * 筛选规则
     */
    public String filterRule;

    /**
     * 查询层级 0表示递归全部、其他正整数表示层次
     */
    public String readLevel;

    /**
     * 偏移量
     */
    public String offsetLevel;

    /**
     * 标识 1表示通过，0表示截断
     */
    public String allowPass;

    /**
     * 自定义对象
     */
    public DataObjectBase customObject;

    /**
     * 静态值
     */
    public String staticValue;

    /**
     * 静态查询
     */
    public DataObjectBase[] staticArray;

    /**
     * 查询语句
     */
    public String querySql;

    /**
     * 附加查询
     */
    public DataProperty[] queryAttached;
}
