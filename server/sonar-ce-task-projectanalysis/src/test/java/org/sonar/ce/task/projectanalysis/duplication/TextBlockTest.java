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
package org.sonar.ce.task.projectanalysis.duplication;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class TextBlockTest {

  @Test
  public void constructorThrowsIAEIfStartIs0() {
    assertThatThrownBy(() -> new TextBlock(0, 2))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("First line index must be >= 1");
  }

  @Test
  public void constructorThrowsIAEIfEndIsLessThanStart() {
    assertThatThrownBy(() -> new TextBlock(1, 0))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Last line index must be >= first line index");
  }

  @Test
  public void getStartReturnsConstructorArgument() {
    TextBlock textBlock = new TextBlock(15, 300);

    assertThat(textBlock.getStart()).isEqualTo(15);
  }

  @Test
  public void getEndReturnsConstructorArgument() {
    TextBlock textBlock = new TextBlock(15, 300);

    assertThat(textBlock.getEnd()).isEqualTo(300);
  }

  @Test
  public void equalsComparesOnStartAndEnd() {
    assertThat(new TextBlock(15, 15)).isEqualTo(new TextBlock(15, 15));
    assertThat(new TextBlock(15, 300)).isEqualTo(new TextBlock(15, 300));
    assertThat(new TextBlock(15, 300)).isNotEqualTo(new TextBlock(15, 15));
  }

  @Test
  public void hashcodeIsBasedOnStartAndEnd() {
    assertThat(new TextBlock(15, 15)).hasSameHashCodeAs(new TextBlock(15, 15));
    assertThat(new TextBlock(15, 300)).hasSameHashCodeAs(new TextBlock(15, 300));
    assertThat(new TextBlock(15, 300).hashCode()).isNotEqualTo(new TextBlock(15, 15).hashCode());
  }

  @Test
  public void textBlockDefinesNaturalOrderByStartThenEnd() {
    TextBlock textBlock1 = new TextBlock(1, 1);
    TextBlock textBlock2 = new TextBlock(1, 2);
    TextBlock textBlock3 = new TextBlock(2, 3);
    TextBlock textBlock4 = new TextBlock(2, 4);
    TextBlock textBlock5 = new TextBlock(5, 5);

    List<TextBlock> shuffledList = new ArrayList<>(Arrays.asList(textBlock1, textBlock2, textBlock3, textBlock4, textBlock5));
    Collections.shuffle(shuffledList, new Random());

    Collections.sort(shuffledList);
    assertThat(shuffledList).containsExactly(textBlock1, textBlock2, textBlock3, textBlock4, textBlock5);
  }

  @Test
  public void verifyToString() {
    assertThat(new TextBlock(13, 400)).hasToString("TextBlock{start=13, end=400}");

  }
}
