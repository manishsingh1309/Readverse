# Contributing to ReadVerse

Thank you for your interest in contributing to ReadVerse! This document provides guidelines and instructions for contributing to the project.

## Code of Conduct

By participating in this project, you agree to maintain a respectful and inclusive environment for all contributors.

## How to Contribute

### Reporting Bugs

If you find a bug, please create an issue with:
- Clear title and description
- Steps to reproduce the bug
- Expected vs actual behavior
- Environment details (OS, Java version, etc.)
- Screenshots if applicable

### Suggesting Features

Feature requests are welcome! Please create an issue with:
- Clear description of the feature
- Use case and benefits
- Potential implementation approach
- Any relevant examples

### Code Contributions

1. **Fork the Repository**
   ```bash
   git clone https://github.com/yourusername/readverse.git
   cd readverse
   ```

2. **Create a Branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```

3. **Make Your Changes**
   - Follow the existing code style
   - Write clear, concise commit messages
   - Add tests for new functionality
   - Update documentation as needed

4. **Test Your Changes**
   ```bash
   ./mvnw clean test
   ./mvnw verify
   ```

5. **Commit Your Changes**
   ```bash
   git add .
   git commit -m "feat: add new feature description"
   ```

6. **Push to Your Fork**
   ```bash
   git push origin feature/your-feature-name
   ```

7. **Create a Pull Request**
   - Provide a clear description of changes
   - Reference any related issues
   - Ensure all checks pass

## Coding Standards

### Java Code Style

- Use meaningful variable and method names
- Follow Java naming conventions (camelCase, PascalCase)
- Keep methods focused and concise
- Add JavaDoc comments for public APIs
- Maintain consistent indentation (4 spaces)

### Example:
```java
/**
 * Retrieves a publication by its unique identifier.
 *
 * @param publicationId the unique identifier of the publication
 * @return the publication if found
 * @throws ResourceNotFoundException if publication doesn't exist
 */
public PublicationDTO getPublicationById(Long publicationId) {
    Publication publication = publicationRepository.findById(publicationId)
        .orElseThrow(() -> new ResourceNotFoundException("Publication not found"));
    return publicationMapper.toDTO(publication);
}
```

### Commit Message Convention

Follow conventional commit format:

```
<type>(<scope>): <subject>

<body>

<footer>
```

**Types:**
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation changes
- `style`: Code style changes (formatting, missing semi-colons, etc.)
- `refactor`: Code refactoring
- `test`: Adding or updating tests
- `chore`: Maintenance tasks

**Examples:**
```
feat(auth): add JWT token refresh endpoint

fix(publication): resolve ISBN validation bug

docs(readme): update installation instructions
```

## Testing Guidelines

### Unit Tests
- Write tests for all new services and controllers
- Aim for >80% code coverage
- Use meaningful test names that describe the scenario

```java
@Test
@DisplayName("Should create publication when valid data provided")
void shouldCreatePublication_WhenValidDataProvided() {
    // Arrange
    PublicationCreateRequest request = createValidRequest();
    
    // Act
    PublicationDTO result = publicationService.createPublication(request);
    
    // Assert
    assertNotNull(result);
    assertEquals(request.getTitle(), result.getTitle());
}
```

### Integration Tests
- Test API endpoints with MockMvc
- Verify database interactions
- Test authentication and authorization

## Project Structure

```
src/main/java/com/readverse/
├── api/
│   ├── controller/        # REST controllers
│   └── payload/           # DTOs
├── domain/
│   ├── entity/           # JPA entities
│   └── enums/            # Enumerations
├── service/              # Business logic
├── infrastructure/
│   └── repository/       # Data access
├── security/             # Authentication/Authorization
└── core/
    └── exception/        # Exception handling
```

## Pull Request Process

1. Ensure your PR targets the `main` branch
2. Update README.md if you change functionality
3. Add tests for new features
4. Ensure all tests pass
5. Update API documentation if endpoints change
6. Request review from maintainers
7. Address review comments promptly

## Review Criteria

PRs will be reviewed for:
- Code quality and style consistency
- Test coverage
- Documentation completeness
- Performance implications
- Security considerations
- Breaking changes

## Questions?

If you have questions about contributing, feel free to:
- Create a discussion on GitHub
- Reach out to maintainers
- Check existing issues and PRs

Thank you for contributing to ReadVerse! 🎉
