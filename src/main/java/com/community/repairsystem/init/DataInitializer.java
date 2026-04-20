package com.community.repairsystem.init;

import com.community.repairsystem.entity.ForumComment;
import com.community.repairsystem.entity.ForumPost;
import com.community.repairsystem.entity.ForumReaction;
import com.community.repairsystem.entity.Repair;
import com.community.repairsystem.entity.User;
import com.community.repairsystem.enums.ForumReactionType;
import com.community.repairsystem.enums.ForumReviewStatus;
import com.community.repairsystem.enums.RepairStatus;
import com.community.repairsystem.enums.UserRole;
import com.community.repairsystem.repository.ForumCommentRepository;
import com.community.repairsystem.repository.ForumPostRepository;
import com.community.repairsystem.repository.ForumReactionRepository;
import com.community.repairsystem.repository.RepairRepository;
import com.community.repairsystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RepairRepository repairRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ForumPostRepository forumPostRepository;

    @Autowired
    private ForumCommentRepository forumCommentRepository;

    @Autowired
    private ForumReactionRepository forumReactionRepository;

    @Override
    public void run(String... args) {
        // 检查是否已有数据，避免重复初始化
        if (userRepository.count() == 0) {
            initUsers();
            initRepairs();
        }
        initForumData();
    }

    private void initUsers() {
        // 创建管理员用户
        User admin = new User(
                "admin",
                passwordEncoder.encode("admin123"),
                UserRole.ADMIN,
                "系统管理员",
                "13800000000",
                "社区管理中心"
        );

        // 创建居民用户
        User resident1 = new User(
                "resident1",
                passwordEncoder.encode("resident123"),
                UserRole.RESIDENT,
                "张三",
                "13900000001",
                "1号楼101室"
        );

        User resident2 = new User(
                "resident2",
                passwordEncoder.encode("resident123"),
                UserRole.RESIDENT,
                "李四",
                "13900000002",
                "2号楼202室"
        );

        // 创建维修工用户
        User worker1 = new User(
                "worker1",
                passwordEncoder.encode("worker123"),
                UserRole.WORKER,
                "王师傅",
                "13900000003",
                "维修部"
        );

        User worker2 = new User(
                "worker2",
                passwordEncoder.encode("worker123"),
                UserRole.WORKER,
                "李师傅",
                "13900000004",
                "维修部"
        );

        userRepository.saveAll(Arrays.asList(admin, resident1, resident2, worker1, worker2));
        System.out.println("初始用户数据创建完成！");
    }

    private void initRepairs() {
        User resident1 = userRepository.findByUsername("resident1").orElse(null);
        User resident2 = userRepository.findByUsername("resident2").orElse(null);
        User worker1 = userRepository.findByUsername("worker1").orElse(null);

        if (resident1 != null && resident2 != null && worker1 != null) {
            // 创建不同状态的报修记录
            Repair repair1 = new Repair(
                    "水管漏水",
                    "厨房水龙头一直在漏水，需要紧急维修",
                    "1号楼101室厨房",
                    resident1
            );
            repair1.setStatus(RepairStatus.PENDING);

            Repair repair2 = new Repair(
                    "电路故障",
                    "客厅插座没有电，可能是线路问题",
                    "1号楼101室客厅",
                    resident1
            );
            repair2.setStatus(RepairStatus.APPROVED);
            repair2.setWorker(worker1);
            repair2.setAdminRemark("已安排王师傅处理");

            Repair repair3 = new Repair(
                    "门窗损坏",
                    "阳台门关不紧，有安全隐患",
                    "2号楼202室阳台",
                    resident2
            );
            repair3.setStatus(RepairStatus.COMPLETED);
            repair3.setWorker(worker1);
            repair3.setAdminRemark("紧急处理");
            repair3.setWorkerRemark("已更换门锁，测试正常");
            repair3.setCreateTime(LocalDateTime.now().minusDays(2));
            repair3.setUpdateTime(LocalDateTime.now().minusDays(1));

            Repair repair4 = new Repair(
                    "空调不制冷",
                    "卧室空调制冷效果很差",
                    "2号楼202室主卧",
                    resident2
            );
            repair4.setStatus(RepairStatus.REJECTED);
            repair4.setAdminRemark("已过保修期，请联系厂家维修");

            repairRepository.saveAll(Arrays.asList(repair1, repair2, repair3, repair4));
            System.out.println("初始报修数据创建完成！");
        }
    }

    private void initForumData() {
        if (forumPostRepository.count() > 0) {
            return;
        }

        User resident1 = getSeedUser("resident1", UserRole.RESIDENT);
        User resident2 = getSeedUser("resident2", UserRole.RESIDENT);
        User worker1 = getSeedUser("worker1", UserRole.WORKER);
        User admin = getSeedUser("admin", UserRole.ADMIN);

        if (resident1 == null || resident2 == null || worker1 == null || admin == null) {
            return;
        }

        ForumPost post1 = new ForumPost(
                "楼道照明改造建议",
                "最近 3 号楼楼道灯经常闪烁，建议统一更换为节能 LED，并增加夜间感应开关。",
                resident1
        );
        post1.setPinned(true);
        post1.setReviewStatus(ForumReviewStatus.APPROVED);

        ForumPost post2 = new ForumPost(
                "维修工具共享时间安排",
                "我是维修工王师傅，建议每周二和周五晚间安排一次公共区域小故障集中处理，大家可以提前留言。",
                worker1
        );
        post2.setReviewStatus(ForumReviewStatus.APPROVED);

        ForumPost post3 = new ForumPost(
                "建议增设电动车充电棚",
                "目前雨天充电不方便，希望物业评估在 2 号楼附近增设带雨棚的充电点。",
                resident2
        );
        post3.setReviewStatus(ForumReviewStatus.PENDING);
        post3.setVisible(false);
        post3.setReviewRemark("等待管理员审核");

        ForumPost post4 = new ForumPost(
                "小区外墙广告清理倡议",
                "近期看到外墙小广告增多，建议组织一次志愿清理活动并设置举报奖励。",
                resident1
        );
        post4.setReviewStatus(ForumReviewStatus.REJECTED);
        post4.setVisible(false);
        post4.setReviewRemark("内容与论坛主题关联较弱，建议调整后重新发布");

        forumPostRepository.saveAll(Arrays.asList(post1, post2, post3, post4));

        ForumComment c1 = new ForumComment("支持这个建议，我这层也有同样问题。", post1, resident2, null);
        ForumComment c2 = new ForumComment("本周会先巡检 3 号楼，确认后统一处理。", post1, worker1, null);
        forumCommentRepository.saveAll(Arrays.asList(c1, c2));

        ForumComment c3 = new ForumComment("太好了，期待尽快安排。", post1, resident1, c2);
        ForumComment c4 = new ForumComment("我也愿意做志愿者协助统计。", post2, resident1, null);
        forumCommentRepository.saveAll(Arrays.asList(c3, c4));

        forumReactionRepository.saveAll(Arrays.asList(
                new ForumReaction(post1, resident1, ForumReactionType.LIKE),
                new ForumReaction(post1, resident2, ForumReactionType.LIKE),
                new ForumReaction(post1, worker1, ForumReactionType.FAVORITE),
                new ForumReaction(post2, resident1, ForumReactionType.LIKE),
                new ForumReaction(post2, resident2, ForumReactionType.FAVORITE),
                new ForumReaction(post2, worker1, ForumReactionType.LIKE)
        ));

        System.out.println("初始论坛数据创建完成！");
    }

    private User getSeedUser(String username, UserRole role) {
        return userRepository.findByUsername(username)
                .orElseGet(() -> userRepository.findByRole(role).stream().findFirst().orElse(null));
    }

}