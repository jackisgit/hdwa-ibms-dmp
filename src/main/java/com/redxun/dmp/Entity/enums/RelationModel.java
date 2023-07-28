package com.redxun.dmp.Entity.enums;

import lombok.Data;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author ssz
 * @description 关系
 */
public enum RelationModel {

    BD2FL("Bd2Fl", "建筑下的楼层", "ArchSubset", "building", "floor"),
    BD2SP("Bd2Sp", "建筑下的空间", "ArchSubset", "building", "space"),
    FL2SP("Fl2Sp", "楼层下的空间", "ArchSubset", "floor", "space"),
    EQCTRL("EqCtrl", "设备控制设备", "MechCtrl", "equipment", "equipment"),
    EQ2SP("Eq2Sp", "设备服务空间", "MechInArch", "equipment", "space"),
    EQ2BD("Eq2Bd", "设备所在建筑", "MechInArch", "equipment", "building"),
    EQ2FL("Eq2Fl", "设备所在楼层", "MechInArch", "equipment", "floor"),
    SY2BD("Sy2Bd", "系统所在建筑", "MechInArch", "system", "building"),
    SP2SY("Sp2Sy", "空间所属系统", "MechInArch", "space", "system"),
    EQNORMAL("EqNormal", "照明配电箱供电照明控制模块", "MechPower", "equipment", "equipment"),
    SY2EQ("Sy2Eq", "系统下的设备", "MechSubset", "system", "equipment");

    /**
     * 关系编码
     */
    private String relCode;
    /**
     * 关系名称
     */
    private String relName;
    /**
     * 图类型
     */
    private String graphCode;
    /**
     * 主对象
     */
    private String objFrom;
    /**
     * 从对象
     */
    private String objTo;
    /**
     *
     */
    private String nameInTo;
    /**
     *
     */
    private String multiplicityTo;

    RelationModel(String relCode, String relName, String graphCode, String objFrom, String objTo) {
        this.relCode = relCode;
        this.relName = relName;
        this.graphCode = graphCode;
        this.objFrom = objFrom;
        this.objTo = objTo;
    }

    /**
     * @param relCode 关系编码
     * @return
     * @description 根据关系编码获取关系
     */
    public static RelationModel getRelation(String relCode) {
        if (StringUtils.isEmpty(relCode)) {
            return null;
        }
        for (RelationModel relation : RelationModel.values()) {
            if (relation.relCode.equals(relCode)) {
                return relation;
            }
        }
        return null;
    }


    /**
     * @return
     * @description 获取关系枚举
     */
    public static List<Rel> listRelation() {
        List<Rel> list = new ArrayList<>();
        for (RelationModel relation : RelationModel.values()) {
            Rel rel = new Rel();
            BeanUtils.copyProperties(relation, rel);
            list.add(rel);
        }
        return list;
    }

    /**
     * @return
     * @description 获取objType列表
     */
    public static Set<String> listObjType() {
        Set<String> objType = new HashSet<>();
        for (RelationModel relation : RelationModel.values()) {
            objType.add(relation.getObjFrom());
            objType.add(relation.getObjTo());
        }
        return objType;
    }


    public String getRelCode() {
        return relCode;
    }

    public void setRelCode(String relCode) {
        this.relCode = relCode;
    }

    public String getRelName() {
        return relName;
    }

    public void setRelName(String relName) {
        this.relName = relName;
    }

    public String getGraphCode() {
        return graphCode;
    }

    public void setGraphCode(String graphCode) {
        this.graphCode = graphCode;
    }

    public void setObjFrom(String objFrom) {
        this.objFrom = objFrom;
    }

    public void setObjTo(String objTo) {
        this.objTo = objTo;
    }

    public String getObjFrom() {
        return objFrom;
    }

    public String getObjTo() {
        return objTo;
    }

    @Data
    public static class Rel {
        /**
         * 关系编码
         */
        private String relCode;
        /**
         * 关系名称
         */
        private String relName;
        /**
         * 图类型
         */
        private String graphCode;
        /**
         * 主对象
         */
        private String objFrom;
        /**
         * 从对象
         */
        private String objTo;
    }
}
