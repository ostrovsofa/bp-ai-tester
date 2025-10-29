package com.bpaitester.executor;

import reactor.core.publisher.Mono;

import java.util.Map;

public class ExecutorService {

  public Mono<ExecutionResult> runChain(ExecutionPlan plan, Map<String, Object> initialCtx) {
    // TODO: итерация по шагам, HTTP вызовы, контекст, ретраи и валидации
    return Mono.just(new ExecutionResult(true, "Not implemented yet"));
  }

  public record ExecutionPlan() {}
  public record ExecutionResult(boolean ok, String details) {}
}