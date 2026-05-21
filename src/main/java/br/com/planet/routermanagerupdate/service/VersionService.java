package br.com.planet.routermanagerupdate.service;

import br.com.planet.routermanagerupdate.dto.VersionResponse;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;

@Service
public class VersionService {

    private static final String VERSION_FILE = "version.json";
    private static final String PACKAGE_FILE = "routermanager.zip";
    private static final String INSTALLER_FILE = "routermanager-install.exe";
    private final ObjectMapper objectMapper = new ObjectMapper();

    public VersionResponse getVersionInfo() throws IOException {

        File file = new File(System.getProperty("user.dir"), VERSION_FILE);

        if (!file.exists()) {
            throw new RuntimeException("version.json não encontrado");
        }

        return objectMapper.readValue(file, VersionResponse.class);
    }

    public File getLatestJarFile() throws IOException {

        VersionResponse version = getVersionInfo();

        File jarFile = new File(
                System.getProperty("user.dir"),
                version.getFileName()
        );

        if (!jarFile.exists()) {
            throw new RuntimeException("Arquivo da versão não encontrado: "
                    + version.getFileName());
        }

        return jarFile;
    }

    public File getSystemPackage() throws IOException {


        File systemZip = new File(
                System.getProperty("user.dir"),
                PACKAGE_FILE
        );

        if (!systemZip.exists()) {
            throw new RuntimeException("Pacote do sistema não encontrado");
        }

        return systemZip;
    }
    public File getSystemInstaller() throws IOException {


        File systemExe = new File(
                System.getProperty("user.dir"),
            INSTALLER_FILE
        );

        if (!systemExe.exists()) {
            throw new RuntimeException("Instalador do sistema não encontrado");
        }

        return systemExe;
    }

}
