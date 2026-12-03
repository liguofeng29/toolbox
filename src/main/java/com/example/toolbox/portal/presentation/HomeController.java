package com.example.toolbox.portal.presentation;

import com.example.toolbox.portal.domain.ToolCatalog;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** ホーム画面（ツール一覧）。 */
@Controller
public class HomeController {

  private final ToolCatalog toolCatalog;

  public HomeController(ToolCatalog toolCatalog) {
    this.toolCatalog = toolCatalog;
  }

  @GetMapping("/")
  public String home(Model model) {
    model.addAttribute("toolGroups", toolCatalog.groupedByCategory());
    return "index";
  }
}
