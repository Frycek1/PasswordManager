package com.github.frycek1.model;

public record Secret(int id, String service, String username, String encryptedPassword, String iv) {}