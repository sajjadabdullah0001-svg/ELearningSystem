package com.smartlearn.service.impl;

import com.smartlearn.service.BackupService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BackupServiceImpl implements BackupService {

    @Override
    public String createBackup() {
        try {
            Path source = Paths.get(System.getProperty("user.home"), ".smartlearn", "smartlearn.db");
            Path backupDir = Paths.get(System.getProperty("user.home"), ".smartlearn", "backup");
            Files.createDirectories(backupDir);
            String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
            Path target = backupDir.resolve("smartlearn-" + ts + ".db");
            Files.copy(source, target);
            return target.toAbsolutePath().toString();
        } catch (Exception ex) {
            throw new RuntimeException("Backup failed", ex);
        }
    }
}
