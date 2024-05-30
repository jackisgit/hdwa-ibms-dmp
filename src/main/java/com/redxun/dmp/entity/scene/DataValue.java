package com.redxun.dmp.entity.scene;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.redxun.dmp.entity.repository.RepositoryBase;
import com.redxun.dmp.utils.InfluenceFactor;
import com.redxun.dmp.utils.QueryUtil;

import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @author abao
 * @since 2023/7/25
 * 单个数据值
 */
public class DataValue {
    public boolean finish = false;

    public DataObject parentObjectData;
    public String myPropertyName;

    public DataProperty relProperty;

    public DataObject valueObject;
    public DataSet valueArray;
    public DataPrimitive valuePrim;

    public InfluenceFactor rowFactor;
    public Map<String, InfluenceFactor> colFactorMap;

    public ReentrantLock lock;

    public DataValue() {

    }

    public DataValue(RepositoryBase repository, DataObject parentObjectData, String myPropertyName, DataProperty property) {
        this.parentObjectData = parentObjectData;
        this.myPropertyName = myPropertyName;
        this.relProperty = property;

        if (this.relProperty != null) {
            if ("query".equals(this.relProperty.propertyValueType) || "static".equals(this.relProperty.propertyValueType)
                    || "deamon".equals(this.relProperty.propertyValueType)) {
                if (repository.propertyToSdvEnable) {
                    List<DataValue> sdvList = repository.propertyToSdv.get(this.relProperty);
                    sdvList.add(this);
                }
            }
            if ("query".equals(this.relProperty.propertyValueType)) {
                this.lock = new ReentrantLock(true);
            }
        }

        if (this.relProperty != null) {
            if ("query".equals(this.relProperty.propertyValueType)) {
            } else if ("custom".equals(this.relProperty.propertyValueType)) {
                this.valueObject = new DataObject(repository, parentObjectData, myPropertyName, null, this.relProperty.customObject, null,
                        null);
                this.finish = true;
            } else if ("static".equals(this.relProperty.propertyValueType)) {
                if ("JSONArray".equals(this.relProperty.propertyValueSchema)) {
                    this.valueArray = new DataSet(false);
                    for (DataObjectBase dataObjectBase : this.relProperty.staticArray) {
                        DataObject sdo = new DataObject(repository, null, null, this, dataObjectBase, this.relProperty.queryAttached, null);
                        this.valueArray.set.add(sdo);
                    }
                    this.finish = true;
                }
            }
        }

        if (this.relProperty != null) {
            if ("static".equals(this.relProperty.propertyValueType)) {
                if ("JSONObject".equals(this.relProperty.propertyValueSchema)) {
                    this.finish = true;
                } else if ("JSONArray".equals(this.relProperty.propertyValueSchema)) {
                } else {
                    this.valuePrim = new DataPrimitive();
                    this.valuePrim.value = QueryUtil.parseStatic(this.relProperty.propertyValueSchema, this.relProperty.staticValue);
                    this.valuePrim.change = false;
                    this.finish = true;
                }
            }
        }
    }

    public Object toJSON(boolean isDirect, int depth) {
        return this.toJSON(isDirect, depth, false);
    }

    public Object toJSON(boolean isDirect, int depth, boolean with_change) {
        if (!isDirect && this.relProperty != null && "0".equals(this.relProperty.allowPass)) {
            return null;
        }

        int currDepth = depth;
        if (!isDirect && this.relProperty != null && currDepth != -1) {
            currDepth -= Integer.parseInt(this.relProperty.offsetLevel);
            if (currDepth < 0) {
                return null;
            }
        }

        if (currDepth > 0 || currDepth == -1) {
            if (this.valueObject != null) {
                return this.valueObject.toJSON(currDepth, with_change);
            } else if (this.valueArray != null) {
                return this.valueArray.toJSON(currDepth, with_change);
            } else if (this.valuePrim != null) {
                return this.valuePrim.value;
            }
        } else {
            if (this.valuePrim != null) {
                return this.valuePrim.value;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return JSON.toJSONString(this.toJSON(true, 1), SerializerFeature.WriteMapNullValue);
    }
}
