package com.example.annotations.book;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookService {

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Book> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Book> findByAuthor(String author) {
        return repository.findByAuthorContainingIgnoreCase(author);
    }

    @Transactional(readOnly = true)
    public Book findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
    }

    @Transactional
    public Book create(BookRequest request) {
        if (repository.existsByIsbn(request.isbn())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A book with this ISBN already exists");
        }
        return repository.save(new Book(request.title(), request.author(), request.isbn()));
    }

    @Transactional
    public Book update(Long id, BookRequest request) {
        Book book = findById(id);
        if (repository.existsByIsbnAndIdNot(request.isbn(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A book with this ISBN already exists");
        }
        book.update(request.title(), request.author(), request.isbn());
        return repository.save(book);
    }

    @Transactional
    public Book updateTitle(Long id, BookTitlePatch request) {
        Book book = findById(id);
        book.update(request.title(), book.getAuthor(), book.getIsbn());
        return repository.save(book);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found");
        }
        repository.deleteById(id);
    }
}
