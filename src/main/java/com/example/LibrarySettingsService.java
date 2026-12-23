package com.example;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class LibrarySettingsService {

    private final LibrarySettingsRepository settingsRepository;

    public LibrarySettingsService(LibrarySettingsRepository settingsRepository) {
        this.settingsRepository = settingsRepository;
    }

    public List<LibrarySettings> getAllSettings() {
        return settingsRepository.findAll();
    }

    public LibrarySettings getSettingsById(Long id) {
        return settingsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Settings not found"));
    }

    public LibrarySettings saveSettings(LibrarySettings settings) {
        return settingsRepository.save(settings);
    }

    public void deleteSettings(Long id) {
        settingsRepository.deleteById(id);
    }
}