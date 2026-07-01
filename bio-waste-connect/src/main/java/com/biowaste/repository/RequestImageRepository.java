package com.biowaste.repository;

import com.biowaste.model.entity.RequestImage;
import com.biowaste.model.enums.ImageType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RequestImageRepository extends JpaRepository<RequestImage, Long> {
    List<RequestImage> findByPickupRequestId(Long requestId);
    List<RequestImage> findByPickupRequestIdAndType(Long requestId, ImageType type);
}
