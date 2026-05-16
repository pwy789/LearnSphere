package com.pwy.entity.other;

import com.pwy.entity.vo.GetQues;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

//将不同分类的题目分类存储
@AllArgsConstructor
@NoArgsConstructor
@Data
public class QuestionCate {

    private String type; //题目类型

    private List<GetQues> questions;
}
