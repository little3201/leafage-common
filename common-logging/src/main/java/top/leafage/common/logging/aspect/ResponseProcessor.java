/*
 * Copyright(c) 2019-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package top.leafage.common.logging.aspect;


import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;
import top.leafage.common.logging.annotation.OperationLog;

import java.io.InputStream;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class ResponseProcessor {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private static final Set<String> DEFAULT_MASK_FIELDS = Set.of(
            "password",
            "secret"
    );

    private static final String MASK_VALUE = "******";
    private static final int MAX_RESPONSE_LENGTH = 2000;

    public ResponseProcessor() {
    }

    /**
     * 处理响应内容。
     */
    public static String process(Object response, OperationLog operationLog) {
        if (response == null) {
            return null;
        }
        // 不记录二进制和流式响应
        if (response instanceof byte[]
                || response instanceof InputStream) {
            return null;
        }
        try {
            JsonNode root = toJsonNode(response);

            // 递归脱敏
            maskSensitiveFields(root, getMaskFields(operationLog));
            String result = MAPPER.writeValueAsString(root);
            return truncate(result);
        } catch (JacksonException e) {
            return "[response serialization failed]";
        }
    }

    /**
     * 将响应转换为 JsonNode。
     */
    private static JsonNode toJsonNode(Object response) {
        if (response instanceof String str) {
            try {
                // 字符串形式的 JSON，解析后才能递归脱敏
                return MAPPER.readTree(str);
            } catch (JacksonException e) {
                // 普通字符串直接转换为 JSON 文本节点
                return MAPPER.valueToTree(str);
            }
        }

        return MAPPER.valueToTree(response);
    }

    /**
     * 递归脱敏对象和数组中的敏感字段。
     */
    private static void maskSensitiveFields(JsonNode node, Set<String> maskFields) {
        if (node == null) {
            return;
        }

        if (node.isObject()) {
            ObjectNode objectNode = (ObjectNode) node;

            objectNode.properties().forEach(entry -> {
                String fieldName = normalizeFieldName(entry.getKey());

                if (maskFields.contains(fieldName)) {
                    objectNode.put(entry.getKey(), MASK_VALUE);
                } else {
                    maskSensitiveFields(entry.getValue(), maskFields);
                }
            });

        } else if (node.isArray()) {
            node.forEach(item -> maskSensitiveFields(item, maskFields));
        }
    }

    /**
     * 合并默认脱敏字段和注解配置的脱敏字段。
     */
    private static Set<String> getMaskFields(OperationLog operationLog) {
        Set<String> fields = new HashSet<>(DEFAULT_MASK_FIELDS);

        for (String field : operationLog.maskFields()) {
            if (field != null && !field.isBlank()) {
                fields.add(normalizeFieldName(field));
            }
        }

        return fields;
    }

    /**
     * 统一字段名称格式，忽略大小写、下划线和连字符。
     */
    private static String normalizeFieldName(String fieldName) {
        return fieldName
                .replace("_", "")
                .replace("-", "")
                .toLowerCase(Locale.ROOT);
    }

    /**
     * 截断响应内容。
     */
    private static String truncate(String value) {
        if (value.length() <= MAX_RESPONSE_LENGTH) {
            return value;
        }

        return value.substring(0, MAX_RESPONSE_LENGTH) + "...(truncated)";
    }
}
