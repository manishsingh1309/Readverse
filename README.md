# ReadVerse

**Discover, Review, and Share Literary Masterpieces**

*A smart platform connecting passionate readers through authentic book reviews and literary discussions*

Built with Java 17, Spring Boot 3.2, Spring Data JPA, PostgreSQL, and secured with JWT-based authentication.

---

## 🎯 Core Features

### Member Management System
- **Secure Registration & Authentication**: JWT-based stateless authentication with role-based access control
- **Multi-tier Permission System**: READER, AUTHOR, EDITOR, and ADMINISTRATOR tiers with hierarchical privileges
- **Account Security**: Failed login attempt tracking, automatic account suspension, and credential validation

### Publication Catalog
- **Comprehensive Metadata Management**: Track titles, ISBNs, authors, co-authors, publication dates, pricing, and more
- **Lifecycle Management**: DRAFT, PENDING_REVIEW, PUBLISHED, ARCHIVED, DISCONTINUED, and UNDER_REVISION states
- **Advanced Search & Filtering**: Full-text search, category-based filtering, quality score sorting
- **Visibility Metrics**: Track page views, assessment counts, and quality scores

### Critique System
- **Structured Feedback**: 5-star assessment scores with detailed textual feedback
- **Community Engagement**: Endorsement and disagreement tracking for critique helpfulness
- **Spotlighted Content**: Feature high-quality critiques prominently
- **One Critique Per Publication Per Member**: Ensures authentic and non-duplicate reviews

### Taxonomy & Classification
- **Flexible Category System**: Organize publications with multi-category support
- **URL-Friendly Identifiers**: SEO-optimized category slugs
- **Dynamic Statistics**: Real-time publication counts and popularity metrics

---

## 🚀 Getting Started

### Prerequisites
- **Java Development Kit (JDK)** 17 or higher
- **Maven** 3.8+ (or use included wrapper)
- **PostgreSQL** 14+
- **Docker & Docker Compose** (optional, for containerized deployment)

### Quick Start with Docker

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd SnapReview-main
   ```

2. **Configure database credentials**
   Update `docker-compose.yml` and `src/main/resources/application.properties` with your preferred credentials

3. **Launch the application**
   ```bash
   docker-compose up --build
   ```

4. **Access the platform**
   - **API Base URL**: `http://localhost:8080`
   - **API Explorer (Swagger UI)**: `http://localhost:8080/api/explorer`
   - **API Documentation**: `http://localhost:8080/api/documentation`

### Manual Setup

1. **Set up PostgreSQL database**
   ```sql
   CREATE DATABASE readverse_db;
   CREATE USER readverse_admin WITH ENCRYPTED PASSWORD 'secure_admin_2026';
   GRANT ALL PRIVILEGES ON DATABASE readverse_db TO readverse_admin;
   ```

2. **Configure application properties**
   Edit `src/main/resources/application.properties` with your database details

3. **Build the application**
   ```bash
   ./mvnw clean package -DskipTests
   ```

4. **Run the application**
   ```bash
   java -jar target/readverse-2.0.0.jar
   ```

---

## 📚 API Documentation

### Interactive API Explorer
Access the Swagger UI at `/api/explorer` for interactive API testing with real-time schema validation.

### Core Endpoint Categories

#### Authentication Endpoints (`/auth`)
- `POST /auth/register` - Create new member account
- `POST /auth/login` - Authenticate and receive JWT token
- `POST /auth/refresh` - Refresh expired tokens

#### Publication Management (`/publications`)
- `GET /publications` - List all publications with pagination and filtering
- `GET /publications/{id}` - Retrieve specific publication details
- `POST /publications` - Create new publication (requires AUTHOR tier)
- `PUT /publications/{id}` - Update publication metadata
- `DELETE /publications/{id}` - Remove publication (requires ownership or EDITOR tier)
- `GET /publications/search` - Full-text search across titles and descriptions

#### Critique Management (`/critiques`)
- `GET /critiques` - List all critiques with filtering options
- `GET /critiques/publication/{id}` - Get all critiques for a publication
- `POST /critiques` - Submit new critique (requires authentication)
- `PUT /critiques/{id}` - Update existing critique (requires ownership)
- `DELETE /critiques/{id}` - Remove critique (requires ownership or EDITOR tier)
- `POST /critiques/{id}/endorse` - Mark critique as helpful
- `POST /critiques/{id}/disagree` - Mark critique as not helpful

#### Category Management (`/categories`)
- `GET /categories` - List all active categories
- `GET /categories/{id}` - Get category details with publication count
- `POST /categories` - Create new category (requires EDITOR tier)
- `PUT /categories/{id}` - Update category information
- `DELETE /categories/{id}` - Remove category (requires ADMINISTRATOR tier)

#### Member Profiles (`/members`)
- `GET /members/{id}` - View member profile
- `GET /members/handle/{handle}` - Find member by username
- `PUT /members/{id}` - Update profile information (requires ownership)
- `GET /members/{id}/publications` - List member's publications
- `GET /members/{id}/critiques` - List member's critiques

---

