package com.pwy.mediaGet.impl;

import com.pwy.mediaGet.VideoGetTemplate;
import org.springframework.stereotype.Component;

@Component(value = "adminGet")
public class AdminGet extends VideoGetTemplate {


    @Override
    protected boolean verify(String sectionId) {
       return true;
    }

}
