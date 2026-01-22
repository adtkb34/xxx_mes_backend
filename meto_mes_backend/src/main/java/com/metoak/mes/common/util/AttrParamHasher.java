package com.metoak.mes.common.util;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.metoak.mes.dto.AttrKeyValDto;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Collectors;

public class AttrParamHasher {

    private static final Gson GSON = new Gson();

    public static Result toSortedJsonAndHash(List<AttrKeyValDto> list) {
        if (list == null) list = new ArrayList<>();
        // TreeMap 保证 key 有序
        Map<String, JsonObject> sortedMap = new TreeMap<>();

        for (AttrKeyValDto dto : list) {
            String key = buildKey(dto);
            if (key == null) {
                continue;
            }

            if (dto.getSpec() == null && dto.getUsl() == null && dto.getLsl() == null) {
                continue;
            }

            JsonObject value = new JsonObject();
            if (dto.getSpec() != null) value.addProperty("spec", dto.getSpec());
            if (dto.getUsl() != null) value.addProperty("usl", dto.getUsl());
            if (dto.getLsl() != null) value.addProperty("lsl", dto.getLsl());

            sortedMap.put(key, value);
        }

        // 转成稳定 JSON
        String json = GSON.toJson(sortedMap);

        // 计算 hash
        String hash = sha256(json);

        return new Result(json, hash);
    }

    /**
     * key = no + stage + position（忽略 null / 空）
     */
    private static String buildKey(AttrKeyValDto dto) {
        List<String> parts = new ArrayList<>();

        if (isNotBlank(dto.getNo())) {
            parts.add("no: " + dto.getNo());
        }
        if (isNotBlank(dto.getKey())) {
            parts.add("key: " + dto.getKey());
        }
        if (isNotBlank(dto.getStage())) {
            parts.add("stage: " + dto.getStage());
        }
        if (isNotBlank(dto.getPosition())) {
            parts.add("position: " + dto.getPosition());
        }

        if (parts.isEmpty()) {
            return null;
        }

        return String.join("|", parts);
    }

    private static boolean isNotBlank(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** 返回结果封装 */
    public static class Result {
        private final String json;
        private final String hash;

        public Result(String json, String hash) {
            this.json = json;
            this.hash = hash;
        }

        public String getJson() {
            return json;
        }

        public String getHash() {
            return hash;
        }
    }
}
