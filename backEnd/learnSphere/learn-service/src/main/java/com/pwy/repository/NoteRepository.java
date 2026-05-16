package com.pwy.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pwy.entity.pojo.Note;
import org.springframework.stereotype.Repository;

@Repository
public interface NoteRepository extends BaseMapper<Note> {
}
