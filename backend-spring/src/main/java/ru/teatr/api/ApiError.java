package ru.teatr.api;

public class ApiError {
    private final String detail;
    private final String hint;

    public ApiError(String detail) {
        this(detail, null);
    }

    public ApiError(String detail, String hint) {
        this.detail = detail;
        this.hint = hint;
    }

    public String getDetail() {
        return detail;
    }

    public String getHint() {
        return hint;
    }
}

