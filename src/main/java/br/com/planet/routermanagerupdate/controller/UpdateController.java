package br.com.planet.routermanagerupdate.controller;


import br.com.planet.routermanagerupdate.dto.ClientCheckInRequest;
import br.com.planet.routermanagerupdate.dto.ClientInfoResponse;
import br.com.planet.routermanagerupdate.dto.VersionResponse;
import br.com.planet.routermanagerupdate.service.ClientCheckInService;
import br.com.planet.routermanagerupdate.service.VersionService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.sql.SQLException;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class UpdateController {

    private final VersionService service;
    private final ClientCheckInService clientCheckInService;

    @GetMapping("/app/version")
    public VersionResponse getVersion() throws Exception {
        return service.getVersionInfo();
    }

    @GetMapping("/app/download/latest")
    public ResponseEntity<FileSystemResource> getLastestVersion() throws Exception {
        File file = service.getLatestJarFile();

        FileSystemResource resource = new FileSystemResource(file);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + file.getName() + "\"")
                .body(resource);
    }

    @GetMapping("/app/download/package")
    public ResponseEntity<FileSystemResource> getSystemPackage() throws Exception {
        File file = service.getSystemPackage();

        FileSystemResource resource = new FileSystemResource(file);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + file.getName() + "\"")
                .header(HttpHeaders.CONTENT_TYPE, "application/zip")
                .body(resource);
    }

    @GetMapping("/app/download/installer")
    public ResponseEntity<FileSystemResource> getSystemInstaller() throws Exception {
        File file = service.getSystemInstaller();

        FileSystemResource resource = new FileSystemResource(file);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + file.getName() + "\"")
                .header(HttpHeaders.CONTENT_TYPE, "application/exe")
                .body(resource);
    }

    @PostMapping("/app/clients/checkin")
    public ClientInfoResponse registerClientCheckIn(@RequestBody ClientCheckInRequest request) throws SQLException {
        //IA: check-in registra notebooks que conseguiram falar com o servidor de update, sem depender de servico externo.
        return clientCheckInService.register(request);
    }

    @GetMapping("/app/clients")
    public List<ClientInfoResponse> listClients() throws SQLException {
        return clientCheckInService.list();
    }
}
