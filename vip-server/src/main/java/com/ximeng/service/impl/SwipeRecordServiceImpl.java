// com.ximeng.service.impl.SwipeRecordServiceImpl.java
package com.ximeng.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ximeng.mapper.CardSwipingRecordsMapper;
import com.ximeng.service.SwipeRecordService;
import com.ximeng.vo.SwipeRecordVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class SwipeRecordServiceImpl implements SwipeRecordService {

    @Autowired
    private CardSwipingRecordsMapper cardSwipingRecordsMapper;

    @Override
    public PageInfo<SwipeRecordVO> getSwipeRecords(int pageNum, int pageSize, String keyword) {
        PageHelper.startPage(pageNum, pageSize);
        Map<String, Object> params = new HashMap<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            params.put("keyword", keyword.trim());
        }
        return new PageInfo<>(cardSwipingRecordsMapper.getSwipeRecords(params));
    }
}