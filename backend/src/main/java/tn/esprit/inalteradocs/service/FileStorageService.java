package tn.esprit.inalteradocs.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String store(MultipartFile file);          // returns storage key/path
    String sha256(MultipartFile file);
}