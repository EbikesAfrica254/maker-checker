package com.ebikes.makerchecker.listeners;

public interface IncomingEventHandler {

  void handle(byte[] payload);

  boolean matches(String routingKey);
}
