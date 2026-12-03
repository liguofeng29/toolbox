package com.example.toolbox.calendar.domain;

import java.time.LocalDate;
import java.util.Objects;

/** 休日（祝日・国民の休日・振替休日）。 */
public record Holiday(LocalDate date, String name) {

  public Holiday {
    Objects.requireNonNull(date, "date");
    Objects.requireNonNull(name, "name");
  }
}
