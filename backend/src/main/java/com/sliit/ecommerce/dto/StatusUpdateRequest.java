package com.sliit.ecommerce.dto;

import jakarta.validation.constraints.NotNull;

public class StatusUpdateRequest {
    @NotNull private Boolean enabled;

    public StatusUpdateRequest() {}

    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
}
