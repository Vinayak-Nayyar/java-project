package com.nexus.desktop.service;

public class ApiException extends RuntimeException {
    private final int statusCode;
    private final String errorBody;

    public ApiException(String message) {
        super(message);
        this.statusCode = 0;
        this.errorBody = null;
    }

    public ApiException(int statusCode, String message, String errorBody) {
        super(message);
        this.statusCode = statusCode;
        this.errorBody = errorBody;
    }

    public ApiException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 0;
        this.errorBody = null;
    }

    public int getStatusCode() { return statusCode; }
    public String getErrorBody() { return errorBody; }

    public boolean isConnectionError() {
        return statusCode == 0;
    }

    public boolean isUnauthorized() {
        return statusCode == 401 || statusCode == 403;
    }
}
