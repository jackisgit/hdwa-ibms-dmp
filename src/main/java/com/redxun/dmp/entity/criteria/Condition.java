package com.redxun.dmp.entity.criteria;

import com.redxun.dmp.entity.scene.SceneDataObject;
import com.redxun.dmp.entity.scene.SceneDataValue;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author abao
 * @since 2023/8/4
 * 查询条件集合类
 */
public class Condition {

    public static class ConditionAnd extends ConditionBase {
        public List<ConditionBase> criteriaList;

        public ConditionAnd() {
            this.type = "and";
        }

        public boolean match(SceneDataObject item) {
            for (ConditionBase criteria : this.criteriaList) {
                if (!criteria.match(item)) {
                    return false;
                }
            }
            return true;
        }
    }

    public static class ConditionNot extends ConditionBase {
        public ConditionBase criteria;

        public ConditionNot() {
            this.type = "not";
        }

        public boolean match(SceneDataObject item) {
            return !criteria.match(item);
        }
    }

    public static class ConditionOr extends ConditionBase {
        public List<ConditionBase> criteriaList;

        public ConditionOr() {
            this.type = "or";
        }

        public boolean match(SceneDataObject item) {
            for (ConditionBase criteria : this.criteriaList) {
                if (criteria.match(item)) {
                    return true;
                }
            }
            return false;
        }
    }

    public static class ConditionDefault extends ConditionBase {
        public Map<String, List<MatchBase>> column2MatchList = new ConcurrentHashMap<>(16);

        public ConditionDefault() {
            this.type = "default";
        }

        public boolean match(SceneDataObject item) {
            for (String column : column2MatchList.keySet()) {
                List<MatchBase> matchList = column2MatchList.get(column);
                SceneDataValue sdv = item.get(column);
                for (MatchBase match : matchList) {
                    if (!match.match(sdv)) {
                        return false;
                    }
                }
            }
            return true;
        }
    }


}
