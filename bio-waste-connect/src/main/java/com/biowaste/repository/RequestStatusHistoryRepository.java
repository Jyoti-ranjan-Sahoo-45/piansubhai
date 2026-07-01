package com.biowaste.repository;

import com.biowaste.model.entity.RequestStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RequestStatusHistoryRepository extends JpaRepository<RequestStatusHistory, Long> {
    List<RequestStatusHistory> findByPickupRequestIdOrderByCreatedAtAsc(Long requestId);
}
