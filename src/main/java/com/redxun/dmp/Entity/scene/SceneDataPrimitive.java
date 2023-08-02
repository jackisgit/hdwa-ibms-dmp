package com.redxun.dmp.Entity.scene;

import java.util.HashMap;

/**
 * @author abao
 * @since 2023/7/25
 */
public class SceneDataPrimitive {
    public Object value;
    public boolean change;

    @Override
    public String toString() {
        return value.toString();
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }
}
