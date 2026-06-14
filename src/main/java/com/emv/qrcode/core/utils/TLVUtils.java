/*
 * Copyright 2019 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.emv.qrcode.core.utils;

import org.apache.commons.lang3.StringUtils;

import com.emv.qrcode.core.model.TLV;
import com.emv.qrcode.core.model.mpm.TagLengthString;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Utility class for parsing and generating Tag-Length-Value (TLV) encoded
 * strings used in Merchant Presented Mode (MPM) QR codes.
 *
 * MPM Format: TTLLVVVV...
 * - TT: 2-digit tag identifier (00-99)
 * - LL: 2-digit value length (00-99)
 * - VV: the actual value, with LL characters
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TLVUtils {

  public static final Integer ID_WORD_COUNT = 2;

  public static final Integer VALUE_LENGTH_WORD_COUNT = 2;

  public static final Integer HEADER_LENGTH = ID_WORD_COUNT + VALUE_LENGTH_WORD_COUNT;

  public static final Integer MAX_VALUE_LENGTH = 99;

  public static final String TAG_REGEX = "\\d{2}";

  public static final String LENGTH_REGEX = "\\d{2}";

  @Getter
  @AllArgsConstructor
  public static class TLVItem {
    private final String tag;
    private final Integer length;
    private final String value;
  }

  public static final String valueOfTag(final String source) {
    return valueOfTag(source, 0);
  }

  public static final String valueOfTag(final String source, final Integer from) {
    validateSourceNotNull(source);
    validateFromIndexNonNegative(from);
    validateEnoughForTag(source, from);
    final Integer start = from;
    final Integer end = start + ID_WORD_COUNT;
    return source.substring(start, end);
  }

  public static final Integer valueOfLength(final String source) {
    return valueOfLength(source, 0);
  }

  public static final Integer valueOfLength(final String source, final Integer from) {
    validateSourceNotNull(source);
    validateFromIndexNonNegative(from);
    validateEnoughForLength(source, from);
    final Integer start = from + ID_WORD_COUNT;
    final Integer end = start + VALUE_LENGTH_WORD_COUNT;
    final String lengthStr = source.substring(start, end);
    if (!lengthStr.matches(LENGTH_REGEX)) {
      throw new IllegalArgumentException("Length field must be 2 digits: " + lengthStr);
    }
    return Integer.valueOf(lengthStr);
  }

  public static final String valueOf(final String source) {
    return valueOf(source, 0);
  }

  public static final String valueOf(final String source, final Integer from) {
    validateSourceNotNull(source);
    validateFromIndexNonNegative(from);
    final Integer length = valueOfLength(source, from);
    validateEnoughForValue(source, from, length);
    final Integer start = from + HEADER_LENGTH;
    final Integer end = start + length;
    return source.substring(start, end);
  }

  public static final String chunk(final String source, final Integer from) {
    validateSourceNotNull(source);
    validateFromIndexNonNegative(from);
    final Integer length = valueOfLength(source, from);
    validateEnoughForValue(source, from, length);
    final Integer start = from + HEADER_LENGTH;
    final Integer end = start + length;
    return source.substring(from, end);
  }

  public static final String encode(final String tag, final String value) {
    validateTag(tag);
    validateValue(value);
    if (StringUtils.isEmpty(value)) {
      return StringUtils.EMPTY;
    }
    return String.format("%s%02d%s", tag, value.length(), value);
  }

  public static final String encode(final TLV<String, String> tlv) {
    if (tlv == null) {
      throw new IllegalArgumentException("TLV must not be null");
    }
    return encode(tlv.getTag(), tlv.getValue());
  }

  public static final TLVItem decode(final String source) {
    return decode(source, 0);
  }

  public static final TLVItem decode(final String source, final Integer from) {
    validateSourceNotNull(source);
    validateFromIndexNonNegative(from);
    final String tag = valueOfTag(source, from);
    if (!tag.matches(TAG_REGEX)) {
      throw new IllegalArgumentException("Tag field must be 2 digits: " + tag);
    }
    final Integer length = valueOfLength(source, from);
    final String value = valueOf(source, from);
    return new TLVItem(tag, length, value);
  }

  public static final TagLengthString decodeAsTagLengthString(final String source) {
    return decodeAsTagLengthString(source, 0);
  }

  public static final TagLengthString decodeAsTagLengthString(final String source, final Integer from) {
    final TLVItem item = decode(source, from);
    return new TagLengthString(item.getTag(), item.getValue());
  }

  public static final Integer nextPosition(final String source, final Integer from) {
    validateSourceNotNull(source);
    validateFromIndexNonNegative(from);
    final Integer length = valueOfLength(source, from);
    return from + HEADER_LENGTH + length;
  }

  public static final boolean isValidTag(final String tag) {
    return tag != null && tag.matches(TAG_REGEX);
  }

  public static final boolean isValidValue(final String value) {
    return value != null && value.length() <= MAX_VALUE_LENGTH;
  }

  public static final boolean isValidTLV(final String source) {
    if (source == null) {
      return false;
    }
    if (source.length() < HEADER_LENGTH) {
      return false;
    }
    final String tag = source.substring(0, ID_WORD_COUNT);
    if (!tag.matches(TAG_REGEX)) {
      return false;
    }
    final String lengthStr = source.substring(ID_WORD_COUNT, HEADER_LENGTH);
    if (!lengthStr.matches(LENGTH_REGEX)) {
      return false;
    }
    final int length = Integer.parseInt(lengthStr);
    return source.length() == HEADER_LENGTH + length;
  }

  private static void validateSourceNotNull(final String source) {
    if (source == null) {
      throw new IllegalArgumentException("Source must not be null");
    }
  }

  private static void validateFromIndexNonNegative(final Integer from) {
    if (from == null || from < 0) {
      throw new IllegalArgumentException("From index must be non-negative");
    }
  }

  private static void validateEnoughForTag(final String source, final Integer from) {
    if (from + ID_WORD_COUNT > source.length()) {
      throw new IllegalArgumentException(
          "Source too short for tag: need " + ID_WORD_COUNT + " chars starting at " + from);
    }
  }

  private static void validateEnoughForLength(final String source, final Integer from) {
    if (from + HEADER_LENGTH > source.length()) {
      throw new IllegalArgumentException(
          "Source too short for length: need " + HEADER_LENGTH + " chars starting at " + from);
    }
  }

  private static void validateEnoughForValue(final String source, final Integer from, final Integer length) {
    final int required = from + HEADER_LENGTH + length;
    if (required > source.length()) {
      throw new IllegalArgumentException(
          "Source too short for value: declared length " + length + " requires " + required + " chars");
    }
  }

  private static void validateTag(final String tag) {
    if (!isValidTag(tag)) {
      throw new IllegalArgumentException("Tag must be 2 digits (00-99), got: " + tag);
    }
  }

  private static void validateValue(final String value) {
    if (value == null) {
      return;
    }
    if (value.length() > MAX_VALUE_LENGTH) {
      throw new IllegalArgumentException(
          "Value length must not exceed " + MAX_VALUE_LENGTH + ", got: " + value.length());
    }
  }

}
