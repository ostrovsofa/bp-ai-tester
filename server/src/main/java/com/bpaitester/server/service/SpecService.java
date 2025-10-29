package com.bpaitester.server.service;

import com.bpaitester.server.model.ProcessAnalysis;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.ParseOptions;
import io.swagger.v3.parser.core.models.SwaggerParseResult;
import org.flowable.bpmn.converter.BpmnXMLConverter;
import org.flowable.bpmn.model.BpmnModel;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamReader;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class SpecService {

  public Mono<ProcessAnalysis> parseOpenApi(InputStream is) {
    return Mono.fromCallable(() -> {
      String content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
      OpenAPIV3Parser parser = new OpenAPIV3Parser();
      ParseOptions options = new ParseOptions();
      options.setResolve(true);
      SwaggerParseResult result = parser.readContents(content, null, options);
      List<String> warnings = new ArrayList<>(result.getMessages() == null ? List.of() : result.getMessages());

      OpenAPI openAPI = result.getOpenAPI();
      if (openAPI == null) {
        return new ProcessAnalysis("openapi", "Unparsed", warnings, List.of());
      }
      String title = openAPI.getInfo() != null ? openAPI.getInfo().getTitle() : "OpenAPI";
      Paths paths = openAPI.getPaths();
      List<String> endpoints = new ArrayList<>();
      if (paths != null) {
        paths.keySet().forEach(endpoints::add);
      }
      return new ProcessAnalysis("openapi", title, warnings, endpoints);
    });
  }

  public Mono<ProcessAnalysis> parseBpmn(InputStream is) {
    return Mono.fromCallable(() -> {
      XMLInputFactory xif = XMLInputFactory.newInstance();
      XMLStreamReader xtr = xif.createXMLStreamReader(is);
      BpmnXMLConverter converter = new BpmnXMLConverter();
      BpmnModel model = converter.convertToBpmnModel(xtr);
      String name = model.getMainProcess() != null ? model.getMainProcess().getName() : "BPMN";
      List<String> tasks = model.getProcesses().stream()
          .flatMap(p -> p.getFlowElements().stream())
          .filter(fe -> fe.getClass().getSimpleName().endsWith("Task"))
          .map(fe -> fe.getName() != null ? fe.getName() : fe.getId())
          .toList();
      return new ProcessAnalysis("bpmn", name, List.of(), tasks);
    });
  }
}