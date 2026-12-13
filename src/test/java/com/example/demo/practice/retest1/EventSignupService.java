package com.example.demo.practice.retest1;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * 活动报名业务服务。
 * <p>
 * 提示：
 * - register(...) 方法仅用于校验 Controller 是否正确通过 Spring 容器注入本服务（切勿手动 new）；
 * - 请完成 TODO 2 的 sumRevenueByEvent(...) 方法。
 */
@Service
public class EventSignupService {

    public SignupRecord register(Long eventId, SignupRequest request) {
        throw new IllegalStateException("检测到你手动 new 了 EventSignupService，绕过了 Spring 容器！请改用构造器注入。");
    }

    /**
     * TODO 2：按活动 ID 汇总「已确认报名」的总收入。
     * <p>
     * 业务规则：
     * 1. 若 records 为 null 或空列表，直接返回空 Map；
     * 2. 遍历 records 时跳过以下脏数据/非目标数据：
     *    - 元素本身为 null；
     *    - status 不是 "CONFIRMED"（注意防 NullPointerException）；
     *    - eventId、unitPrice 或 seats 为 null，或 seats <= 0；
     * 3. 单条记录金额 = unitPrice * seats（使用 BigDecimal 精确乘法）；
     * 4. 按 eventId 累加到 Map<Long, BigDecimal> 中返回。
     */
    public Map<Long, BigDecimal> sumRevenueByEvent(List<SignupRecord> records) {
        // TODO 2: 请在此实现分组累加逻辑
        Map<Long,BigDecimal> ans=new HashMap<>();
        if(records==null){
            return ans;
        }
        BigDecimal total=new BigDecimal(0);
        for(SignupRecord rr :records){

            if(rr==null ||!"CONFIRMED".equals(rr.getStatus()) || rr.getEventId()==null
            || rr.getUnitPrice()==null || rr.getSeats()==null || rr.getSeats()<=0){
                continue;
            }else{
                BigDecimal nowprice=rr.getUnitPrice().multiply(BigDecimal.valueOf(rr.getSeats()));
                nowprice=nowprice.add(ans.getOrDefault(rr.getEventId(),BigDecimal.ZERO));
                ans.put(rr.getEventId(),nowprice);
            }

        }
        return ans;
    }
}
