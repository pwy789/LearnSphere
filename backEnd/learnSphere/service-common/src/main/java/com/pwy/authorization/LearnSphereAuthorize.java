package com.pwy.authorization;

import com.pwy.enums.AuthorizeTypeEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LearnSphereAuthorize {

    String[] authorities() default "";

    AuthorizeTypeEnum authorizeType() default AuthorizeTypeEnum.ALL;
}
