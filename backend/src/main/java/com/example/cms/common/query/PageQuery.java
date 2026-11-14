package com.example.cms.common.query;

/**
 * 分页参数（手册 §7.1）：page 从 1 开始，size 默认 10、上限 100（超出按 100 处理）。
 */
public record PageQuery(int page, int size) {

    public static final int DEFAULT_SIZE = 10;
    public static final int MAX_SIZE = 100;

    public static PageQuery of(Integer page, Integer size) {
        int p = (page == null || page < 1) ? 1 : page;
        int s = (size == null || size < 1) ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        return new PageQuery(p, s);
    }

    public long offset() {
        return (long) (page - 1) * size;
    }
}
