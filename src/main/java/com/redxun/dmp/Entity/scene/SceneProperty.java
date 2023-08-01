package com.redxun.dmp.Entity.scene;

import lombok.Data;

/**
 * @author abao
 * @since 2023/7/25
 * 场景属性
 */
@Data
public class SceneProperty {
    public String propertyName;
    public boolean propertyVisible;

    public String propertyValueSchema;
    public String propertyValueType;

    public String filter_rule;

    public String read_level;

    public String offset_level;

    public String allow_pass;

    // type=custom
    public SceneObject custom_object;

    // type=static
    public String static_value;

    public SceneObject[] static_array;

    // type=query
    public String query_sql;

    public SceneProperty[] query_attached;
}
