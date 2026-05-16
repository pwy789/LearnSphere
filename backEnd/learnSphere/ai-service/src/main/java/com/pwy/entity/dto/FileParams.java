package com.pwy.entity.dto;

import lombok.Data;

//存储一个文件的一些基本信息
@Data
public class FileParams {

    private String filename; //文件名

    private Long size;  //文件大小

    private String type; //文件类型

    private String url; //文件url
}
