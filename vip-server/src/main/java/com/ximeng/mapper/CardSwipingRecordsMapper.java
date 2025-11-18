// com.ximeng.mapper.CardSwipingRecordsMapper.java
package com.ximeng.mapper;

import com.ximeng.vo.SwipeRecordVO;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
import java.util.Map;


/**
 * 刷卡记录Mapper接口
 */
@Mapper
public interface CardSwipingRecordsMapper {
    List<SwipeRecordVO> getSwipeRecords(Map<String, Object> params);
}