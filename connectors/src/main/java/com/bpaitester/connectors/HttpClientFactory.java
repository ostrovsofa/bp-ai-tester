package com.bpaitester.connectors;

import reactor.netty.http.client.HttpClient;

public class HttpClientFactory {

  public static HttpClient defaultClient() {
    return HttpClient.create().compress(true);
  }

  // TODO: клиент с GOST/TLS настройками через внешние средства/сертификаты
}