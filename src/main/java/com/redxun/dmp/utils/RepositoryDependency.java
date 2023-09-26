package com.redxun.dmp.utils;

import com.redxun.dmp.entity.scene.SceneDataObject;
import com.redxun.dmp.entity.scene.SceneDataSet;
import com.redxun.dmp.entity.scene.SceneDataValue;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author abao
 * @since 2023/7/24
 */
public class RepositoryDependency {

    public Map<SceneDataValue, Map<SceneDataValue, Boolean>> sdv2sdv = new ConcurrentHashMap<>(16);
    public Map<SceneDataValue, Map<SceneDataSet, Map<String, Boolean>>> sdv2SetColumn = new ConcurrentHashMap<>(16);
    public Map<SceneDataSet, Map<SceneDataValue, Boolean>> SetRow2sdv = new ConcurrentHashMap<>(16);
    public Map<SceneDataSet, Map<String, Map<SceneDataValue, Boolean>>> SetColumn2sdv = new ConcurrentHashMap<>(16);

    private Map<SceneDataObject, Map<SceneDataObject, Boolean>> sdv2Children = new ConcurrentHashMap<>(16);
    private Map<SceneDataObject, SceneDataObject> sdv2Father = new ConcurrentHashMap<>(16);


    public void add_compute(SceneDataValue sdv) {
        InfluenceFactor other = sdv.rowFactor;
        for (SceneDataSet key : other.rowChange.keySet()) {
            SetRow2sdv.putIfAbsent(key, new ConcurrentHashMap<>());
            SetRow2sdv.get(key).putIfAbsent(sdv, true);
        }
        for (SceneDataSet key : other.colChange.keySet()) {
            SetColumn2sdv.putIfAbsent(key, new ConcurrentHashMap<>());
            for (String col : other.colChange.get(key).keySet()) {
                SetColumn2sdv.get(key).putIfAbsent(col, new ConcurrentHashMap<>());
                SetColumn2sdv.get(key).get(col).putIfAbsent(sdv, true);
            }
        }
        for (SceneDataValue key : other.valueChange.keySet()) {
            sdv2sdv.putIfAbsent(key, new ConcurrentHashMap<>());
            sdv2sdv.get(key).putIfAbsent(sdv, true);
        }
        // 考虑附加属性
        if (sdv.parentObjectData.parentArrayData != null && sdv.parentObjectData.parentArrayData.rel_property.propertyValueType.equals("query")) {
            sdv2SetColumn.putIfAbsent(sdv, new ConcurrentHashMap<>());
            sdv2SetColumn.get(sdv).putIfAbsent(sdv.parentObjectData.parentArrayData.value_array, new ConcurrentHashMap<>());
            sdv2SetColumn.get(sdv).get(sdv.parentObjectData.parentArrayData.value_array).putIfAbsent(sdv.myPropertyName, true);
        }
    }

    public void membership_add(SceneDataObject arrayItemTmp, SceneDataObject sod) {
        this.sdv2Children.putIfAbsent(arrayItemTmp, new ConcurrentHashMap<SceneDataObject, Boolean>());
        this.sdv2Children.get(arrayItemTmp).put(sod, true);
        this.sdv2Father.put(sod, arrayItemTmp);
    }

    public void membership_delete(SceneDataObject sod) {
        SceneDataObject arrayItemTmp = this.sdv2Father.get(sod);
        Map<SceneDataObject, Boolean> children = this.sdv2Children.get(arrayItemTmp);
        children.remove(sod);
        this.sdv2Father.remove(sod);
    }
}
