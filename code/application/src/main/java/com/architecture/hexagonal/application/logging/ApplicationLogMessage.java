package com.architecture.hexagonal.application.logging;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ApplicationLogMessage {

  public static final String EVENT_PUBLISH_FAILURE_LOG_MESSAGE = "{} failed handling {} ({})";
}
