package org.example.securecloudstoragephase1.controller;

import org.example.securecloudstoragephase1.utils.PlayfairCipher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Controller;

import java.io.File;
import java.io.IOException;

@Controller
@RequestMapping("/photo")
public class PhotoController {

    @Value("${upload.dir}")
    private String uploadDir;

    private final String adminKey = "SECUREADMINKEY"; // Phase-1

    @PostMapping("/upload")
    @ResponseBody
    public String uploadPhoto(@RequestParam("file") MultipartFile file,
                              @RequestParam("userId") int userId) throws IOException {

        // TODO: Check in DB: user already has <=10 photos

        // Encrypt file name using Playfair Cipher
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty())
            return "Invalid file name";

        String encryptedFilename = PlayfairCipher.encrypt(originalFilename, adminKey);

        // Create folder if not exists
        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();

        // Save file
        File dest = new File(uploadDir + "/" + encryptedFilename);
        file.transferTo(dest);

        // TODO: Save encrypted file path to DB (photo table)
        return "Photo uploaded successfully: " + encryptedFilename;
    }
}
