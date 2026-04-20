package com.community.repairsystem.controller;

import com.community.repairsystem.dto.RepairDTO;
import com.community.repairsystem.dto.RepairRequest;
import com.community.repairsystem.entity.Repair;
import com.community.repairsystem.entity.User;
import com.community.repairsystem.enums.RepairStatus;
import com.community.repairsystem.service.RepairService;
import com.community.repairsystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/repairs")
/*@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"})*/
public class RepairController {

    @Autowired
    private RepairService repairService;

    @Autowired
    private UserService userService;

    // 居民创建报修
    @PostMapping
    public ResponseEntity<?> createRepair(@RequestBody RepairRequest repairRequest,
                                          @RequestParam Long residentId) {
        System.out.println("接收到创建报修请求:");
        System.out.println("居民ID: " + residentId);
        System.out.println("报修数据: " + repairRequest);

        try {
            User resident = userService.getUserById(residentId);
            if (resident == null) {
                System.out.println("用户不存在，ID: " + residentId);
                return ResponseEntity.badRequest().body("用户不存在");
            }
            System.out.println("找到用户: " + resident.getName());

            Repair repair = repairService.createRepair(repairRequest, resident);
            System.out.println("报修创建成功，ID: " + repair.getId());

            return ResponseEntity.ok(RepairDTO.fromEntity(repair));
        } catch (Exception e) {
            System.out.println("创建报修时发生错误:");
            e.printStackTrace();
            return ResponseEntity.status(500).body("创建报修失败: " + e.getMessage());
        }
    }

