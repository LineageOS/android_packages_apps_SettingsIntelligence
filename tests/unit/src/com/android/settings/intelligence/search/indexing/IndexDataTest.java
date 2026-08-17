/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.settings.intelligence.search.indexing;

import static com.google.common.truth.Truth.assertThat;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Locale;

@RunWith(AndroidJUnit4.class)
public class IndexDataTest {

    private Locale mDefaultLocale;

    @Before
    public void setUp() {
        mDefaultLocale = Locale.getDefault();
    }

    @After
    public void tearDown() {
        Locale.setDefault(mDefaultLocale);
    }

    @Test
    public void normalizeKeywords_asciiComma_replacesWithSpace() {
        String input = "print, printing, printer";
        assertThat(IndexData.normalizeKeywords(input)).isEqualTo("print printing printer");
    }

    @Test
    public void normalizeKeywords_japaneseIdeographicComma_replacesWithSpace() {
        String input = "背景、テーマ、グリッド、カスタマイズ";
        assertThat(IndexData.normalizeKeywords(input)).isEqualTo("背景 テーマ グリッド カスタマイズ");
    }

    @Test
    public void normalizeKeywords_fullWidthComma_replacesWithSpace() {
        String input = "背景，テーマ，グリッド";
        assertThat(IndexData.normalizeKeywords(input)).isEqualTo("背景 テーマ グリッド");
    }

    @Test
    public void normalizeJapaneseString_hiraganaToKatakana() {
        String input = "ぷりんた";
        assertThat(IndexData.normalizeJapaneseString(input)).isEqualTo("フリンタ");
    }

    @Test
    public void normalizeJapaneseString_dakutenAndHandakuten() {
        assertThat(IndexData.normalizeJapaneseString("プリンタ")).isEqualTo("フリンタ");
        assertThat(IndexData.normalizeJapaneseString("プリント")).isEqualTo("フリント");
        assertThat(IndexData.normalizeJapaneseString("プリンター")).isEqualTo("フリンター");
        assertThat(IndexData.normalizeJapaneseString("バッテリー")).isEqualTo("ハッテリー");
        assertThat(IndexData.normalizeJapaneseString("グリッド")).isEqualTo("クリット");
    }

    @Test
    public void indexData_japaneseLocale_keywordsNormalized() {
        Locale.setDefault(Locale.JAPAN);

        IndexData.Builder builder = new IndexData.Builder();
        builder.setTitle("印刷");
        builder.setKeywords("印刷, プリント, プリンタ");
        builder.setPackageName("com.android.settings");
        builder.setClassName("com.android.settings.print.PrintSettingsFragment");
        builder.setKey("print_settings");

        IndexData data = new IndexData(builder);

        assertThat(data.normalizedKeywords)
                .isEqualTo("印刷 フリント フリンタ");
    }

    @Test
    public void indexData_japaneseLocale_ideographicCommaKeywordsNormalized() {
        Locale.setDefault(Locale.JAPAN);

        IndexData.Builder builder = new IndexData.Builder();
        builder.setTitle("壁紙");
        builder.setKeywords("背景、テーマ、グリッド、カスタマイズ");
        builder.setPackageName("com.android.settings");
        builder.setClassName("com.android.settings.wallpaper.WallpaperFragment");
        builder.setKey("wallpaper");

        IndexData data = new IndexData(builder);

        assertThat(data.normalizedKeywords)
                .isEqualTo("背景 テーマ クリット カスタマイス");
    }

    @Test
    public void indexData_englishLocale_keywordsNormalized() {
        Locale.setDefault(Locale.US);

        IndexData.Builder builder = new IndexData.Builder();
        builder.setTitle("Print");
        builder.setKeywords("Print, Printing, Printer");
        builder.setPackageName("com.android.settings");
        builder.setClassName("com.android.settings.print.PrintSettingsFragment");
        builder.setKey("print_settings");

        IndexData data = new IndexData(builder);

        assertThat(data.normalizedKeywords).isEqualTo("print printing printer");
    }

    @Test
    public void indexData_nonJapaneseLocale_diacriticsRemoved() {
        Locale.setDefault(Locale.FRANCE);

        IndexData.Builder builder = new IndexData.Builder();
        builder.setTitle("Réseau");
        builder.setKeywords("Wi-Fi, Données, Sécurité");
        builder.setPackageName("com.android.settings");
        builder.setClassName("com.android.settings.network.NetworkFragment");
        builder.setKey("network");

        IndexData data = new IndexData(builder);

        assertThat(data.normalizedKeywords).isEqualTo("wifi donnees securite");
    }
}
