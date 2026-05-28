package com.creative.backend.service;

public interface ConfigService {

    String getValue(String key, String defaultValue);

    boolean getBoolean(String key, boolean defaultValue);
}
