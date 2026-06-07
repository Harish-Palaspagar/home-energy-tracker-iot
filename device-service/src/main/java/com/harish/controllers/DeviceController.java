package com.harish.controllers;

import com.harish.dtos.ApiResponse;
import com.harish.dtos.DeviceDto;
import com.harish.services.DeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("devices")
public class DeviceController {

    private final DeviceService deviceService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DeviceDto>> getDevice(@PathVariable Long id) {
        DeviceDto device = deviceService.getDeviceById(id);
        return new ResponseEntity<>(new ApiResponse<>("Device retrieved successfully", device), HttpStatus.OK);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<DeviceDto>>> getDevicesByUser(@PathVariable Long userId) {
        List<DeviceDto> devices = deviceService.getDevicesByUserId(userId);
        return new ResponseEntity<>(new ApiResponse<>("Devices retrieved successfully", devices), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DeviceDto>> createDevice(@RequestBody DeviceDto deviceDto) {
        DeviceDto device = deviceService.createDevice(deviceDto);
        return new ResponseEntity<>(new ApiResponse<>("Device created successfully", device), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DeviceDto>> updateDevice(@PathVariable Long id, @RequestBody DeviceDto deviceDto) {
        DeviceDto device = deviceService.updateDevice(id, deviceDto);
        return new ResponseEntity<>(new ApiResponse<>("Device updated successfully", device), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDevice(@PathVariable Long id) {
        deviceService.deleteDevice(id);
        return new ResponseEntity<>(new ApiResponse<>("Device deleted successfully", null), HttpStatus.OK);
    }

}
