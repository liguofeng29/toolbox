package com.example.toolbox.portal.presentation;

import com.example.toolbox.portal.domain.ComponentKind;
import com.example.toolbox.portal.domain.ThirdPartyComponents;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** サードパーティのライセンスの画面（doc/features/portal/spec.md v1.3）。 */
@Controller
public class LicensesController {

  private final ThirdPartyComponents components;

  public LicensesController(ThirdPartyComponents components) {
    this.components = components;
  }

  @GetMapping("/licenses")
  public String licenses(Model model) {
    model.addAttribute("kinds", ComponentKind.values());
    model.addAttribute("components", components);
    return "licenses";
  }
}
