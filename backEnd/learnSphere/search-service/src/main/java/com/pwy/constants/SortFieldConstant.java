package com.pwy.constants;


import java.util.ArrayList;
import java.util.List;

public  class SortFieldConstant {

    public static final List<String> fields;

    static {
        fields=new ArrayList<>();
        fields.add("createTime");
        fields.add("joinNumber");
        fields.add("price");
    }
}
