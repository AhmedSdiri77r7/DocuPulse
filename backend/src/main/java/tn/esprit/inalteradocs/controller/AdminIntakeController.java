package tn.esprit.inalteradocs.controller;

import tn.esprit.inalteradocs.dto.*;
import tn.esprit.inalteradocs.service.IntakeService;
import tn.esprit.inalteradocs.service.PublishService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/intake")
public class AdminIntakeController {

    private final IntakeService intakeService;
    private final PublishService publishService;

    public AdminIntakeController(IntakeService intakeService, PublishService publishService) {
        this.intakeService = intakeService;
        this.publishService = publishService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UploadResponseDto upload(@RequestPart("file") MultipartFile file) {
        return intakeService.upload(file);
    }

    @GetMapping("/{id}")
    public IntakeDetailDto getById(@PathVariable Long id) {
        return intakeService.getById(id);
    }

    @PatchMapping("/{id}")
    public IntakeDetailDto patch(@PathVariable Long id, @Valid @RequestBody UpdateIntakeRequestDto request) {
        return intakeService.patch(id, request);
    }

    @PostMapping("/{id}/regenerate-title")
    public RegenerateFieldResponseDto regenerateTitle(@PathVariable Long id) {
        return intakeService.regenerateTitle(id);
    }

    @PostMapping("/{id}/regenerate-body")
    public RegenerateFieldResponseDto regenerateBody(@PathVariable Long id) {
        return intakeService.regenerateBody(id);
    }

    @PostMapping("/{id}/regenerate-summary")
    public RegenerateFieldResponseDto regenerateSummary(@PathVariable Long id) {
        return intakeService.regenerateSummary(id);
    }

    @PostMapping("/{id}/publish")
    public PublishResponseDto publish(@PathVariable Long id) {
        return publishService.publish(id);
    }
}