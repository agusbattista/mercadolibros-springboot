package io.github.agusbattista.mercadolibros_springboot.shared.pagination;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;

public record PagedResponse<T>(
    List<T> content,
    int page,
    int size,
    long totalElements,
    int totalPages,
    boolean last,
    Map<String, String> sort) {

  public static <T> PagedResponse<T> from(Page<T> page) {
    Map<String, String> sortInfo = createSortMap(page);
    return new PagedResponse<>(
        page.getContent(),
        page.getNumber(),
        page.getSize(),
        page.getTotalElements(),
        page.getTotalPages(),
        page.isLast(),
        sortInfo);
  }

  @NonNull
  private static <T> Map<String, String> createSortMap(Page<T> page) {
    if (page.getSort().isUnsorted()) {
      return Map.of("sorted", "NONE");
    }
    return page.getSort().stream()
        .collect(
            Collectors.toMap(
                Sort.Order::getProperty,
                order -> order.getDirection().name(),
                (oldValue, newValue) -> oldValue,
                LinkedHashMap::new));
  }
}
