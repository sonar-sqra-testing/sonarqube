/*
 * SonarQube
 * Copyright (C) SonarSource Sàrl
 * mailto:info AT sonarsource DOT com
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 */
package org.sonar.ce.task.projectanalysis.measure;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.sonar.ce.task.projectanalysis.metric.Metric;
import org.sonar.ce.task.projectanalysis.metric.MetricImpl;
import org.sonar.ce.task.projectanalysis.util.WrapInSingleElementArray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.sonar.ce.task.projectanalysis.measure.Measure.newMeasureBuilder;

class MeasureTest {

  private static final Measure INT_MEASURE = newMeasureBuilder().create(1);
  private static final Measure LONG_MEASURE = newMeasureBuilder().create(1L);
  private static final Measure DOUBLE_MEASURE = newMeasureBuilder().create(1d, 1);
  private static final Measure STRING_MEASURE = newMeasureBuilder().create("some_sT ring");
  private static final Measure TRUE_MEASURE = newMeasureBuilder().create(true);
  private static final Measure FALSE_MEASURE = newMeasureBuilder().create(false);
  private static final Measure LEVEL_MEASURE = newMeasureBuilder().create(Measure.Level.OK);
  private static final Measure NO_VALUE_MEASURE = newMeasureBuilder().createNoValue();

  private static final List<Measure> MEASURES = List.of(
    INT_MEASURE, LONG_MEASURE, DOUBLE_MEASURE, STRING_MEASURE, TRUE_MEASURE, FALSE_MEASURE, NO_VALUE_MEASURE, LEVEL_MEASURE);

  private static final Metric INT_METRIC = new MetricImpl("42", "int", "name", Metric.MetricType.INT);
  private static final Metric LONG_METRIC = new MetricImpl("42", "long", "name", Metric.MetricType.WORK_DUR);
  private static final Metric DOUBLE_METRIC = new MetricImpl("42", "double", "name", Metric.MetricType.FLOAT, 5, null, false, false);
  private static final Metric STRING_METRIC = new MetricImpl("42", "string", "name", Metric.MetricType.STRING);
  private static final Metric BOOLEAN_METRIC = new MetricImpl("42", "boolean", "name", Metric.MetricType.BOOL);
  private static final Metric LEVEL_METRIC = new MetricImpl("42", "level", "name", Metric.MetricType.LEVEL);

  private static Object[][] allButIntMeasure() {
    return getMeasuresExcept(ValueType.INT);
  }

  private static Object[][] allButLongMeasure() {
    return getMeasuresExcept(ValueType.LONG);
  }

  private static Object[][] allButDoubleMeasure() {
    return getMeasuresExcept(ValueType.DOUBLE);
  }

  private static Object[][] allButBooleanMeasure() {
    return getMeasuresExcept(ValueType.BOOLEAN);
  }

  private static Object[][] allButStringMeasure() {
    return getMeasuresExcept(ValueType.STRING);
  }

  private static Object[][] allButLevelMeasure() {
    return getMeasuresExcept(ValueType.LEVEL);
  }

  private static Object[][] all() {
    return MEASURES.stream().map(WrapInSingleElementArray.INSTANCE).toArray(Object[][]::new);
  }

  private static Object[][] getMeasuresExcept(final ValueType valueType) {
    return MEASURES.stream()
      .filter(input -> input.getValueType() != valueType)
      .map(WrapInSingleElementArray.INSTANCE)
      .toArray(Object[][]::new);
  }

  @Test
  void createFromStringThrowsNpeIfArgIsNull() {
    assertThatThrownBy(() -> newMeasureBuilder().create((String) null))
      .isInstanceOf(NullPointerException.class);
  }

  @Test
  void createFromIntHasIntValueType() {
    assertThat(INT_MEASURE.getValueType()).isEqualTo(ValueType.INT);
  }

  @Test
  void createFromLongHasLongValueType() {
    assertThat(LONG_MEASURE.getValueType()).isEqualTo(ValueType.LONG);
  }

