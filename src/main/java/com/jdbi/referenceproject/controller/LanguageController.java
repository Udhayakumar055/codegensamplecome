package com.jdbi.referenceproject.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.jdbi.referenceproject.entity.Language;
import com.jdbi.referenceproject.service.LanguageService;

import java.util.List;

@RestController
@RequestMapping("/languages")
public class LanguageController {

    @Autowired
    private LanguageService languageService;

    @GetMapping("/{id}")
    public Language getLanguage(@PathVariable Long id) {
        return languageService.getLanguage(id);
    }

    @GetMapping
    public List<Language> getAllLanguages() {
        return languageService.getAllLanguages();
    }

    @PostMapping
    public Long createLanguage(@RequestBody Language language) {
        return languageService.createLanguage(language);
    }

    @PutMapping("/{id}")
    public void updateLanguage(@PathVariable Long id, @RequestBody Language language) {
        language.setLanguageId(id);
        languageService.updateLanguage(language);
    }

    @DeleteMapping("/{id}")
    public void deleteLanguage(@PathVariable Long id) {
        languageService.deleteLanguage(id);
    }
}

