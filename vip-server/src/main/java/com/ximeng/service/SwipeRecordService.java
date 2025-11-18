// com.ximeng.service.SwipeRecordService.java
package com.ximeng.service;

import com.github.pagehelper.PageInfo;
import com.ximeng.vo.SwipeRecordVO;



public interface SwipeRecordService {
    PageInfo<SwipeRecordVO> getSwipeRecords(int pageNum, int pageSize, String keyword);
}