package com.pwy.entity.dto;

import com.pwy.enums.NoteFormatEnum;
import lombok.Data;

@Data
public class NewNote {

    private String title;

    private Long folderId;

    private String content;

    private NoteFormatEnum format;
}
