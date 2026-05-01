package com.management.employee.Controller;

import java.io.File;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class FileUploadController {
    private static final String UPLOAD_DIR = "uploads/";

    @PostMapping("/upload")
    public String uploadFile(@RequestParam("image") MultipartFile file) {
        try {
            File dir = new File(UPLOAD_DIR);
            if (!dir.exists())
                dir.mkdirs();

            String uniqueFileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            File serverFile = new File(dir.getAbsolutePath() + java.io.File.separator + uniqueFileName);
            file.transferTo(serverFile);

            return "uploads/" + uniqueFileName; // trả về path để lưu DB
        } catch (Exception e) {
            e.printStackTrace();
            return "Upload failed";
        }
    }
}
