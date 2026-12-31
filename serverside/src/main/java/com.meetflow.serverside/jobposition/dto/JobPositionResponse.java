package com.meetflow.serverside.jobposition.dto;

import java.time.Instant;

public record JobPositionResponse(Long id,
                                  String title,
                                  String description,
                                  boolean active,
                                  Instant createdAt,
                                  long interviewed,
                                  long rejected,
                                  long selected,
                                  long inProgress) {

}
