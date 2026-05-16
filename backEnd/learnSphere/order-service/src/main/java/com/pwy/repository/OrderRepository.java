package com.pwy.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pwy.entity.pojo.Orders;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface OrderRepository extends BaseMapper<Orders> {
    List<Map<String,Object>> getSysWeekIncomeStatistics();
}
