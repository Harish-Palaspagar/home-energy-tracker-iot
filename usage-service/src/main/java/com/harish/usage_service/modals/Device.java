package com.harish.usage_service.modals;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Device {

    Long id;
    String name;
    String type;
    String location;
    Long userId;
    Double energyConsumed;

}