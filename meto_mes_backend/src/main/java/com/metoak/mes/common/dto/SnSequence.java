package com.metoak.mes.common.dto;

public class SnSequence {
    private final String prefix;
    private final long start;
    private final int length;

    public SnSequence(String prefix, long start, int length) {
        this.prefix = prefix;
        this.start = start;
        this.length = length;
    }

    public String getPrefix() {
        return prefix;
    }

    public long getStart() {
        return start;
    }

    public int getLength() {
        return length;
    }
}
