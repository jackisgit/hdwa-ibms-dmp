package com.redxun.dmp.utils;

import com.redxun.dmp.entity.scene.DataObject;
import com.redxun.dmp.entity.scene.DataSet;
import com.redxun.dmp.entity.scene.DataValue;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author abao
 * @since 2023/7/24
 */
public class RepositoryDependency {

    public Map<DataValue, Map<DataValue, Boolean>> sdv2sdv = new ConcurrentHashMap<>(16);
    public Map<DataValue, Map<DataSet, Map<String, Boolean>>> sdv2SetColumn = new ConcurrentHashMap<>(16);
    public Map<DataSet, Map<DataValue, Boolean>> SetRow2sdv = new ConcurrentHashMap<>(16);
    public Map<DataSet, Map<String, Map<DataValue, Boolean>>> SetColumn2sdv = new ConcurrentHashMap<>(16);

    private Map<DataObject, Map<DataObject, Boolean>> sdv2Children = new ConcurrentHashMap<>(16);
    private Map<DataObject, DataObject> sdv2Father = new ConcurrentHashMap<>(16);


    public void add_compute(DataValue sdv) {
        InfluenceFactor other = sdv.rowFactor;
        for (DataSet key : other.rowChange.keySet()) {
            SetRow2sdv.putIfAbsent(key, new ConcurrentHashMap<>());
            SetRow2sdv.get(key).putIfAbsent(sdv, true);
        }
        for (DataSet key : other.colChange.keySet()) {
            SetColumn2sdv.putIfAbsent(key, new ConcurrentHashMap<>());
            for (String col : other.colChange.get(key).keySet()) {
                SetColumn2sdv.get(key).putIfAbsent(col, new ConcurrentHashMap<>());
                SetColumn2sdv.get(key).get(col).putIfAbsent(sdv, true);
            }
        }
        for (DataValue key : other.valueChange.keySet()) {
            sdv2sdv.putIfAbsent(key, new ConcurrentHashMap<>());
            sdv2sdv.get(key).putIfAbsent(sdv, true);
        }
        // 考虑附加属性
        if (sdv.parentObjectData.parentArrayData != null && sdv.parentObjectData.parentArrayData.relProperty.propertyValueType.equals("query")) {
            sdv2SetColumn.putIfAbsent(sdv, new ConcurrentHashMap<>());
            sdv2SetColumn.get(sdv).putIfAbsent(sdv.parentObjectData.parentArrayData.valueArray, new ConcurrentHashMap<>());
            sdv2SetColumn.get(sdv).get(sdv.parentObjectData.parentArrayData.valueArray).putIfAbsent(sdv.myPropertyName, true);
        }
    }

    public void membership_add(DataObject arrayItemTmp, DataObject sod) {
        this.sdv2Children.putIfAbsent(arrayItemTmp, new ConcurrentHashMap<>());
        this.sdv2Children.get(arrayItemTmp).put(sod, true);
        this.sdv2Father.put(sod, arrayItemTmp);
    }

    public void membership_delete(DataObject sod) {
        DataObject arrayItemTmp = this.sdv2Father.get(sod);
        Map<DataObject, Boolean> children = this.sdv2Children.get(arrayItemTmp);
        children.remove(sod);
        this.sdv2Father.remove(sod);
    }
}
