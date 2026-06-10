package tn.esprit.inalteradocs.service;

import tn.esprit.inalteradocs.dto.*;
import org.springframework.web.multipart.MultipartFile;

public interface IntakeService {
    UploadResponseDto upload(MultipartFile file);
    IntakeDetailDto getById(Long id);
    IntakeDetailDto patch(Long id, UpdateIntakeRequestDto request);
    RegenerateFieldResponseDto regenerateTitle(Long id);
    RegenerateFieldResponseDto regenerateBody(Long id);
    RegenerateFieldResponseDto regenerateSummary(Long id);
}