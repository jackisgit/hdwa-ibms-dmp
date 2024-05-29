package com.redxun.dmp.entity.config;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 工程信息化设备映射实体类
 *
 * @author abao
 * @since 2024/5/27
 */
@Data
@Accessors(chain = true)
@TableName(value = "w_config_engin_info_equip_mapping")
public class ConfigEnginInfoEquipMapping implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 设备id
     */
    @TableId(value = "ID_", type = IdType.INPUT)
    private String id;

    /**
     * 广场id
     */
    @TableField(value = "PLAZA_ID_")
    private String plazaId;

    /**
     * 系统编码
     */
    @TableField(value = "SYS_ORIGIN_")
    private String sysOrigin;

    /**
     * 状态
     */
    @TableField(value = "STATE_")
    private String state;

    /**
     * localId
     */
    @TableField(value = "LOCAL_ID_")
    private String localId;

    /**
     * localName
     */
    @TableField(value = "LOCAL_NAME_")
    private String localName;

    /**
     * 设备类型编码
     */
    @TableField(value = "CLASS_CODE_")
    private String classCode;

    /**
     * 设备类型名称
     */
    @TableField(value = "CLASS_NAME_")
    private String className;

    /**
     * 创建时间
     */
    @TableField(value = "CREATE_TIME_")
    private String createTime;

    /**
     * 修改时间
     */
    @TableField(value = "UPDATE_TIME_")
    private String updateTime;

    /**
     * 机电项目id
     */
    @TableField(value = "PROJECT_ID_")
    private String projectId;


    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        ConfigEnginInfoEquipMapping other = (ConfigEnginInfoEquipMapping) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getPlazaId() == null ? other.getPlazaId() == null : this.getPlazaId().equals(other.getPlazaId()))
                && (this.getSysOrigin() == null ? other.getSysOrigin() == null : this.getSysOrigin().equals(other.getSysOrigin()))
                && (this.getState() == null ? other.getState() == null : this.getState().equals(other.getState()))
                && (this.getLocalId() == null ? other.getLocalId() == null : this.getLocalId().equals(other.getLocalId()))
                && (this.getLocalName() == null ? other.getLocalName() == null : this.getLocalName().equals(other.getLocalName()))
                && (this.getClassCode() == null ? other.getClassCode() == null : this.getClassCode().equals(other.getClassCode()))
                && (this.getClassName() == null ? other.getClassName() == null : this.getClassName().equals(other.getClassName()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getProjectId() == null ? other.getProjectId() == null : this.getProjectId().equals(other.getProjectId()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getPlazaId() == null) ? 0 : getPlazaId().hashCode());
        result = prime * result + ((getSysOrigin() == null) ? 0 : getSysOrigin().hashCode());
        result = prime * result + ((getState() == null) ? 0 : getState().hashCode());
        result = prime * result + ((getLocalId() == null) ? 0 : getLocalId().hashCode());
        result = prime * result + ((getLocalName() == null) ? 0 : getLocalName().hashCode());
        result = prime * result + ((getClassCode() == null) ? 0 : getClassCode().hashCode());
        result = prime * result + ((getClassName() == null) ? 0 : getClassName().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getProjectId() == null) ? 0 : getProjectId().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", plazaId=").append(plazaId);
        sb.append(", sysOrigin=").append(sysOrigin);
        sb.append(", state=").append(state);
        sb.append(", localId=").append(localId);
        sb.append(", localName=").append(localName);
        sb.append(", classCode=").append(classCode);
        sb.append(", className=").append(className);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", projectId=").append(projectId);
        sb.append(", serialVersionUID=").append(serialVersionUID);
        sb.append("]");
        return sb.toString();
    }
}