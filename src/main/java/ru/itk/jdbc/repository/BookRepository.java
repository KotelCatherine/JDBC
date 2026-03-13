package ru.itk.jdbc.repository;

import org.springframework.stereotype.Repository;
import ru.itk.jdbc.entity.Book;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookRepository {

    Optional<Book> findById(UUID id);

    Book save(Book book);

    void deleteById(UUID id);

}
