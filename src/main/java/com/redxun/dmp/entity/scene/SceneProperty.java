package com.redxun.dmp.entity.scene;

import lombok.Data;

/**
 * @author abao
 * @since 2023/7/25
 * 场景属性对象
 */
@Data
public class SceneProperty {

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
    public String filter_rule;

    /**
     * 查询层级 0表示递归全部、其他正整数表示层次
     */
    public String read_level;

    /**
     * 偏移量
     */
    public String offset_level;

    /**
     * 标识 1表示通过，0表示截断
     */
    public String allow_pass;

    /**
     * 自定义对象
     */
    public SceneObject custom_object;

    /**
     * 静态值
     */
    public String static_value;

    /**
     * 静态查询
     */
    public SceneObject[] static_array;

    /**
     * 查询语句
     */
    public String query_sql;

    /**
     * 附加查询
     */
    public SceneProperty[] query_attached;
}
