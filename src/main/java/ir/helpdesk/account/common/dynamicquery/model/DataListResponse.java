package ir.helpdesk.account.common.dynamicquery.model;

import lombok.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DataListResponse<T> {
    private List<T> data;
    private Integer page;
    private Integer pageSize;
    private Long totalCount;
    private Map<String, Object> metadata=new HashMap<>();

    public DataListResponse(List<T> data, Integer page, Integer pageSize, Long totalCount) {
        this.data = data;
        this.page = page;
        this.pageSize = pageSize;
        this.totalCount = totalCount;
    }

    public static <V> DataListResponse<V> empty() {
        return new DataListResponse<>(Collections.emptyList(), 0, 0, 0L);
    }

    public enum MetadataKeys {
        rootEntity,
        isAuditable,
        fields
    }
}
