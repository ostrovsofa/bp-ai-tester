package com.bpaitester.server.util;

import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Mono;

public class FilePartUtils {
  public static Mono<byte[]> toBytes(FilePart file) {
    return DataBufferUtils.join(file.content())
        .map((DataBuffer dataBuffer) -> {
          byte[] bytes = new byte[dataBuffer.readableByteCount()];
          dataBuffer.read(bytes);
          DataBufferUtils.release(dataBuffer);
          return bytes;
        });
  }
}