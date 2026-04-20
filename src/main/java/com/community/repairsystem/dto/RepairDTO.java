package com.community.repairsystem.dto;

import com.community.repairsystem.enums.RepairStatus;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RepairDTO {
    private Long id;
    private String title;
    private String description;
    private String location;
    private RepairStatus status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private UserDTO resident;
    private UserDTO worker;
    private String adminRemark;
    private String workerRemark;

    // 可以从Repair实体转换
    public static RepairDTO fromEntity(com.community.repairsystem.entity.Repair repair) {
        if (repair == null) {
            return null;
        }
        RepairDTO dto = new RepairDTO();
        dto.setId(repair.getId());
        dto.setTitle(repair.getTitle());
        dto.setDescription(repair.getDescription());
        dto.setLocation(repair.getLocation());
        dto.setStatus(repair.getStatus());
        dto.setCreateTime(repair.getCreateTime());
        dto.setUpdateTime(repair.getUpdateTime());
        dto.setResident(UserDTO.fromEntitySafe(repair.getResident()));
        dto.setWorker(UserDTO.fromEntitySafe(repair.getWorker()));
        dto.setAdminRemark(repair.getAdminRemark());
        dto.setWorkerRemark(repair.getWorkerRemark());
        return dto;
    }
}