package org.agc.pong.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "pong")
public class PongProperties {

    private String appVersion = "1.0.0";
    private Auth auth = new Auth();

    public String getAppVersion() {
        return appVersion;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }

    public Auth getAuth() {
        return auth;
    }

    public void setAuth(Auth auth) {
        this.auth = auth;
    }

    public static class Auth {

        private boolean requireToken = true;
        private String token = "";
        private String secretFilePath = "/etc/pong/secret/secret-note.txt";

        public boolean isRequireToken() {
            return requireToken;
        }

        public void setRequireToken(boolean requireToken) {
            this.requireToken = requireToken;
        }

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }

        public String getSecretFilePath() {
            return secretFilePath;
        }

        public void setSecretFilePath(String secretFilePath) {
            this.secretFilePath = secretFilePath;
        }
    }
}
