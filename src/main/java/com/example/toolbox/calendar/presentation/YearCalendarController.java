package com.example.toolbox.calendar.presentation;

import com.example.toolbox.calendar.application.YearCalendarService;
import com.example.toolbox.calendar.domain.CalendarYear;
import com.example.toolbox.calendar.domain.YearCalendar;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** 年間カレンダー画面。 */
@Controller
public class YearCalendarController {

  static final String OUT_OF_RANGE_MESSAGE =
      "%d〜%d年の範囲で指定してください".formatted(CalendarYear.MIN, CalendarYear.MAX);

  private static final DateTimeFormatter TODAY_LABEL =
      DateTimeFormatter.ofPattern("yyyy年M月d日（E）", Locale.JAPANESE);

  private final YearCalendarService service;

  public YearCalendarController(YearCalendarService service) {
    this.service = service;
  }

  /** {@code year} が不正なときはエラーにせず、今年を表示してメッセージを出す。 */
  @GetMapping("/tools/year-calendar")
  public String show(@RequestParam(name = "year", required = false) String year, Model model) {
    CalendarYear currentYear = service.currentYear();
    Optional<CalendarYear> requestedYear = CalendarYear.parse(year);
    if (StringUtils.hasText(year) && requestedYear.isEmpty()) {
      model.addAttribute("message", OUT_OF_RANGE_MESSAGE);
    }

    CalendarYear shownYear = requestedYear.orElse(currentYear);
    YearCalendar calendar = service.calendarOf(shownYear);
    model.addAttribute("calendar", calendar);
    model.addAttribute("showingCurrentYear", shownYear.equals(currentYear));
    model.addAttribute("todayLabel", service.today().format(TODAY_LABEL));
    model.addAttribute("minYear", CalendarYear.MIN);
    model.addAttribute("maxYear", CalendarYear.MAX);
    model.addAttribute(
        "holidayItems", calendar.holidays().asList().stream().map(HolidayListItem::from).toList());
    return "tools/year-calendar";
  }
}
