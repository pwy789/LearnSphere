package com.pwy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.common.Result;
import com.pwy.entity.dto.NewNote;
import com.pwy.entity.pojo.Note;

public interface NoteService extends IService<Note> {
    Result newNote(NewNote params);

    Result saveNote(Note note);
}