## 🧪 Testing

### Run Unit and Integration Tests
```bash
./mvnw test
```

### Test Coverage Report
```bash
./mvnw clean test jacoco:report
```

### API Testing with Postman/Insomnia
Import the OpenAPI spec from `/api/documentation` into your preferred API testing tool.

---

## 🏗️ Architecture & Design

### Layered Architecture
- **API Layer** (`com.readverse.api`): REST controllers and request/response payloads
- **Service Layer** (`com.readverse.service`): Business logic orchestration
- **Domain Layer** (`com.readverse.domain`): Core entities and business rules
- **Infrastructure Layer** (`com.readverse.infrastructure`): Data persistence and external integrations
- **Security Layer** (`com.readverse.security`): Authentication and authorization

### Database Schema Highlights
- **Optimized Indexing**: Strategic indexes on frequently queried fields
- **Referential Integrity**: Properly defined foreign key relationships
- **Audit Trails**: Automatic timestamp tracking for all entities
- **Constraint Enforcement**: Database-level uniqueness and validation

### Security Features
- **JWT Token Authentication**: Stateless session management
- **Password Encryption**: BCrypt hashing with salt
- **Role-Based Access Control**: Method-level security annotations
- **CORS Configuration**: Configurable cross-origin resource sharing

---

## 📊 Key Statistics

- **4 Core Entities**: Publication, Member, Critique, Category
- **3 Junction Tables**: Publication-Category, Publication-Collaborator, Member-Permissions
- **20+ REST Endpoints**: Comprehensive CRUD operations with search and filtering
- **15+ Database Indexes**: Query performance optimization
- **Multi-level Authorization**: Tiered permission system

---

## 🔧 Technology Stack

| Component | Technology |
|-----------|-----------|
| **Backend Framework** | Spring Boot 3.2.5 |
| **Security** | Spring Security + JWT |
| **Database** | PostgreSQL 14+ |
| **ORM** | Hibernate (JPA) |
| **Build Tool** | Apache Maven |
| **API Documentation** | SpringDoc OpenAPI 3 |
| **Validation** | Jakarta Bean Validation |
| **Containerization** | Docker & Docker Compose |

---

## 📝 Development Notes

### Code Quality Standards
- **Lombok Integration**: Reduces boilerplate code
- **Input Validation**: Comprehensive validation annotations
- **Exception Handling**: Centralized error response management
- **Clean Code Principles**: Meaningful naming, separation of concerns
- **Documentation**: Javadoc comments for all public APIs

### Future Enhancement Opportunities
- Implement full-text search with Elasticsearch
- Add real-time notifications with WebSocket
- Integrate recommendation engine based on critique patterns
- Support file uploads for publication cover images
- Implement advanced analytics dashboard

---

## 👨‍💻 Author

**Manish Singh Chouhan**  
Full Stack Java Developer

---

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

---

## 🤝 Contributing

Contributions, issues, and feature requests are welcome! Feel free to check the issues page.

---

**Built with ❤️ using Spring Boot**

---

## 📐 Entity Relationship Diagram



## ER Diagram
See [docs/ERD.md](docs/ERD.md)

# Book Review Platform - Data Schema & Design Documentation

## Entity Relationship Diagram

**Legend:**
- **PK**: Primary Key
- **FK**: Foreign Key
- **UK**: Unique Constraint
- `[]`: Array/Set
- 1/∞: One/Many
- 1/∞: One/Many

```
┌─────────────────────┐         ┌─────────────────────┐
│        USER         │         │        BOOK         │
├─────────────────────┤         ├─────────────────────┤
│ PK: id              │         │ PK: id              │
│ UK: username        │    1    │ UK: isbn            │
│ UK: email           │ ─────── │ FK: author_id       │
│    password         │    ∞    │    title            │
│    first_name       │         │    subtitle         │
│    last_name        │         │    description      │
│    roles[]          │         │    publication_date │
│    is_active        │         │    average_rating   │
│    created_at       │         │    review_count     │
└─────────────────────┘         └─────────────────────┘
         │                               │
         │                               │
         │ 1                             │ 1
         │                               │
         │                               │
         ∞                               ∞
┌─────────────────────┐         ┌─────────────────────┐
│       REVIEW        │         │    BOOK_GENRES      │
├─────────────────────┤         ├─────────────────────┤
│ PK: id              │         │ FK: book_id         │
│ FK: user_id         │         │ FK: genre_id        │
│ FK: book_id         │         └─────────────────────┘
│ UK: user_id+book_id │                   │
│    content          │                   │
│    rating           │                   ∞
│    title            │         ┌─────────────────────┐
│    helpful_count    │         │       GENRE         │
│    created_at       │         ├─────────────────────┤
└─────────────────────┘         │ PK: id              │
                                │ UK: name            │
                                │ UK: slug            │
                                │    description      │
                                │    is_active        │
                                └─────────────────────┘

┌─────────────────────┐
│  BOOK_CO_AUTHORS    │
├─────────────────────┤
│ FK: book_id         │
│ FK: author_id       │
└─────────────────────┘
```

## License
MIT 