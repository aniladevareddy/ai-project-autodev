package com.autodev.model;

public record BuildResult(
        String jobName,
        String buildNumber,
        String status,      // SUCCESS or FAILURE
        String failureType, // COMPILE, TEST, OOM — null if success
        String log
) {}