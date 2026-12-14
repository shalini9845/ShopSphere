package com.shopsphere.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdminUserStatusRequest {

    @NotNull(message = "Active status is required")
    private Boolean active;
}
