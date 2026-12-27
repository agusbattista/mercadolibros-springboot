package io.github.agusbattista.mercadolibros_springboot.shared.pagination;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.agusbattista.mercadolibros_springboot.shared.exception.InvalidPageRequestException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class PageableValidatorTest {

  private static final List<String> ALLOWED_SORT_FIELDS = List.of("name");

  @Test
  void validate_WhenOffsetIsTheMaximumAllowed_ShouldNotThrow() {
    Pageable pageable = PageRequest.of(Integer.MAX_VALUE, 1);

    assertThatCode(() -> PageableValidator.validate(pageable, ALLOWED_SORT_FIELDS))
        .doesNotThrowAnyException();
  }

  @Test
  void validate_WhenOffsetExceedsTheMaximum_ShouldThrowInvalidPageRequestException() {
    // 1073741824 * 2 = Integer.MAX_VALUE + 1
    Pageable pageable = PageRequest.of(1073741824, 2);

    assertThatThrownBy(() -> PageableValidator.validate(pageable, ALLOWED_SORT_FIELDS))
        .isInstanceOf(InvalidPageRequestException.class)
        .message()
        .isNotBlank();
  }
}
