package io.github.agusbattista.mercadolibros_springboot.catalog.loader;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import io.github.agusbattista.mercadolibros_springboot.catalog.repository.AuthorRepository;
import io.github.agusbattista.mercadolibros_springboot.catalog.repository.BookRepository;
import io.github.agusbattista.mercadolibros_springboot.catalog.repository.GenreRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import tools.jackson.databind.ObjectMapper;

class BookDataLoaderConditionTest {

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withBean(BookRepository.class, () -> mock(BookRepository.class))
          .withBean(GenreRepository.class, () -> mock(GenreRepository.class))
          .withBean(AuthorRepository.class, () -> mock(AuthorRepository.class))
          .withBean(ObjectMapper.class, ObjectMapper::new)
          .withUserConfiguration(BookDataLoader.class);

  @Test
  void context_WhenPropertyIsMissing_ShouldRegisterLoader() {
    contextRunner.run(context -> assertThat(context).hasSingleBean(BookDataLoader.class));
  }

  @Test
  void context_WhenPropertyIsTrue_ShouldRegisterLoader() {
    contextRunner
        .withPropertyValues("app.data-loader.enabled=true")
        .run(context -> assertThat(context).hasSingleBean(BookDataLoader.class));
  }

  @Test
  void context_WhenPropertyIsFalse_ShouldNotRegisterLoader() {
    contextRunner
        .withPropertyValues("app.data-loader.enabled=false")
        .run(context -> assertThat(context).doesNotHaveBean(BookDataLoader.class));
  }
}
