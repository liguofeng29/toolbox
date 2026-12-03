package com.example.toolbox.regextester.domain;

import java.util.function.LongSupplier;

/**
 * 文章を包み、正規表現の判定が文字を読むたびに期限を確かめる。期限を過ぎたら {@link DeadlineExceededException} を投げる。
 *
 * <p>{@code (a+)+$} のような正規表現は、文章によっては判定がほぼ終わらなくなる。Java の正規表現には時間制限がないため、 判定が必ず文字を読むことを利用して打ち切る。
 */
final class DeadlineCharSequence implements CharSequence {

  private final CharSequence text;
  private final long deadlineNanos;
  private final LongSupplier nanoTime;

  DeadlineCharSequence(CharSequence text, long deadlineNanos, LongSupplier nanoTime) {
    this.text = text;
    this.deadlineNanos = deadlineNanos;
    this.nanoTime = nanoTime;
  }

  @Override
  public char charAt(int index) {
    if (nanoTime.getAsLong() > deadlineNanos) {
      throw new DeadlineExceededException();
    }
    return text.charAt(index);
  }

  @Override
  public int length() {
    return text.length();
  }

  @Override
  public CharSequence subSequence(int start, int end) {
    return new DeadlineCharSequence(text.subSequence(start, end), deadlineNanos, nanoTime);
  }

  @Override
  public String toString() {
    return text.toString();
  }

  /** 判定が期限を過ぎた。 */
  static final class DeadlineExceededException extends RuntimeException {
    DeadlineExceededException() {
      super("regex evaluation took too long", null, false, false);
    }
  }
}
