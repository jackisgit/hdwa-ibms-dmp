package com.redxun.dmp.Entity.criteria;

import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.Entity.scene.SceneDataValue;

public class Match_lte extends MatchBase {
    public boolean pass;
    public Object value;
    private boolean change = false;

    public Match_lte(Object value, boolean change) {
        if (value instanceof JSONObject) {
            JSONObject valueObject = (JSONObject) value;
            if (valueObject.containsKey("pass")) {
                this.pass = true;
                return;
            }
        }

        this.value = value;
        this.change = change;
    }

    public boolean match(SceneDataValue item) {
        if (this.pass) {
            return true;
        }

        Object itemValue = null;
        if (item != null) {
            itemValue = (item.value_prim.value);
        }

        if (itemValue == null && value == null) {
            return true;
        }
        if (itemValue == null && value != null) {
            return true;
        }
        if (itemValue != null && value == null) {
            return false;
        }

        return MatchUtil.match("lte", itemValue, value);
    }

    public boolean change() {
        return this.change;
    }
}
