package com.bpaitester.server.model;

public record TaskMapping(
    String task,
    String endpoint,
    double score
) {}
