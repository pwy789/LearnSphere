package com.pwy.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.entity.pojo.WxStudentBindInfo;
import com.pwy.repository.WxStudentBindInfoRepository;
import com.pwy.service.WxStudentBindInfoService;
import org.springframework.stereotype.Service;

@Service
public class WxStudentBindInfoServiceImpl extends ServiceImpl<WxStudentBindInfoRepository, WxStudentBindInfo> implements WxStudentBindInfoService {
}
