package com.example.toolbox.jsonformatter.application;

import com.example.toolbox.jsonformatter.domain.FormatResult;
import com.example.toolbox.jsonformatter.domain.FormatStyle;
import com.example.toolbox.jsonformatter.domain.Indent;
import com.example.toolbox.jsonformatter.domain.JsonFormatter;
import com.example.toolbox.jsonformatter.domain.JsonInput;
import org.springframework.stereotype.Service;

/**
 * JSON を整形するユースケース。
 *
 * <p>入力にはトークンやパスワードが含まれることがあるので、ログに出さない（doc/features/json-formatter/spec.md）。
 */
@Service
public class JsonFormatterService {

  private final JsonFormatter formatter;

  public JsonFormatterService(JsonFormatter formatter) {
    this.formatter = formatter;
  }

  public FormatResult format(JsonInput input, FormatStyle style, Indent indent) {
    return input
        .problem()
        .<FormatResult>map(FormatResult.Rejected::new)
        .orElseGet(() -> formatter.format(input.text(), style, indent));
  }
}
