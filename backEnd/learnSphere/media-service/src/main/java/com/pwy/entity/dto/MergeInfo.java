package com.pwy.entity.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MergeInfo {
    private String fileMd5;

    private String fileName;

    private Integer totalChunk;

    public MergeInfo(String fileMd5,String fileName){
        this.fileMd5=fileMd5;

        this.fileName=fileName;
    }


}
