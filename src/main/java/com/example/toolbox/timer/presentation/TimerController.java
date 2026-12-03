package com.example.toolbox.timer.presentation;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** タイマー画面。時間を数える処理はブラウザ（static/js/timer.js）で行うので、サーバーは画面を返すだけ（spec.md 6 章）。 */
@Controller
public class TimerController {

  static final List<Integer> PRESET_MINUTES = List.of(1, 3, 5, 10, 30);
  static final int MAX_MINUTES = 99;
  static final int MAX_SECONDS = 59;
  static final int INITIAL_MINUTES = 3;

  @GetMapping("/tools/timer")
  public String show(Model model) {
    model.addAttribute("presetMinutes", PRESET_MINUTES);
    model.addAttribute("maxMinutes", MAX_MINUTES);
    model.addAttribute("maxSeconds", MAX_SECONDS);
    model.addAttribute("initialMinutes", INITIAL_MINUTES);
    return "tools/timer";
  }
}
