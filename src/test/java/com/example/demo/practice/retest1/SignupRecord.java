package com.example.demo.practice.retest1;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 活动报名记录实体（只读模型，无需修改）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignupRecord {
    private Long id;
    private Long eventId;
    private String nickname;
    private String contactEmail;
    private Integer seats;
    private BigDecimal unitPrice;
    /**
     * 报名状态："CONFIRMED"（已确认） / "CANCELLED"（已取消）
     */
    private String status;
}
