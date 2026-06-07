package com.harish.entities;

import com.harish.modals.DeviceType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "device")
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    private DeviceType type;
    private String location;
    private Long userId;

}
