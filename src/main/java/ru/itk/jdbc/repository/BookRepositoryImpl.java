package ru.itk.jdbc.repository;


import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.itk.jdbc.entity.Book;

import java.sql.PreparedStatement;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class BookRepositoryImpl implements BookRepository {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public Optional<Book> findById(UUID id) {

        String sql = "SELECT * FROM books WHERE id = ?";

        try {

            Book book = jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(Book.class), id);

            return Optional.ofNullable(book);

        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }

    }

    @Override
    public Book save(Book book) {

        if (book.getId() == null) {

            book.setId(UUID.randomUUID());

            return insert(book);

        } else {
            return update(book);
        }

    }

    private Book insert(Book book) {
        String sql = "INSERT INTO books (id, title, author, publication_year) VALUES (?, ?, ?, ?)";

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setObject(1, book.getId());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthor());
            ps.setInt(4, book.getPublicationYear());

            return ps;

        });

        return book;

    }

    private Book update(Book book) {

        String sql = "UPDATE books SET title = ?, author = ?, publication_year = ? WHERE id = ?";

        jdbcTemplate.update(sql,
                book.getTitle(),
                book.getAuthor(),
                book.getPublicationYear(),
                book.getId()
        );

        return book;

    }

    @Override
    public void deleteById(UUID id) {

        String sql = "DELETE FROM books WHERE id = ?";

        jdbcTemplate.update(sql, id);

    }

}