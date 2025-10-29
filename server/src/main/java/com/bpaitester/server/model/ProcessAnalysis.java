package com.bpaitester.server.model;

import java.util.List;

public record ProcessAnalysis(
    String type,                 // "openapi" | "bpmn"
    String title,
    List<String> warnings,
    List<String> endpointsOrTasks // Short summary list for UI
) {}