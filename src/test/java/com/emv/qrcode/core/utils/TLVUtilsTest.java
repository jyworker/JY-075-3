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

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;

import com.emv.qrcode.core.model.mpm.TagLengthString;

public class TLVUtilsTest {

  @Test
  public void testSuccessValueOfTag() {
    assertThat(TLVUtils.valueOfTag("01070103100"), equalTo("01"));
    assertThat(TLVUtils.valueOfTag("XXXX01070103100", 4), equalTo("01"));
  }

  @Test
  public void testSuccessValueOfTagBoundary() {
    assertThat(TLVUtils.valueOfTag("0011abc"), equalTo("00"));
    assertThat(TLVUtils.valueOfTag("9911abc"), equalTo("99"));
    assertThat(TLVUtils.valueOfTag("AB0102abcde", 2), equalTo("01"));
  }

  @Test
  public void testFailValueOfTagNullSource() {
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.valueOfTag(null));
  }

  @Test
  public void testFailValueOfTagSourceTooShort() {
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.valueOfTag("0"));
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.valueOfTag(StringUtils.EMPTY));
  }

  @Test
  public void testFailValueOfTagNegativeIndex() {
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.valueOfTag("0102ab", -1));
  }

  @Test
  public void testFailValueOfTagIndexOutOfBounds() {
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.valueOfTag("0102ab", 10));
  }

  @Test
  public void testSuccessValueOfLength() {
    assertThat(TLVUtils.valueOfLength("01070103100"), equalTo(7));
    assertThat(TLVUtils.valueOfLength("XXXX01070103100", 4), equalTo(7));
  }

  @Test
  public void testSuccessValueOfLengthBoundary() {
    assertThat(TLVUtils.valueOfLength("0100"), equalTo(0));
    assertThat(TLVUtils.valueOfLength("0199abcdefghijklmnopqrstuvwxyz0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789abcdefghijklmn"), equalTo(99));
  }

  @Test
  public void testFailValueOfLengthNullSource() {
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.valueOfLength(null));
  }

  @Test
  public void testFailValueOfLengthSourceTooShort() {
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.valueOfLength("01"));
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.valueOfLength("0"));
  }

  @Test
  public void testFailValueOfLengthNonNumeric() {
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.valueOfLength("01ABvalue"));
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.valueOfLength("01XXvalue"));
  }

  @Test
  public void testSuccessValueOf() {
    assertThat(TLVUtils.valueOf("01070103100"), equalTo("0103100"));
    assertThat(TLVUtils.valueOf("XXXX01070103100", 4), equalTo("0103100"));
  }

  @Test
  public void testSuccessValueOfEmptyValue() {
    assertThat(TLVUtils.valueOf("0100"), equalTo(StringUtils.EMPTY));
  }

  @Test
  public void testSuccessValueOfSingleChar() {
    assertThat(TLVUtils.valueOf("0101A"), equalTo("A"));
  }

  @Test
  public void testFailValueOfNullSource() {
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.valueOf(null));
  }

  @Test
  public void testFailValueOfValueTooShort() {
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.valueOf("0105AB"));
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.valueOf("0110only5"));
  }

  @Test
  public void testSuccessChunk() {
    assertThat(TLVUtils.chunk("01070103100", 0), equalTo("01070103100"));
    assertThat(TLVUtils.chunk("01070103100020512345", 11), equalTo("020512345"));
  }

  @Test
  public void testSuccessChunkEmptyValue() {
    assertThat(TLVUtils.chunk("0100", 0), equalTo("0100"));
  }

  @Test
  public void testSuccessEncode() {
    assertThat(TLVUtils.encode("01", "12345"), equalTo("010512345"));
    assertThat(TLVUtils.encode("99", "A"), equalTo("9901A"));
  }

  @Test
  public void testSuccessEncodeEmptyValue() {
    assertThat(TLVUtils.encode("01", StringUtils.EMPTY), equalTo(StringUtils.EMPTY));
    assertThat(TLVUtils.encode("01", null), equalTo(StringUtils.EMPTY));
  }

  @Test
  public void testSuccessEncodeZeroPadding() {
    assertThat(TLVUtils.encode("02", "1"), equalTo("02011"));
    assertThat(TLVUtils.encode("03", "12"), equalTo("030212"));
    assertThat(TLVUtils.encode("04", "1234567890"), equalTo("04101234567890"));
  }

  @Test
  public void testSuccessEncodeMaxLength() {
    final String maxValue = StringUtils.repeat('X', 99);
    final String encoded = TLVUtils.encode("01", maxValue);
    assertThat(encoded, equalTo("0199" + maxValue));
  }

  @Test
  public void testSuccessEncodeTLVObject() {
    final TagLengthString tlv = new TagLengthString("05", "hello");
    assertThat(TLVUtils.encode(tlv), equalTo("0505hello"));
  }

  @Test
  public void testFailEncodeNullTag() {
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.encode(null, "value"));
  }

  @Test
  public void testFailEncodeInvalidTag() {
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.encode("1", "value"));
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.encode("123", "value"));
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.encode("AB", "value"));
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.encode("A1", "value"));
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.encode("  ", "value"));
  }

  @Test
  public void testFailEncodeValueTooLong() {
    final String tooLong = StringUtils.repeat('X', 100);
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.encode("01", tooLong));
  }

  @Test
  public void testFailEncodeNullTLV() {
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.encode((TagLengthString) null));
  }

  @Test
  public void testSuccessDecode() {
    final TLVUtils.TLVItem item = TLVUtils.decode("0105hello");
    assertThat(item.getTag(), equalTo("01"));
    assertThat(item.getLength(), equalTo(5));
    assertThat(item.getValue(), equalTo("hello"));
  }

  @Test
  public void testSuccessDecodeWithOffset() {
    final TLVUtils.TLVItem item = TLVUtils.decode("XXXX0203abcYYY", 4);
    assertThat(item.getTag(), equalTo("02"));
    assertThat(item.getLength(), equalTo(3));
    assertThat(item.getValue(), equalTo("abc"));
  }

  @Test
  public void testSuccessDecodeEmptyValue() {
    final TLVUtils.TLVItem item = TLVUtils.decode("0100");
    assertThat(item.getTag(), equalTo("01"));
    assertThat(item.getLength(), equalTo(0));
    assertThat(item.getValue(), equalTo(StringUtils.EMPTY));
  }

  @Test
  public void testSuccessDecodeBoundaryTags() {
    assertThat(TLVUtils.decode("0001X").getTag(), equalTo("00"));
    assertThat(TLVUtils.decode("9901X").getTag(), equalTo("99"));
  }

  @Test
  public void testFailDecodeNullSource() {
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.decode(null));
  }

  @Test
  public void testFailDecodeSourceTooShort() {
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.decode("01"));
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.decode("010"));
  }

  @Test
  public void testFailDecodeInvalidTagFormat() {
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.decode("AB02hi"));
  }

  @Test
  public void testFailDecodeInvalidLengthFormat() {
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.decode("01ABvalue"));
  }

  @Test
  public void testFailDecodeValueTooShort() {
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.decode("0199incomplete"));
  }

  @Test
  public void testFailDecodeNegativeIndex() {
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.decode("0102ab", -1));
  }

  @Test
  public void testSuccessDecodeAsTagLengthString() {
    final TagLengthString tlv = TLVUtils.decodeAsTagLengthString("0304test");
    assertThat(tlv.getTag(), equalTo("03"));
    assertThat(tlv.getValue(), equalTo("test"));
  }

  @Test
  public void testSuccessNextPosition() {
    assertThat(TLVUtils.nextPosition("0105hello", 0), equalTo(9));
    assertThat(TLVUtils.nextPosition("0100", 0), equalTo(4));
    assertThat(TLVUtils.nextPosition("XX0102abYY", 2), equalTo(8));
  }

  @Test
  public void testFailNextPositionNullSource() {
    assertThrows(IllegalArgumentException.class, () -> TLVUtils.nextPosition(null, 0));
  }

  @Test
  public void testSuccessIsValidTag() {
    assertThat(TLVUtils.isValidTag("00"), equalTo(true));
    assertThat(TLVUtils.isValidTag("99"), equalTo(true));
    assertThat(TLVUtils.isValidTag("50"), equalTo(true));
  }

  @Test
  public void testFailIsValidTag() {
    assertThat(TLVUtils.isValidTag(null), equalTo(false));
    assertThat(TLVUtils.isValidTag(StringUtils.EMPTY), equalTo(false));
    assertThat(TLVUtils.isValidTag("0"), equalTo(false));
    assertThat(TLVUtils.isValidTag("123"), equalTo(false));
    assertThat(TLVUtils.isValidTag("AB"), equalTo(false));
    assertThat(TLVUtils.isValidTag("A1"), equalTo(false));
    assertThat(TLVUtils.isValidTag("  "), equalTo(false));
  }

  @Test
  public void testSuccessIsValidValue() {
    assertThat(TLVUtils.isValidValue(StringUtils.EMPTY), equalTo(true));
    assertThat(TLVUtils.isValidValue("hello"), equalTo(true));
    assertThat(TLVUtils.isValidValue(StringUtils.repeat('X', 99)), equalTo(true));
  }

  @Test
  public void testFailIsValidValue() {
    assertThat(TLVUtils.isValidValue(null), equalTo(false));
    assertThat(TLVUtils.isValidValue(StringUtils.repeat('X', 100)), equalTo(false));
  }

  @Test
  public void testSuccessIsValidTLV() {
    assertThat(TLVUtils.isValidTLV("0105hello"), equalTo(true));
    assertThat(TLVUtils.isValidTLV("0100"), equalTo(true));
    assertThat(TLVUtils.isValidTLV("9901A"), equalTo(true));
  }

  @Test
  public void testFailIsValidTLV() {
    assertThat(TLVUtils.isValidTLV(null), equalTo(false));
    assertThat(TLVUtils.isValidTLV(StringUtils.EMPTY), equalTo(false));
    assertThat(TLVUtils.isValidTLV("01"), equalTo(false));
    assertThat(TLVUtils.isValidTLV("010"), equalTo(false));
    assertThat(TLVUtils.isValidTLV("AB02hi"), equalTo(false));
    assertThat(TLVUtils.isValidTLV("01ABhi"), equalTo(false));
    assertThat(TLVUtils.isValidTLV("0105hell"), equalTo(false));
    assertThat(TLVUtils.isValidTLV("0105helloo"), equalTo(false));
  }

  @Test
  public void testSuccessEncodeDecodeRoundTrip() {
    final String tag = "25";
    final String value = "RoundTripTest123";
    final String encoded = TLVUtils.encode(tag, value);
    final TLVUtils.TLVItem decoded = TLVUtils.decode(encoded);
    assertThat(decoded.getTag(), equalTo(tag));
    assertThat(decoded.getValue(), equalTo(value));
    assertThat(decoded.getLength(), equalTo(value.length()));
  }

  @Test
  public void testSuccessMultipleTLVIteration() {
    final String source = "0102ab0203cde0301f";
    int pos = 0;

    TLVUtils.TLVItem item1 = TLVUtils.decode(source, pos);
    assertThat(item1.getTag(), equalTo("01"));
    assertThat(item1.getValue(), equalTo("ab"));
    pos = TLVUtils.nextPosition(source, pos);

    TLVUtils.TLVItem item2 = TLVUtils.decode(source, pos);
    assertThat(item2.getTag(), equalTo("02"));
    assertThat(item2.getValue(), equalTo("cde"));
    pos = TLVUtils.nextPosition(source, pos);

    TLVUtils.TLVItem item3 = TLVUtils.decode(source, pos);
    assertThat(item3.getTag(), equalTo("03"));
    assertThat(item3.getValue(), equalTo("f"));
  }

  @Test
  public void testSuccessSpecialCharacters() {
    final String value = "测试@#$%^&*()";
    final String encoded = TLVUtils.encode("10", value);
    final TLVUtils.TLVItem decoded = TLVUtils.decode(encoded);
    assertThat(decoded.getTag(), equalTo("10"));
    assertThat(decoded.getValue(), equalTo(value));
  }

}