    // 获取用户的报修记录
    @GetMapping("/resident/{residentId}")
    public ResponseEntity<List<RepairDTO>> getRepairsByResident(@PathVariable Long residentId) {
        System.out.println("接收到获取报修记录请求，居民ID: " + residentId);

        try {
            User resident = userService.getUserById(residentId);
            if (resident == null) {
                System.out.println("用户不存在，ID: " + residentId);
                return ResponseEntity.notFound().build();
            }

            System.out.println("找到用户: " + resident.getName());
            List<RepairDTO> repairs = repairService.getRepairsByResident(resident);
            System.out.println("找到报修记录数量: " + repairs.size());

            return ResponseEntity.ok(repairs);
        } catch (Exception e) {
            System.out.println("获取报修记录时发生错误:");
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    // 获取维修工的报修记录
    @GetMapping("/worker/{workerId}")
    public ResponseEntity<List<RepairDTO>> getRepairsByWorker(@PathVariable Long workerId) {
        User worker = userService.getUserById(workerId);
        if (worker == null) {
            return ResponseEntity.notFound().build();
        }
        List<RepairDTO> repairs = repairService.getRepairsByWorker(worker);
        return ResponseEntity.ok(repairs);
    }

    // 获取所有报修记录（管理员）
    @GetMapping("/admin/all")
    public ResponseEntity<List<RepairDTO>> getAllRepairs() {
        List<RepairDTO> repairs = repairService.getAllRepairs();
        return ResponseEntity.ok(repairs);
    }

    // 根据状态获取报修记录
    @GetMapping("/status/{status}")
    public ResponseEntity<List<RepairDTO>> getRepairsByStatus(@PathVariable RepairStatus status) {
        List<RepairDTO> repairs = repairService.getRepairsByStatus(status);
        return ResponseEntity.ok(repairs);
    }

    // 管理员审批报修 - 简单版本
    @PostMapping("/{repairId}/approve")
    public ResponseEntity<?> approveRepair(@PathVariable Long repairId,
                                           @RequestParam Long workerId,
                                           @RequestParam String remark) {
        try {
            Repair repair = repairService.approveRepair(repairId, workerId, remark, null);
            if (repair != null) {
                return ResponseEntity.ok(Map.of("success", true, "message", "报修已批准"));
            }
            return ResponseEntity.badRequest().body("审批失败");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("审批失败: " + e.getMessage());
        }
    }

    // 管理员拒绝报修 - 简单版本
    @PostMapping("/{repairId}/reject")
    public ResponseEntity<?> rejectRepair(@PathVariable Long repairId,
                                          @RequestParam String remark) {
        try {
            Repair repair = repairService.rejectRepair(repairId, remark, null);
            if (repair != null) {
                return ResponseEntity.ok(Map.of("success", true, "message", "报修已拒绝"));
            }
            return ResponseEntity.badRequest().body("拒绝失败");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("拒绝失败: " + e.getMessage());
        }
    }

    // 开始维修（维修工）
    @PostMapping("/{repairId}/start")
    public ResponseEntity<?> startRepair(@PathVariable Long repairId,
                                         @RequestParam Long workerId) {
        System.out.println("开始维修，报修ID: " + repairId + ", 维修工ID: " + workerId);

        try {
            User worker = userService.getUserById(workerId);
            if (worker == null) {
                return ResponseEntity.badRequest().body("维修工不存在");
            }

            Repair repair = repairService.startRepair(repairId, worker);
            if (repair != null) {
                // 返回简单成功响应
                return ResponseEntity.ok(Map.of(
                        "success", true,
                        "message", "已开始维修",
                        "repairId", repair.getId()
                ));
            }
            return ResponseEntity.badRequest().body("开始维修失败");
        } catch (Exception e) {
            System.out.println("开始维修时发生错误:");
            e.printStackTrace();
            return ResponseEntity.status(500).body("开始维修失败: " + e.getMessage());
        }
    }

    // 完成维修（维修工）
    @PostMapping("/{repairId}/complete")
    public ResponseEntity<?> completeRepair(@PathVariable Long repairId,
                                            @RequestParam Long workerId,
                                            @RequestParam String remark) {
        System.out.println("完成维修，报修ID: " + repairId + ", 维修工ID: " + workerId);

        try {
            User worker = userService.getUserById(workerId);
            if (worker == null) {
                return ResponseEntity.badRequest().body("维修工不存在");
            }

            Repair repair = repairService.completeRepair(repairId, remark, worker);
            if (repair != null) {
                // 返回简单成功响应
                return ResponseEntity.ok(Map.of(
                        "success", true,
                        "message", "维修完成",
                        "repairId", repair.getId()
                ));
            }
            return ResponseEntity.badRequest().body("完成维修失败");
        } catch (Exception e) {
            System.out.println("完成维修时发生错误:");
            e.printStackTrace();
            return ResponseEntity.status(500).body("完成维修失败: " + e.getMessage());
        }
    }

    // 删除报修记录（管理员）
    @DeleteMapping("/{repairId}")
    public ResponseEntity<?> deleteRepair(@PathVariable Long repairId) {
        System.out.println("接收到删除报修请求，报修ID: " + repairId);

        try {
            // 检查报修记录是否存在
            Repair repair = repairService.getRepairById(repairId);
            if (repair == null) {
                System.out.println("报修记录不存在，ID: " + repairId);
                return ResponseEntity.notFound().build();
            }

            System.out.println("找到报修记录: " + repair.getTitle() + "，状态: " + repair.getStatus());

            // 删除报修记录
            boolean deleted = repairService.deleteRepair(repairId);
            if (deleted) {
                System.out.println("报修记录删除成功，ID: " + repairId);
                return ResponseEntity.ok(Map.of(
                        "success", true,
                        "message", "报修记录删除成功",
                        "repairId", repairId
                ));
            } else {
                System.out.println("报修记录删除失败，ID: " + repairId);
                return ResponseEntity.badRequest().body("删除报修记录失败");
            }
        } catch (Exception e) {
            System.out.println("删除报修记录时发生错误:");
            e.printStackTrace();
            return ResponseEntity.status(500).body("删除报修记录失败: " + e.getMessage());
        }
    }

    // 获取报修统计信息（管理员仪表盘）
    @GetMapping("/admin/stats")
    public ResponseEntity<Map<String, Long>> getRepairStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("pending", Long.valueOf(repairService.getRepairsByStatus(RepairStatus.PENDING).size()));
        stats.put("approved", Long.valueOf(repairService.getRepairsByStatus(RepairStatus.APPROVED).size()));
        stats.put("inProgress", Long.valueOf(repairService.getRepairsByStatus(RepairStatus.IN_PROGRESS).size()));
        stats.put("completed", Long.valueOf(repairService.getRepairsByStatus(RepairStatus.COMPLETED).size()));
        stats.put("rejected", Long.valueOf(repairService.getRepairsByStatus(RepairStatus.REJECTED).size()));
        return ResponseEntity.ok(stats);
    }
}