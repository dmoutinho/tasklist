package io.tasklist.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Pagination {

    private long total;
    private int page;
    private int limit;

    @JsonProperty("total_pages")
    private int totalPages;

    public static Pagination of(long total, int page, int limit) {
        int totalPages = (int) Math.ceil((double) total / limit);
        return new Pagination(total, page, limit, totalPages);
    }
}
