package com.pwy.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class VideoList {
    private String id;
    //这个fileName是上传的用户取得名字,不是服务器中文件名
    private String fileName;

    private String fileURL;
}