  @Test
  void createFromDoubleHasDoubleValueType() {
    assertThat(DOUBLE_MEASURE.getValueType()).isEqualTo(ValueType.DOUBLE);
  }

  @Test
  void createFromBooleanHasBooleanValueType() {
    assertThat(TRUE_MEASURE.getValueType()).isEqualTo(ValueType.BOOLEAN);
    assertThat(FALSE_MEASURE.getValueType()).isEqualTo(ValueType.BOOLEAN);
  }

  @Test
  void createFromStringHasStringValueType() {
    assertThat(STRING_MEASURE.getValueType()).isEqualTo(ValueType.STRING);
  }

  @ParameterizedTest
  @MethodSource("allButIntMeasure")
  void getIntValueThrowsIseForAllValueTypesExceptInt(Measure measure) {
    assertThatThrownBy(measure::getIntValue)
      .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void getIntValueReturnsValueForIntValueType() {
    assertThat(INT_MEASURE.getIntValue()).isOne();
  }

  @ParameterizedTest
  @MethodSource("allButLongMeasure")
  void getLongValueThrowsIseForAllValueTypesExceptLong(Measure measure) {
    assertThatThrownBy(measure::getLongValue)
      .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void getLongValueReturnsValueForLongValueType() {
    assertThat(LONG_MEASURE.getLongValue()).isOne();
  }

  @ParameterizedTest
  @MethodSource("allButDoubleMeasure")
  void getDoubleValueThrowsIseForAllValueTypesExceptDouble(Measure measure) {
    assertThatThrownBy(measure::getDoubleValue)
      .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void getDoubleValueReturnsValueForDoubleValueType() {
    assertThat(DOUBLE_MEASURE.getDoubleValue()).isEqualTo(1d);
  }

  @ParameterizedTest
  @MethodSource("allButBooleanMeasure")
  void getBooleanValueThrowsIseForAllValueTypesExceptBoolean(Measure measure) {
    assertThatThrownBy(measure::getBooleanValue)
      .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void getBooleanValueReturnsValueForBooleanValueType() {
    assertThat(TRUE_MEASURE.getBooleanValue()).isTrue();
    assertThat(FALSE_MEASURE.getBooleanValue()).isFalse();
  }

  @ParameterizedTest
  @MethodSource("allButStringMeasure")
  void getStringValueThrowsIseForAllValueTypesExceptString(Measure measure) {
    assertThatThrownBy(measure::getStringValue)
      .isInstanceOf(IllegalStateException.class);
  }

  @ParameterizedTest
  @MethodSource("allButLevelMeasure")
  void getLevelValueThrowsIseForAllValueTypesExceptLevel(Measure measure) {
    assertThatThrownBy(measure::getLevelValue)
      .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void getDataReturnsNullForNoValueValueType() {
    assertThat(NO_VALUE_MEASURE.getData()).isNull();
  }

  @ParameterizedTest
  @MethodSource("allButStringMeasure")
  void getDataReturnsNullForAllValueTypesButStringWhenNotSet(Measure measure) {
    assertThat(measure.getData()).isNull();
  }

  @Test
  void getDataReturnsValueForStringValueType() {
    assertThat(STRING_MEASURE.getData()).isEqualTo(STRING_MEASURE.getStringValue());
  }

  @ParameterizedTest
  @MethodSource("all")
  void hasAlertStatusReturnsFalseForAllValueTypesWhenNotSet(Measure measure) {
    assertThat(measure.hasQualityGateStatus()).isFalse();
  }

  @ParameterizedTest
  @MethodSource("all")
  void getAlertStatusThrowsIseForAllValueTypesWhenNotSet(Measure measure) {
    assertThatThrownBy(measure::getQualityGateStatus)
      .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void getAlertStatusReturnsArgumentFromSetQualityGateStatus() {
    QualityGateStatus someStatus = new QualityGateStatus(Measure.Level.OK);

    assertThat(newMeasureBuilder().setQualityGateStatus(someStatus).create(true, null).getQualityGateStatus()).isEqualTo(someStatus);
    assertThat(newMeasureBuilder().setQualityGateStatus(someStatus).create(false, null).getQualityGateStatus()).isEqualTo(someStatus);
    assertThat(newMeasureBuilder().setQualityGateStatus(someStatus).create(1, null).getQualityGateStatus()).isEqualTo(someStatus);
    assertThat(newMeasureBuilder().setQualityGateStatus(someStatus).create((long) 1, null).getQualityGateStatus()).isEqualTo(someStatus);
    assertThat(newMeasureBuilder().setQualityGateStatus(someStatus).create(1, 1, null).getQualityGateStatus()).isEqualTo(someStatus);
    assertThat(newMeasureBuilder().setQualityGateStatus(someStatus).create("str").getQualityGateStatus()).isEqualTo(someStatus);
    assertThat(newMeasureBuilder().setQualityGateStatus(someStatus).create(Measure.Level.OK).getQualityGateStatus()).isEqualTo(someStatus);
  }

  @Test
  void newMeasureBuilderSetQualityGateStatusThrowsNpeIfArgIsNull() {
    assertThatThrownBy(() -> newMeasureBuilder().setQualityGateStatus(null))
      .isInstanceOf(NullPointerException.class);
  }

  @Test
  void updateMeasureBuilderSetQualityGateStatusThrowsNpeIfArgIsNull() {
    assertThatThrownBy(() -> {
      Measure.updatedMeasureBuilder(newMeasureBuilder().createNoValue()).setQualityGateStatus(null);
    })
      .isInstanceOf(NullPointerException.class);
  }

  @Test
  void updateMeasureBuilderSetQualityGateStatusThrowsUsoIfMeasureAlreadyHasAQualityGateStatus() {
    assertThatThrownBy(() -> {
      QualityGateStatus qualityGateStatus = new QualityGateStatus(Measure.Level.ERROR);
      Measure.updatedMeasureBuilder(newMeasureBuilder().setQualityGateStatus(qualityGateStatus).createNoValue()).setQualityGateStatus(qualityGateStatus);
    })
      .isInstanceOf(UnsupportedOperationException.class);
  }

  @ParameterizedTest
  @MethodSource("all")
  void updateMeasureBuilderCreatesMeasureWithSameImmutableProperties(Measure measure) {
    Measure newMeasure = Measure.updatedMeasureBuilder(measure).create();

    assertThat(newMeasure.getValueType()).isEqualTo(measure.getValueType());
    assertThat(newMeasure.hasQualityGateStatus()).isEqualTo(measure.hasQualityGateStatus());
  }

  @Test
  void getDataReturnsArgumentFromFactoryMethod() {
    String someData = "lololool";

    assertThat(newMeasureBuilder().create(true, someData).getData()).isEqualTo(someData);
    assertThat(newMeasureBuilder().create(false, someData).getData()).isEqualTo(someData);
    assertThat(newMeasureBuilder().create(1, someData).getData()).isEqualTo(someData);
    assertThat(newMeasureBuilder().create((long) 1, someData).getData()).isEqualTo(someData);
    assertThat(newMeasureBuilder().create(1, 1, someData).getData()).isEqualTo(someData);
  }

  @Test
  void measureOfValueTypeLevelHasNoData() {
    assertThat(LEVEL_MEASURE.getData()).isNull();
  }

  @Test
  void doubleValuesAreScaledTo1DigitAndRound() {
    assertThat(newMeasureBuilder().create(30.27777d, 1).getDoubleValue()).isEqualTo(30.3d);
    assertThat(newMeasureBuilder().create(30d, 1).getDoubleValue()).isEqualTo(30d);
    assertThat(newMeasureBuilder().create(30.01d, 1).getDoubleValue()).isEqualTo(30d);
    assertThat(newMeasureBuilder().create(30.1d, 1).getDoubleValue()).isEqualTo(30.1d);
  }

  @Test
  void createWithDoubleValueThrowsIaeIfValueIsNaN() {
    assertThatThrownBy(() -> newMeasureBuilder().create(Double.NaN, 1))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("NaN is not allowed as a Measure value");
  }

  @Test
  void createWithDoubleValueDataThrowsIaeIfValueIsNaN() {
    assertThatThrownBy(() -> newMeasureBuilder().create(Double.NaN, 1, "some data"))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("NaN is not allowed as a Measure value");
  }

  @Test
  void valueMeasureImplEqualsInstanceNotEqualToNull() {
    Measure.ValueMeasureImpl valueMeasureImpl = (Measure.ValueMeasureImpl) new Measure.NewMeasureBuilder().create(0, null);

    boolean equal = valueMeasureImpl.equals(null);

    assertThat(equal).isFalse();
  }

  @Test
  void valueMeasureImplEqualsSameInstanceReturnTrue() {
    Measure.ValueMeasureImpl valueMeasureImpl = (Measure.ValueMeasureImpl) new Measure.NewMeasureBuilder().create(0, null);

    boolean equal = valueMeasureImpl.equals(valueMeasureImpl);

    assertThat(equal).isTrue();
  }

  @Test
  void createWithMetricAndNoValueReturnsNoValueMeasure() {
    assertThat(new Measure.NewMeasureBuilder().create(INT_METRIC, null).getValueType()).isEqualTo(ValueType.NO_VALUE);
  }

  @Test
  void createWithMetricAndInvalidLevelReturnsNoValueMeasure() {
    assertThat(new Measure.NewMeasureBuilder().create(LEVEL_METRIC, "invalid_level").getValueType()).isEqualTo(ValueType.NO_VALUE);
  }

  @Test
  void createWithLevelMetricReturnsLevelMeasure() {
    Measure measure = new Measure.NewMeasureBuilder().create(LEVEL_METRIC, "OK");
    assertThat(measure.getValueType()).isEqualTo(ValueType.LEVEL);
    assertThat(measure.getLevelValue()).isEqualTo(Measure.Level.OK);
  }

  @Test
  void createWithStringMetricReturnsStringMeasure() {
    Measure measure = new Measure.NewMeasureBuilder().create(STRING_METRIC, "sample");
    assertThat(measure.getValueType()).isEqualTo(ValueType.STRING);
    assertThat(measure.getStringValue()).isEqualTo("sample");
    assertThat(measure.getData()).isEqualTo("sample");
  }

  @Test
  void createWithIntMetricReturnsIntMeasure() {
    Measure measure = new Measure.NewMeasureBuilder().create(INT_METRIC, 1.5d);
    assertThat(measure.getValueType()).isEqualTo(ValueType.INT);
    assertThat(measure.getIntValue()).isEqualTo(1);
  }

  @Test
  void createWithLongMetricReturnsLongMeasure() {
    Measure measure = new Measure.NewMeasureBuilder().create(LONG_METRIC, 1.5d);
    assertThat(measure.getValueType()).isEqualTo(ValueType.LONG);
    assertThat(measure.getLongValue()).isEqualTo(1L);
  }

  @Test
  void createWithDoubleMetricReturnsLongMeasure() {
    Measure measure = new Measure.NewMeasureBuilder().create(DOUBLE_METRIC, 0.12345);
    assertThat(measure.getValueType()).isEqualTo(ValueType.DOUBLE);
    assertThat(measure.getDoubleValue()).isEqualTo(0.12345);
  }

  @ParameterizedTest
  @MethodSource("booleanMeasureValues")
  void createWithBooleanMetricReturnsBooleanMeasure(Double value, boolean expected) {
    Measure measure = new Measure.NewMeasureBuilder().create(BOOLEAN_METRIC, value);
    assertThat(measure.getValueType()).isEqualTo(ValueType.BOOLEAN);
    assertThat(measure.getBooleanValue()).isEqualTo(expected);
  }

  private static Stream<Arguments> booleanMeasureValues() {
    return Stream.of(
      Arguments.of(1.0, true),
      Arguments.of(0.0, false),
      Arguments.of(0.5, false),
      Arguments.of(1.5, false)
    );
  }
}
