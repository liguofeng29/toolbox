package com.example.toolbox.regextester.application;

import com.example.toolbox.regextester.domain.RegexInput;
import com.example.toolbox.regextester.domain.RegexTestResult;
import com.example.toolbox.regextester.domain.RegexTester;
import org.springframework.stereotype.Service;

/**
 * 正規表現の一致を調べるユースケース。
 *
 * <p>入力をログに出さない（doc/features/regex-tester/spec.md）。
 */
@Service
public class RegexTesterService {

  private final RegexTester tester;

  public RegexTesterService(RegexTester tester) {
    this.tester = tester;
  }

  public RegexTestResult test(RegexInput input) {
    return input
        .problem()
        .<RegexTestResult>map(RegexTestResult.Rejected::new)
        .orElseGet(() -> tester.test(input));
  }
}
