package com.example.toolbox.yamljson.application;

import com.example.toolbox.yamljson.domain.ConversionDirection;
import com.example.toolbox.yamljson.domain.ConversionInput;
import com.example.toolbox.yamljson.domain.ConversionResult;
import com.example.toolbox.yamljson.domain.YamlJsonConverter;
import org.springframework.stereotype.Service;

/**
 * YAML と JSON を変換するユースケース。
 *
 * <p>設定ファイルにはパスワードなどが含まれることがあるので、入力をログに出さない（doc/features/yaml-json/spec.md）。
 */
@Service
public class YamlJsonService {

  private final YamlJsonConverter converter;

  public YamlJsonService(YamlJsonConverter converter) {
    this.converter = converter;
  }

  public ConversionResult convert(ConversionInput input, ConversionDirection direction) {
    return input
        .problem()
        .<ConversionResult>map(ConversionResult.Rejected::new)
        .orElseGet(() -> converter.convert(input.text(), direction));
  }
}
