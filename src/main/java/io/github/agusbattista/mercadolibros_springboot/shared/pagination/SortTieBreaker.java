package io.github.agusbattista.mercadolibros_springboot.shared.pagination;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/*
 * Agrega el ID como último criterio de ordenamiento, o como único criterio si no se pidió ninguno.
 * Sin un criterio único, los elementos pueden cambiar de orden entre consultas y repetirse u
 * omitirse al pasar de página.
 */
public class SortTieBreaker {

  private static final String ID_SORT = "id";

  private SortTieBreaker() {}

  public static Pageable addId(Pageable pageable) {
    if (pageable.isUnpaged()) {
      return pageable;
    }
    return PageRequest.of(
        pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort().and(Sort.by(ID_SORT)));
  }
}
