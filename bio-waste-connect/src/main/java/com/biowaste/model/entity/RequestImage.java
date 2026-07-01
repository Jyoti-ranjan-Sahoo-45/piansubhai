package com.biowaste.model.entity;

import com.biowaste.model.enums.ImageType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "request_images")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RequestImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", nullable = false)
    private PickupRequest pickupRequest;

    @Column(nullable = false)
    private String imagePath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ImageType type;
}
