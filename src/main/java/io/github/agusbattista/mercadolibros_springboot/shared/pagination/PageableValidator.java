package io.github.agusbattista.mercadolibros_springboot.shared.pagination;

import io.github.agusbattista.mercadolibros_springboot.shared.exception.InvalidPageRequestException;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public class PageableValidator {

  private PageableValidator() {}

  public static void validate(Pageable pageable, List<String> allowedSortFields) {
    validateSort(pageable, allowedSortFields);
    validateOffset(pageable);
  }

  private static void validateSort(Pageable pageable, List<String> allowedSortFields) {
    for (Sort.Order order : pageable.getSort()) {
      if (!allowedSortFields.contains(order.getProperty())) {
        throw new InvalidPageRequestException(
            "No se puede ordenar por el campo '%s'. Campos permitidos: %s"
                .formatted(order.getProperty(), String.join(", ", allowedSortFields)));
      }
    }
  }

  private static void validateOffset(Pageable pageable) {
    if (pageable.isPaged() && pageable.getOffset() > Integer.MAX_VALUE) {
      throw new InvalidPageRequestException(
          "La página %d está fuera de rango para un tamaño de %d"
              .formatted(pageable.getPageNumber(), pageable.getPageSize()));
    }
  }
}
