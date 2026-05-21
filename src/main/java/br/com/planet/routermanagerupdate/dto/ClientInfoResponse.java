package br.com.planet.routermanagerupdate.dto;

public class ClientInfoResponse {

    private String clientId;
    private String hostname;
    private String installedVersion;
    private String lastUpdateStatus;
    private String lastUpdateVersion;
    private String errorMessage;
    private String firstSeenAt;
    private String lastSeenAt;

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getHostname() {
        return hostname;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname;
    }

    public String getInstalledVersion() {
        return installedVersion;
    }

    public void setInstalledVersion(String installedVersion) {
        this.installedVersion = installedVersion;
    }

    public String getLastUpdateStatus() {
        return lastUpdateStatus;
    }

    public void setLastUpdateStatus(String lastUpdateStatus) {
        this.lastUpdateStatus = lastUpdateStatus;
    }

    public String getLastUpdateVersion() {
        return lastUpdateVersion;
    }

    public void setLastUpdateVersion(String lastUpdateVersion) {
        this.lastUpdateVersion = lastUpdateVersion;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getFirstSeenAt() {
        return firstSeenAt;
    }

    public void setFirstSeenAt(String firstSeenAt) {
        this.firstSeenAt = firstSeenAt;
    }

    public String getLastSeenAt() {
        return lastSeenAt;
    }

    public void setLastSeenAt(String lastSeenAt) {
        this.lastSeenAt = lastSeenAt;
    }
}
