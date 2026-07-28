package com.example.training;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * JSON ファイルからメッセージを取得する多言語対応コンポーネント。
 *
 * <p>対応言語: ja（日本語）, de（ドイツ語）。
 * 未対応の言語が指定された場合は ja にフォールバックする。
 */
@Component
public class AppMessageSource {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    /**
     * 指定したキーのメッセージをロケールに応じた言語で返す。
     *
     * @param key    メッセージキー（例: "error.invalid_input"）
     * @param locale 言語ロケール
     * @return 対応するメッセージ文字列。キーが存在しない場合はキーをそのまま返す
     */
    public String getMessage(String key, Locale locale) {
        String lang = locale.getLanguage();
        String filename = "messages_" + lang + ".json";
        InputStream stream = getClass().getClassLoader().getResourceAsStream(filename);
        if (stream == null) {
            stream = getClass().getClassLoader().getResourceAsStream("messages_ja.json");
        }
        try {
            Map<String, String> messages = MAPPER.readValue(stream, new TypeReference<>() {});
            return messages.getOrDefault(key, key);
        } catch (Exception e) {
            return key;
        }
    }
}
