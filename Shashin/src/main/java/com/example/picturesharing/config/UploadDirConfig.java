package com.example.picturesharing.config;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// kelas config untuk memetakan url static ke folder di proyek 
@Configuration
public class UploadDirConfig implements WebMvcConfigurer {
    private final Path localUploadPath;

    // mengambil value upload dir yang dibuat di filestorage lalu diubah ke path
    // absolut

    public UploadDirConfig(@Value("${app.upload.dir}") String urlLocal) {
        this.localUploadPath = Paths.get(urlLocal).toAbsolutePath().normalize();
    }

    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**").addResourceLocations("file:" + localUploadPath + "/");
    }
}
