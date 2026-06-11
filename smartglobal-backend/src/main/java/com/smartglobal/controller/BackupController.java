package com.smartglobal.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
public class BackupController {

    @GetMapping("/admin/backup")
    public String ejecutarBackup() {
        try {
            String batPath = "C:\\smartglobal-backup\\backup.bat";

            Process proceso = Runtime.getRuntime().exec(batPath);
            proceso.waitFor();

            return "Backup ejecutado correctamente se guardo en la siguiente ruta: C:\\Users\\Usuario\\Documents";
        } catch (IOException | InterruptedException e) {
            return "Error al ejecutar backup: " + e.getMessage();
        }
    }
}
