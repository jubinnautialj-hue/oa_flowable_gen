package com.oa.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.oa.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_menu")
public class SysMenu extends BaseEntity {

    private Long parentId;

    private String menuName;

    private String menuType;

    private String path;

    private String component;

    private String icon;

    private Integer sort;

    private String perms;

    private Integer status;

    private Integer visible;

    private List<SysMenu> children;
}
