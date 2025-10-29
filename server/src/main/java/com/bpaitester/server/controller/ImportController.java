package com.bpaitester.server.controller;

import com.bpaitester.server.model.ProcessAnalysis;
import com.bpaitester.server.service.SpecService;
import com.bpaitester.server.util.FilePartUtils;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.io.ByteArrayInputStream;

@RestController
@RequestMapping("/api")
public class ImportController {

  private final SpecService specService;

  public ImportController(SpecService specService) {
    this.specService = specService;
  }

  @GetMapping("/health")
  public Mono<String> health() {
    return Mono.just("OK");
  }

  @PostMapping(value = "/import/openapi", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public Mono<ProcessAnalysis> importOpenApi(@RequestPart("file") FilePart file) {
    return FilePartUtils.toBytes(file)
        .flatMap(bytes -> specService.parseOpenApi(new ByteArrayInputStream(bytes)));
  }

  @PostMapping(value = "/import/bpmn", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public Mono<ProcessAnalysis> importBpmn(@RequestPart("file") FilePart file) {
    return FilePartUtils.toBytes(file)
        .flatMap(bytes -> specService.parseBpmn(new ByteArrayInputStream(bytes)));
  }
}