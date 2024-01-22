package com.redxun.dmp.utils;


import com.redxun.dmp.entity.scene.DataObject;
import com.redxun.dmp.entity.scene.DataValue;

import java.util.List;

/**
 * @author abao
 * @since 2023/7/24
 */
public class CompareUtil {

    private static final CompareUtil INSTANCE = new CompareUtil();

    private CompareUtil() {

    }

    public static CompareUtil instance() {
        return INSTANCE;
    }

    /**
     * 比较两个DataValue对象，判断是否相等
     *
     * @param sdv1 第一个DataValue对象
     * @param sdv2 第二个DataValue对象
     * @return 如果两个对象相等，则返回true；否则返回false
     */
    public boolean compareObject(DataValue sdv1, DataValue sdv2) {
        if (sdv1 == null && sdv2 == null) {
            return true;
        } else if (sdv1 == null) {
            return false;
        } else if (sdv2 == null) {
            return false;
        }

        Object value1 = sdv1.valuePrim.value != null ? sdv1.valuePrim.value : (sdv1.valueObject != null ? sdv1.valueObject : sdv1.valueArray);
        Object value2 = sdv2.valuePrim.value != null ? sdv2.valuePrim.value : (sdv2.valueObject != null ? sdv2.valueObject : sdv2.valueArray);
        if (value1 == null && value2 == null) {
            return true;
        } else if (value1 == null) {
            return false;
        } else if (value2 == null) {
            return false;
        }

        boolean result = false;
        if (value1.getClass() == value2.getClass()) {
            if (value1 instanceof Long && value2 instanceof Long) {
                result = ((Long) value1).longValue() == ((Long) value2).longValue();
            } else if (value1 instanceof Double && value2 instanceof Double) {
                result = Math.abs((Double) value1 - (Double) value2) < 0.00000001;
            } else if (value1 instanceof Boolean && value2 instanceof Boolean) {
                result = ((Boolean) value1).booleanValue() == ((Boolean) value2).booleanValue();
            } else if (value1 instanceof String && value2 instanceof String) {
                result = value1.equals(value2);
            } else if (value1 instanceof DataObject && value2 instanceof DataObject) {
                result = this.compare((DataObject) value1, (DataObject) value2);
            } else if (value1 instanceof List && value2 instanceof List) {
                result = this.compare((List<DataObject>) value1, (List<DataObject>) value2);
            }
        }
        return result;
    }

    /**
     * 比较两个DataObject对象是否相等
     *
     * @param arg1 第一个DataObject对象
     * @param arg2 第二个DataObject对象
     * @return 如果两个对象相等，则返回true；否则返回false
     */
    public boolean compare(DataObject arg1, DataObject arg2) {
        if (arg1 == null && arg2 == null) {
            return true;
        } else if (arg1 == null) {
            return false;
        } else if (arg2 == null) {
            return false;
        }

        if (arg1.size() != arg2.size()) {
            return false;
        }

        for (String key : arg1.keySet()) {
            if (arg2.containsKey(key)) {
                DataValue value1 = arg1.get(key);
                DataValue value2 = arg2.get(key);

                boolean equal = this.compareObject(value1, value2);
                if (!equal) {
                    return false;
                }
            } else {
                return false;
            }
        }
        return true;
    }

    /**
     * 比较两个List中的DataObject对象是否相等
     *
     * @param arg1 第一个List对象
     * @param arg2 第二个List对象
     * @return 如果两个List中的DataObject对象都相等，则返回true；否则返回false
     */
    public boolean compare(List<DataObject> arg1, List<DataObject> arg2) {
        // 如果两个List都为空，则认为相等
        if (arg1 == null && arg2 == null) {
            return true;
            // 如果第一个List为空，则认为不相等
        } else if (arg1 == null) {
            return false;
            // 如果第二个List为空，则认为不相等
        } else if (arg2 == null) {
            return false;
        }

        // 如果两个List的大小不相等，则认为不相等
        if (arg1.size() != arg2.size()) {
            return false;
        }

        // 遍历第一个List中的DataObject对象
        boolean[] useArray = new boolean[arg1.size()];
        for (int i = 0; i < arg1.size(); i++) {
            DataObject value1 = arg1.get(i);

            // 在第二个List中匹配
            boolean find = false;
            for (int ii = 0; ii < arg1.size(); ii++) {
                if (useArray[ii]) {
                    continue;
                }

                DataObject value2 = arg2.get(ii);

                // 比较两个DataObject对象是否相等
                boolean equal = this.compare(value1, value2);
                if (equal) {
                    useArray[ii] = true;
                    find = true;
                    break;
                }
            }

            // 匹配失败，返回不相等
            if (!find) {
                return false;
            }
        }
        return true;
    }
}
