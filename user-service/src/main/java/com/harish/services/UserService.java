package com.harish.services;

import com.harish.dtos.UserDto;
import com.harish.entities.User;
import com.harish.exceptions.DuplicateResourceException;
import com.harish.exceptions.InvalidUserRequestException;
import com.harish.exceptions.UserNotFoundException;
import com.harish.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserDto createUser(UserDto input) {
        validateUser(input);
        if (userRepository.existsByEmail(input.getEmail())) {
            throw new DuplicateResourceException("User already exists with email: " + input.getEmail());
        }
        final User createdUser = User
                .builder()
                .name(input.getName())
                .email(input.getEmail())
                .surname(input.getSurname())
                .address(input.getAddress())
                .alerting(input.isAlerting())
                .energyAlertingThreshold(input.getEnergyAlertingThreshold())
                .build();
        User savedUser = userRepository.save(createdUser);
        return toDto(savedUser);
    }

    public UserDto getUserById(Long id) {
        return userRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    public UserDto updateUser(Long id, UserDto input) {
        validateUser(input);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        if (userRepository.existsByEmailAndIdNot(input.getEmail(), id)) {
            throw new DuplicateResourceException("User already exists with email: " + input.getEmail());
        }
        user.setName(input.getName());
        user.setEmail(input.getEmail());
        user.setSurname(input.getSurname());
        user.setAddress(input.getAddress());
        user.setAlerting(input.isAlerting());
        user.setEnergyAlertingThreshold(input.getEnergyAlertingThreshold());
        return toDto(userRepository.save(user));
    }

    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        userRepository.delete(user);
    }

    private void validateUser(UserDto input) {
        if (input == null) {
            throw new InvalidUserRequestException("User request body is required");
        }
        if (isBlank(input.getName())) {
            throw new InvalidUserRequestException("User name is required");
        }
        if (isBlank(input.getSurname())) {
            throw new InvalidUserRequestException("User surname is required");
        }
        if (isBlank(input.getEmail())) {
            throw new InvalidUserRequestException("User email is required");
        }
        if (isBlank(input.getAddress())) {
            throw new InvalidUserRequestException("User address is required");
        }
        if (input.getEnergyAlertingThreshold() < 0) {
            throw new InvalidUserRequestException("Energy alerting threshold must be zero or greater");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private UserDto toDto(User user) {
        return UserDto
                .builder()
                .id(user.getId())
                .name(user.getName())
                .surname(user.getSurname())
                .email(user.getEmail())
                .address(user.getAddress())
                .alerting(user.isAlerting())
                .energyAlertingThreshold(user.getEnergyAlertingThreshold())
                .build();
    }

}
