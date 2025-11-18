package com.ximeng.controller;



import com.ximeng.result.PageResult;
import com.ximeng.result.Result;
import com.ximeng.service.VipService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RequestMapping("/vip")
@RestController
@Slf4j
public class VipListController {

    @Autowired
    private VipService vipService;

    /**
     * 获取会员列表（支持关键字搜索，不使用分页）
     * @param keyword 搜索关键字
     * @return 会员列表结果
     */
    @RequestMapping("/vipList")
    public Result<PageResult> vipList(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "keyword", required = false) String keyword

    ) {
        log.info("获取会员列表，keyword: {}", keyword);

        List<Map> vipList;
        int total;

        if (keyword != null && !keyword.trim().isEmpty()) {
            log.info("使用关键字搜索会员列表，keyword: {}", keyword);
            // 执行搜索查询
            vipList = vipService.searchVipList(keyword);
            total = vipList.size();
        }  else {
            // 执行普通分页查询
            total = vipService.getVipListCount();
            vipList = vipService.getVipListByPage(pageNum, pageSize);
        }

        PageResult pageResult = new PageResult(total, vipList);
        return Result.success(pageResult);
    }



//    /**
//     * 处理会员刷卡请求，减少会员使用次数
//     * @param id 会员ID
//     * @return 操作结果
//     */
//    @RequestMapping("/swipeCard")
//    public Result<String> swipeCard(@RequestParam("id") Long id) {
//        log.info("会员刷卡，ID: {}", id);
//
//        // 调用服务层减少会员次数
//        try {
//            vipService.decreaseVipCount(id);
//            return Result.success("刷卡成功");
//        } catch (Exception e) {
//            log.error("刷卡失败，ID: {}", id, e);
//            return Result.error("刷卡失败：" + e.getMessage());
//        }
//    }
    /**
     * 处理会员刷卡请求，减少会员使用次数并记录划卡信息
     * @param id 会员ID
     * @param swipeInfo 划卡信息（备注和图片路径）
     * @return 操作结果
     */
    @RequestMapping("/swipeCard")
    public Result<String> swipeCard(@RequestParam("id") Long id, @RequestBody(required = false) Map<String, Object> swipeInfo) {
        log.info("会员刷卡，ID: {}, 划卡信息: {}", id, swipeInfo);

        try {
            // 先减少会员次数
            int updated = vipService.decreaseVipCountByMemberId(id);
            if (updated <= 0) {
                return Result.error("刷卡失败：会员卡次数不足或会员不存在");
            }

            // 记录划卡信息
            if (swipeInfo != null) {
                // 获取会员卡ID
                Long cardId = vipService.getCardIdByMemberId(id);
                if (cardId != null) {
                    swipeInfo.put("cardId", cardId);
                    vipService.addSwipeRecord(swipeInfo);
                }
            }

            return Result.success("刷卡成功");
        } catch (Exception e) {
            log.error("刷卡失败，ID: {}", id, e);
            return Result.error("刷卡失败：" + e.getMessage());
        }
    }


    /**
     * 添加会员
     * @param vipInfo 会员信息
     * @return 操作结果
     */
    @PostMapping("/addVip")
    public Result<String> addVip(@RequestBody Map<String, Object> vipInfo) {
        log.info("添加会员: {}", vipInfo);

        try {
            vipService.addVipList(vipInfo);
            return Result.success("添加会员成功");
        } catch (Exception e) {
            log.error("添加会员失败", e);
            return Result.error("添加会员失败");
        }
    }

    /**
     * 会员充值接口
     * @param rechargeInfo 充值信息
     * @return 操作结果
     */
    @PostMapping("/recharge")
    public Result<String> rechargeVip(@RequestBody Map<String, Object> rechargeInfo) {
        log.info("会员充值: {}", rechargeInfo);

        try {
            vipService.rechargeVip(rechargeInfo);
            return Result.success("充值成功");
        } catch (Exception e) {
            log.error("充值失败", e);
            return Result.error("充值失败：" + e.getMessage());
        }
    }
}
