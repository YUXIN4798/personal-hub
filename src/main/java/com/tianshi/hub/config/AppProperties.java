package com.tianshi.hub.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String uploadDir = "./uploads";
    private String frontendDir = "./frontend-static";
    private final Upload upload = new Upload();
    private final Security security = new Security();

    public String getUploadDir() {
        return uploadDir;
    }

    public void setUploadDir(String uploadDir) {
        this.uploadDir = uploadDir;
    }

    public String getFrontendDir() {
        return frontendDir;
    }

    public void setFrontendDir(String frontendDir) {
        this.frontendDir = frontendDir;
    }

    public Upload getUpload() {
        return upload;
    }

    public Security getSecurity() {
        return security;
    }

    public static class Upload {

        private DataSize maxSize = DataSize.ofMegabytes(6);
        private DataSize videoMaxSize = DataSize.ofMegabytes(100);
        private DataSize audioMaxSize = DataSize.ofMegabytes(30);

        public DataSize getMaxSize() {
            return maxSize;
        }

        public void setMaxSize(DataSize maxSize) {
            this.maxSize = maxSize;
        }

        public DataSize getAudioMaxSize() {
            return audioMaxSize;
        }

        public void setAudioMaxSize(DataSize audioMaxSize) {
            this.audioMaxSize = audioMaxSize;
        }

        public DataSize getVideoMaxSize() {
            return videoMaxSize;
        }

        public void setVideoMaxSize(DataSize videoMaxSize) {
            this.videoMaxSize = videoMaxSize;
        }
    }

    public static class Security {

        private java.util.List<String> trustedProxies = java.util.List.of();

        public java.util.List<String> getTrustedProxies() {
            return trustedProxies;
        }

        public void setTrustedProxies(java.util.List<String> trustedProxies) {
            this.trustedProxies = trustedProxies == null ? java.util.List.of() : trustedProxies;
        }
    }
}
