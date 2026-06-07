package com.harish.alert_service.repositories;

import com.harish.alert_service.entities.Alert;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertRepository extends JpaRepository<Alert, Long> {

}