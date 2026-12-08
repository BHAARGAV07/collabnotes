package com.collabnotes.dto;

public record DatabaseHealthResponse(String status, String database, String message) {
}
