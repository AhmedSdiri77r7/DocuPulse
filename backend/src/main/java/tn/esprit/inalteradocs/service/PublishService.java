package tn.esprit.inalteradocs.service;

import tn.esprit.inalteradocs.dto.PublishResponseDto;

public interface PublishService {
    PublishResponseDto publish(Long intakeId);
}