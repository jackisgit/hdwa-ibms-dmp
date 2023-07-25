package com.redxun.dmp.Entity.criteria;


import com.redxun.dmp.Entity.scene.SceneDataValue;
import com.redxun.dmp.Utils.DataUtil;

import java.util.HashSet;
import java.util.List;

public class Match_array_intersect extends MatchBase {
    public boolean pass;
    public HashSet<Object> value;
    private boolean change = false;

    public Match_array_intersect(HashSet<Object> value, boolean change) {
        this.value = value;
        this.change = change;
    }

    public boolean match(SceneDataValue item) {
        if (this.pass) {
            return true;
        }

        List<SceneDataValue> sdvList = null;
        if (item != null && item.value_array != null) {
            sdvList = (item.value_array.singleValueSet);
        }

        boolean result = false;
        if (sdvList != null) {
            for (SceneDataValue sdvInner : sdvList) {
                Object itemValue = sdvInner.value_prim.value;
                itemValue = DataUtil.primitive_normalize(itemValue);
                if (this.value.contains(itemValue)) {
                    result = true;
                    break;
                }
            }
        }
        return result;
    }

    public boolean change() {
        return this.change;
    }
}
