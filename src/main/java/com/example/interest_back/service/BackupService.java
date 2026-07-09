package com.example.interest_back.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class BackupService {

    @Value("${spring.datasource.username}")
    private String dbUser;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    // தினமும் ராத்திரி 11:59 PM-க்கு ரன் ஆகும்
    @Scheduled(cron = "0 59 23 * * ?")
    public void backupDatabase() {
        try {
            String backupFolder = "backups/";
            File folder = new File(backupFolder);
            if (!folder.exists()) {
                folder.mkdir();
            }

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = backupFolder + "vatti_db_backup_" + timestamp + ".sql";

            String command = "pg_dump -U " + dbUser + " -d vatti_db -f " + fileName;
            ProcessBuilder processBuilder = new ProcessBuilder("cmd.exe", "/c", command);
            processBuilder.environment().put("PGPASSWORD", dbPassword);

            Process process = processBuilder.start();
            int exitCode = process.waitFor();

            if (exitCode == 0) {
                System.out.println("DB Backup success: " + fileName);
            } else {
                System.out.println("Oops! DB Backup failed.");
            }
        } catch (Exception e) {
            System.out.println("Backup Error: " + e.getMessage());
        }
    }
}