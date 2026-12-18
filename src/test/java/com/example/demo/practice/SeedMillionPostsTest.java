package com.example.demo.practice;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;

@SpringBootTest
public class SeedMillionPostsTest {

    @Autowired
    private DataSource dataSource;

    @Test
    @Disabled("需要灌100万数据时，暂时注释掉这行再点运行") // 防止平时 mvn test 误跑
    void seed1MillionPosts() throws Exception {
        long start = System.currentTimeMillis();
        String sql = "INSERT INTO posts (user_id, title, content, status) VALUES (?, ?, ?, ?)";
        String[] topics = {"Java", "MySQL", "Spring", "Redis", "Docker"};

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false); // 1. 关自动提交

            for (int i = 1; i <= 1_000_000; i++) {
                ps.setLong(1, (i % 10_000) + 1); // 模拟 1 万个作者，每人约 100 篇
                ps.setString(2, topics[i % topics.length] + " 实战笔记 #" + i);
                ps.setString(3, "这是第 " + i + " 篇测试帖子正文，用于百万级索引与慢查询调优实验。");
                ps.setInt(4, (i % 10 == 0) ? 0 : 1); // 90% 已发布(1)，10% 草稿(0)
                ps.addBatch(); // 2. 攒进批次

                if (i % 10_000 == 0) {
                    ps.executeBatch(); // 3. 每 1 万条发一次包并提交
                    conn.commit();
                    ps.clearBatch();
                    if (i % 100_000 == 0) {
                        System.out.println("已灌入: " + i + " 条");
                    }
                }
            }
        }
        System.out.println("100万条灌库完成，总耗时: " + (System.currentTimeMillis() - start) + " ms");
    }
}