package com.pwy.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.entity.pojo.QueOptions;
import com.pwy.service.QueOptionsService;
import com.pwy.repository.QueOptionsRepository;
import org.springframework.stereotype.Service;

/**
* @author 彭文宇
* @description 针对表【que_options(单/多选题选项表)】的数据库操作Service实现
* @createDate 2025-09-22 19:41:48
*/
@Service
public class QueOptionsServiceImpl extends ServiceImpl<QueOptionsRepository, QueOptions>
    implements QueOptionsService{

}




