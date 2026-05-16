package com.pwy.entity.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class SubCategory {
    @TableId(type = IdType.AUTO)
    private Integer id;

    private String name;

    private Integer categoryId;

    private Short status;

}
