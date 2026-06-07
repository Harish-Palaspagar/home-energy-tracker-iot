package com.harish.services;

import com.harish.dtos.DeviceDto;
import com.harish.entities.Device;
import com.harish.exceptions.DeviceNotFoundException;
import com.harish.exceptions.InvalidDeviceRequestException;
import com.harish.repositories.DeviceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository deviceRepository;

    public DeviceDto getDeviceById(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new DeviceNotFoundException(id));
        return mapToDto(device);
    }

    public List<DeviceDto> getDevicesByUserId(Long userId) {
        return deviceRepository.findAllByUserId(userId)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    public DeviceDto createDevice(DeviceDto deviceDto) {
        validateDevice(deviceDto);
        Device device = Device.builder()
                .name(deviceDto.getName())
                .type(deviceDto.getType())
                .location(deviceDto.getLocation())
                .userId(deviceDto.getUserId())
                .build();
        final Device savedDevice = deviceRepository.save(device);
        return mapToDto(savedDevice);
    }

    private DeviceDto mapToDto(Device device) {
        return DeviceDto.builder()
                .id(device.getId())
                .name(device.getName())
                .type(device.getType())
                .location(device.getLocation())
                .userId(device.getUserId())
                .build();
    }

    public DeviceDto updateDevice(Long id, DeviceDto deviceDto) {
        validateDevice(deviceDto);
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new DeviceNotFoundException(id));
        device.setName(deviceDto.getName());
        device.setType(deviceDto.getType());
        device.setLocation(deviceDto.getLocation());
        device.setUserId(deviceDto.getUserId());
        final Device updatedDevice = deviceRepository.save(device);
        return mapToDto(updatedDevice);
    }

    public void deleteDevice(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new DeviceNotFoundException(id));
        deviceRepository.delete(device);
    }

    private void validateDevice(DeviceDto deviceDto) {
        if (deviceDto == null) {
            throw new InvalidDeviceRequestException("Device request body is required");
        }
        if (isBlank(deviceDto.getName())) {
            throw new InvalidDeviceRequestException("Device name is required");
        }
        if (deviceDto.getType() == null) {
            throw new InvalidDeviceRequestException("Device type is required");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

}
