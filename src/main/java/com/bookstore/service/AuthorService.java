package com.bookstore.service;

import com.bookstore.dto.AuthorDto;
import com.bookstore.model.Author;
import com.bookstore.repository.AuthorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthorService {

    private final AuthorRepository authorRepository;

    @Transactional
    public AuthorDto createAuthor(AuthorDto authorDto) {
        Author author = Author.builder()
                .firstName(authorDto.getFirstName())
                .lastName(authorDto.getLastName())
                .email(authorDto.getEmail())
                .birthDate(authorDto.getBirthDate())
                .build();

        Author savedAuthor = authorRepository.save(author);
        return convertToDto(savedAuthor);
    }

    @Transactional(readOnly = true)
    public AuthorDto getAuthorById(Long id) {
        return authorRepository.findById(id)
                .map(this::convertToDto)
                .orElseThrow(() -> new RuntimeException("Author not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public AuthorDto getAuthorByEmail(String email) {
        return authorRepository.findByEmail(email)
                .map(this::convertToDto)
                .orElseThrow(() -> new RuntimeException("Author not found with email: " + email));
    }

    @Transactional(readOnly = true)
    public List<AuthorDto> getAllAuthors() {
        return authorRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public AuthorDto updateAuthor(Long id, AuthorDto authorDto) {
        Author existing = authorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Author not found with id: " + id));

        existing.setFirstName(authorDto.getFirstName());
        existing.setLastName(authorDto.getLastName());
        existing.setEmail(authorDto.getEmail());
        existing.setBirthDate(authorDto.getBirthDate());

        Author updated = authorRepository.save(existing);
        return convertToDto(updated);
    }

    @Transactional
    public void deleteAuthor(Long id) {
        authorRepository.deleteById(id);
    }

    private AuthorDto convertToDto(Author author) {
        return AuthorDto.builder()
                .id(author.getId())
                .firstName(author.getFirstName())
                .lastName(author.getLastName())
                .email(author.getEmail())
                .birthDate(author.getBirthDate())
                .build();
    }
}