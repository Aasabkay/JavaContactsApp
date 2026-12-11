package org.example.client;

public record ProblemResponse(String code, String detail, String[] errors) {
}
