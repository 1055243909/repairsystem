package com.community.repairsystem.service;

import com.community.repairsystem.dto.RepairDTO;
import com.community.repairsystem.dto.RepairRequest;
import com.community.repairsystem.entity.ChatMessage;
import com.community.repairsystem.entity.Notification;
import com.community.repairsystem.entity.Repair;
import com.community.repairsystem.entity.User;
import com.community.repairsystem.enums.RepairStatus;
import com.community.repairsystem.repository.ChatMessageRepository;
import com.community.repairsystem.repository.RepairRepository;
import com.community.repairsystem.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RepairService {

    @Autowired
    private RepairRepository repairRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    // 创建报修
    public Repair createRepair(RepairRequest repairRequest, User resident) {
        System.out.println("开始创建报修:");
        System.out.println("标题: " + repairRequest.getTitle());
        System.out.println("位置: " + repairRequest.getLocation());
        System.out.println("描述: " + repairRequest.getDescription());
        System.out.println("居民: " + resident.getName());

        try {
            Repair repair = new Repair(
                    repairRequest.getTitle(),
                    repairRequest.getDescription(),
                    repairRequest.getLocation(),
                    resident
            );

            Repair savedRepair = repairRepository.save(repair);
            System.out.println("报修保存成功，ID: " + savedRepair.getId());

            // 创建通知：报修创建成功
            try {
                notificationService.createNotificationForUser(
                        resident.getId(),
                        "报修提交成功",
                        "您的报修申请 \"" + repairRequest.getTitle() + "\" 已提交成功，请等待管理员审核。",
                        Notification.NotificationType.REPAIR_CREATED,
                        savedRepair.getId()
                );
                System.out.println("报修创建通知发送成功");
            } catch (Exception e) {
                // 通知创建失败不影响主要业务
                System.err.println("创建报修通知失败: " + e.getMessage());
            }

            return savedRepair;
        } catch (Exception e) {
            System.out.println("保存报修时发生错误:");
            e.printStackTrace();
            throw e;
        }
    }

    // 获取用户的报修记录
    public List<RepairDTO> getRepairsByResident(User resident) {
        System.out.println("开始查询居民的报修记录，居民ID: " + resident.getId());

        try {
            List<Repair> repairs = repairRepository.findByResidentOrderByCreateTimeDesc(resident);
            System.out.println("从数据库查询到记录数量: " + repairs.size());

            return repairs.stream()
                    .map(RepairDTO::fromEntity)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.out.println("查询报修记录时发生错误:");
            e.printStackTrace();
            throw e;
        }
    }

    // 获取维修工的报修记录
    public List<RepairDTO> getRepairsByWorker(User worker) {
        List<Repair> repairs = repairRepository.findByWorkerOrderByCreateTimeDesc(worker);
        return repairs.stream()
                .map(RepairDTO::fromEntity)
                .collect(Collectors.toList());
    }

    // 获取所有报修记录（管理员用）
    public List<RepairDTO> getAllRepairs() {
        List<Repair> repairs = repairRepository.findAllByOrderByCreateTimeDesc();
        return repairs.stream()
                .map(RepairDTO::fromEntity)
                .collect(Collectors.toList());
    }

    // 根据状态获取报修记录
    public List<RepairDTO> getRepairsByStatus(RepairStatus status) {
        List<Repair> repairs = repairRepository.findByStatusOrderByCreateTimeDesc(status);
        return repairs.stream()
                .map(RepairDTO::fromEntity)
                .collect(Collectors.toList());
    }

    // 审批报修（管理员）
    public Repair approveRepair(Long repairId, Long workerId, String remark, User admin) {
        Repair repair = repairRepository.findById(repairId).orElse(null);
        if (repair != null && repair.getStatus() == RepairStatus.PENDING) {
            repair.setStatus(RepairStatus.APPROVED);
            repair.setAdminRemark(remark);

            User worker = userRepository.findById(workerId).orElse(null);
            if (worker != null) {
                repair.setWorker(worker);
            }

            Repair savedRepair = repairRepository.save(repair);

            // 创建通知：报修审批通过（给居民）
            try {
                notificationService.createNotificationForUser(
                        repair.getResident().getId(),
                        "报修申请已通过",
                        "您的报修申请 \"" + repair.getTitle() + "\" 已通过审核，维修工将尽快联系您。",
                        Notification.NotificationType.REPAIR_APPROVED,
                        repairId
                );
                System.out.println("报修审批通过通知发送给居民成功");
            } catch (Exception e) {
                System.err.println("创建审批通知失败: " + e.getMessage());
            }

            // 创建通知：报修分配（给维修工）
            if (worker != null) {
                try {
                    notificationService.createNotificationForUser(
                            workerId,
                            "新的维修任务",
                            "您有一个新的维修任务：\"" + repair.getTitle() + "\"，请及时处理。",
                            Notification.NotificationType.REPAIR_ASSIGNED,
                            repairId
                    );
                    System.out.println("维修任务分配通知发送给维修工成功");
                } catch (Exception e) {
                    System.err.println("创建分配通知失败: " + e.getMessage());
                }
            }

            return savedRepair;
        }
        return null;
    }

    // 拒绝报修（管理员）
    public Repair rejectRepair(Long repairId, String remark, User admin) {
        Repair repair = repairRepository.findById(repairId).orElse(null);
        if (repair != null && repair.getStatus() == RepairStatus.PENDING) {
            repair.setStatus(RepairStatus.REJECTED);
            repair.setAdminRemark(remark);
            Repair savedRepair = repairRepository.save(repair);

            // 创建通知：报修审批拒绝（给居民）
            try {
                notificationService.createNotificationForUser(
                        repair.getResident().getId(),
                        "报修申请未通过",
                        "您的报修申请 \"" + repair.getTitle() + "\" 未通过审核。原因：" + (remark != null ? remark : "无具体说明"),
                        Notification.NotificationType.REPAIR_REJECTED,
                        repairId
                );
                System.out.println("报修拒绝通知发送成功");
            } catch (Exception e) {
                System.err.println("创建拒绝通知失败: " + e.getMessage());
            }

            return savedRepair;
        }
        return null;
    }

    // 开始维修（维修工）
    public Repair startRepair(Long repairId, User worker) {
        Repair repair = repairRepository.findById(repairId).orElse(null);
        if (repair != null && repair.getStatus() == RepairStatus.APPROVED
                && repair.getWorker() != null && repair.getWorker().getId().equals(worker.getId())) {
            repair.setStatus(RepairStatus.IN_PROGRESS);
            Repair savedRepair = repairRepository.save(repair);

            // 创建通知：开始维修（给居民）
            try {
                notificationService.createNotificationForUser(
                        repair.getResident().getId(),
                        "维修已开始",
                        "您的报修 \"" + repair.getTitle() + "\" 维修工已开始处理。",
                        Notification.NotificationType.REPAIR_STARTED,
                        repairId
                );
                System.out.println("开始维修通知发送成功");
            } catch (Exception e) {
                System.err.println("创建开始维修通知失败: " + e.getMessage());
            }

            return savedRepair;
        }
        return null;
    }

    // 完成维修（维修工）
    public Repair completeRepair(Long repairId, String remark, User worker) {
        Repair repair = repairRepository.findById(repairId).orElse(null);
        if (repair != null && (repair.getStatus() == RepairStatus.APPROVED
                || repair.getStatus() == RepairStatus.IN_PROGRESS)
                && repair.getWorker() != null && repair.getWorker().getId().equals(worker.getId())) {
            repair.setStatus(RepairStatus.COMPLETED);
            repair.setWorkerRemark(remark);
            Repair savedRepair = repairRepository.save(repair);

            // 创建通知：维修完成（给居民）
            try {
                String notificationContent = "您的报修 \"" + repair.getTitle() + "\" 已完成维修。";
                if (remark != null && !remark.trim().isEmpty()) {
                    notificationContent += "维修备注：" + remark;
                }

                notificationService.createNotificationForUser(
                        repair.getResident().getId(),
                        "维修已完成",
                        notificationContent,
                        Notification.NotificationType.REPAIR_COMPLETED,
                        repairId
                );
                System.out.println("维修完成通知发送成功");
            } catch (Exception e) {
                System.err.println("创建完成维修通知失败: " + e.getMessage());
            }

            return savedRepair;
        }
        return null;
    }

    // 根据ID获取报修
    public Repair getRepairById(Long id) {
        return repairRepository.findById(id).orElse(null);
    }

    // 删除报修记录（硬删除方式）
    public boolean deleteRepair(Long repairId) {
        System.out.println("开始删除报修记录，ID: " + repairId);

        try {
            Repair repair = repairRepository.findById(repairId).orElse(null);
            if (repair == null) {
                System.out.println("报修记录不存在，ID: " + repairId);
                return false;
            }

            System.out.println("找到报修记录: " + repair.getTitle() + "，状态: " + repair.getStatus());

            // 先删除关联的聊天记录（如果有的话）
            try {
                List<ChatMessage> chatMessages = chatMessageRepository.findByRepairOrderBySendTimeAsc(repair);
                if (chatMessages != null && !chatMessages.isEmpty()) {
                    System.out.println("开始删除关联的聊天记录，数量: " + chatMessages.size());
                    chatMessageRepository.deleteAll(chatMessages);
                    System.out.println("聊天记录删除成功");
                } else {
                    System.out.println("该报修记录没有关联的聊天记录");
                }
            } catch (Exception e) {
                System.err.println("删除聊天记录失败: " + e.getMessage());
                // 继续删除报修记录，不因为聊天记录删除失败而中断
            }

            // 删除报修记录
            repairRepository.delete(repair);
            System.out.println("报修记录删除成功，ID: " + repairId);

            // 创建通知：报修删除（给居民）
            try {
                notificationService.createNotificationForUser(
                        repair.getResident().getId(),
                        "报修记录已删除",
                        "您的报修记录 \"" + repair.getTitle() + "\" 已被管理员删除。",
                        Notification.NotificationType.REPAIR_DELETED,
                        null // 由于记录已删除，不关联具体报修ID
                );
                System.out.println("报修删除通知发送成功");
            } catch (Exception e) {
                System.err.println("创建删除通知失败: " + e.getMessage());
            }

            return true;
        } catch (Exception e) {
            System.err.println("删除报修记录时发生错误: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    // 批量删除报修记录
    public boolean deleteRepairs(List<Long> repairIds) {
        System.out.println("开始批量删除报修记录，数量: " + repairIds.size());

        try {
            for (Long repairId : repairIds) {
                boolean deleted = deleteRepair(repairId);
                if (!deleted) {
                    System.err.println("删除报修记录失败，ID: " + repairId);
                    // 可以选择继续删除其他记录，或者中断整个批量删除
                    // 这里选择继续删除其他记录
                }
            }
            System.out.println("批量删除报修记录完成");
            return true;
        } catch (Exception e) {
            System.err.println("批量删除报修记录时发生错误: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}