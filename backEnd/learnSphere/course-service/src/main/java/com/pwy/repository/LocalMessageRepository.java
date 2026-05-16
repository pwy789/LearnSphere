package com.pwy.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pwy.entity.pojo.LocalMessage;
import org.springframework.stereotype.Repository;

@Repository
public interface LocalMessageRepository extends BaseMapper<LocalMessage> {

}
