package com.pwy.mediaGet;

import com.pwy.common.CustomException;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;


@Component
public class GetVideoContext  implements ApplicationContextAware {

    private  ApplicationContext applicationContext;


    public VideoGetTemplate getImpl(String role){
        if(applicationContext!=null){
            return (VideoGetTemplate) applicationContext.getBean(role+"Get");
        }else {
            throw new CustomException("媒资获取工程类初始化未完成！");
        }

    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext=applicationContext;
    }
}
