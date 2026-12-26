-- Esquema inicial del catálogo.
-- Los nombres UK... y FK... son los que generó Hibernate con ddl-auto=update. Se conservan para que
-- las bases creadas antes de Flyway y las nuevas tengan las mismas restricciones.

CREATE TABLE genres (
  id BIGINT NOT NULL AUTO_INCREMENT,
  code VARCHAR(100) NOT NULL,
  name VARCHAR(100) NOT NULL,
  deleted BIT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT UK9goqhxlawdli3runcdswyp894 UNIQUE (code),
  CONSTRAINT UKpe1a9woik1k97l87cieguyhh4 UNIQUE (name)
);

CREATE TABLE authors (
  id BIGINT NOT NULL AUTO_INCREMENT,
  uuid VARCHAR(36) NOT NULL,
  full_name VARCHAR(255) NOT NULL,
  biography TEXT NOT NULL,
  deleted BIT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT UKtmfwt8kscdhl425uufhaj6dor UNIQUE (uuid)
);

CREATE TABLE books (
  id BIGINT NOT NULL AUTO_INCREMENT,
  uuid VARCHAR(36) NOT NULL,
  isbn VARCHAR(255) NOT NULL,
  title VARCHAR(255) NOT NULL,
  price DECIMAL(10, 2) NOT NULL,
  description TEXT NOT NULL,
  publisher VARCHAR(255) NOT NULL,
  genre_id BIGINT NOT NULL,
  image_url VARCHAR(500) NOT NULL,
  deleted BIT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT UKkibbepcitr0a3cpk3rfr7nihn UNIQUE (isbn),
  CONSTRAINT UKbhqqe95hmq2voiaro0j82epxx UNIQUE (uuid),
  CONSTRAINT FK9hsvoalyniowgt8fbufidqj3x FOREIGN KEY (genre_id) REFERENCES genres (id)
);

CREATE TABLE book_authors (
  book_id BIGINT NOT NULL,
  author_id BIGINT NOT NULL,
  author_order INT NOT NULL,
  PRIMARY KEY (book_id, author_order),
  CONSTRAINT uk_book_authors_book_author UNIQUE (book_id, author_id),
  CONSTRAINT FKbhqtkv2cndf10uhtknaqbyo0a FOREIGN KEY (book_id) REFERENCES books (id),
  CONSTRAINT FKo86065vktj3hy1m7syr9cn7va FOREIGN KEY (author_id) REFERENCES authors (id),
  CONSTRAINT book_authors_chk_1 CHECK (author_order >= 1)
);
