# Review & Rating Microservice

A Spring Boot microservice for managing product reviews, ratings, and user feedback in an e-commerce platform.

## 🎯 Features

- ⭐ **Product Reviews** - Users can submit reviews with ratings (1-5 stars)
- 🗳️ **Review Voting** - Mark reviews as helpful or unhelpful
- 📊 **Review Analytics** - Get average ratings and distribution for products
- 🔒 **Authentication** - Secured with OAuth2 JWT tokens
- ✅ **Purchase Verification** - Reviews linked to verified purchases
- 👮 **Admin Moderation** - Approve/reject reviews before publishing
- 📝 **Image Support** - Attach images to reviews
- 🖼️ **Pagination** - Efficient browsing with page-based navigation

## 📋 Requirements

- Java 17 or higher
- Maven 3.8.1 or higher
- PostgreSQL 12 or higher
- Docker & Docker Compose (optional, for containerized deployment)

## 🚀 Quick Start

### Local Development

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd REVIEW-RATING-SERVICE-ECOMMERCE
   ```

2. **Setup PostgreSQL**
   ```bash
   # Create database
   createdb review_rating_db -U postgres
   
   # Create user
   psql -U postgres -d review_rating_db -c "CREATE USER review_user WITH PASSWORD 'review_password';"
   psql -U postgres -d review_rating_db -c "GRANT ALL PRIVILEGES ON DATABASE review_rating_db TO review_user;"
   ```

3. **Build the project**
   ```bash
   mvn clean package -DskipTests
   ```

4. **Run the application**
   ```bash
   mvn spring-boot:run
   ```
   
   The service will start on `http://localhost:8086/api`

### Docker Deployment

1. **Build Docker image**
   ```bash
   docker build -t review-rating:0.0.1 .
   ```

2. **Run with Docker Compose**
   ```bash
   docker-compose up -d
   ```
   
   This will start both PostgreSQL and the Review & Rating service.

## 📚 API Documentation

### Base URL
```
http://localhost:8086/api
```

### Authentication
Include JWT token in Authorization header:
```
Authorization: Bearer <jwt-token>
```

### Endpoints

#### Public Endpoints (No Authentication Required)

##### Get Product Reviews
```
GET /reviews/product/{productId}
Query Parameters:
  - pageNo: Page number (default: 0)
  - pageSize: Items per page (default: 10)

Response: PageResponse<ReviewResponse>
```

Example:
```bash
curl "http://localhost:8086/api/reviews/product/PROD001?pageNo=0&pageSize=10"
```

##### Get Review Summary
```
GET /reviews/product/{productId}/summary

Response: ReviewSummaryResponse
{
  "average_rating": 4.5,
  "total_reviews": 125,
  "rating_distribution": {
    "5": 80,
    "4": 30,
    "3": 10,
    "2": 3,
    "1": 2
  }
}
```

##### Get Single Review
```
GET /reviews/{reviewId}

Response: ReviewResponse
```

#### Authenticated Endpoints (Requires Valid JWT Token)

##### Create Review
```
POST /reviews
Headers: Authorization: Bearer <token>
Body: CreateReviewRequest

{
  "productId": "PROD001",
  "orderId": "ORD001",
  "rating": 5,
  "title": "Great product!",
  "comment": "This product is amazing and exceeded my expectations",
  "images": ["url1", "url2"]
}

Response: ReviewResponse (HTTP 201)
```

##### Get My Reviews
```
GET /reviews/user/me
Query Parameters:
  - pageNo: Page number (default: 0)
  - pageSize: Items per page (default: 10)

Response: PageResponse<ReviewResponse>
```

##### Update Review
```
PUT /reviews/{reviewId}
Headers: Authorization: Bearer <token>
Body: UpdateReviewRequest

{
  "rating": 4,
  "title": "Updated title",
  "comment": "Updated comment",
  "images": []
}

Response: ReviewResponse
```

##### Delete Review
```
DELETE /reviews/{reviewId}
Headers: Authorization: Bearer <token>

Response: HTTP 200
```

##### Vote on Review
```
POST /reviews/{reviewId}/vote
Headers: Authorization: Bearer <token>
Body: VoteReviewRequest

{
  "helpful": true
}

Response: HTTP 200
```

#### Admin Endpoints (Requires ADMIN Role)

##### Moderate Review
```
PUT /reviews/{reviewId}/moderate
Query Parameters:
  - approved: true/false
Headers: Authorization: Bearer <token> (with ADMIN role)

Response: ReviewResponse
```

## 🗄️ Database Schema

### Reviews Table
```
reviews (
  id: UUID PRIMARY KEY,
  product_id: VARCHAR,
  user_id: VARCHAR,
  user_name: VARCHAR,
  order_id: VARCHAR,
  rating: INTEGER (1-5),
  title: VARCHAR,
  comment: TEXT,
  verified: BOOLEAN,
  approved: BOOLEAN,
  helpful_count: INTEGER,
  unhelpful_count: INTEGER,
  created_at: TIMESTAMP,
  updated_at: TIMESTAMP
)
```

### Review Votes Table
```
review_votes (
  id: UUID PRIMARY KEY,
  review_id: VARCHAR,
  user_id: VARCHAR,
  helpful: BOOLEAN,
  created_at: TIMESTAMP,
  UNIQUE(review_id, user_id)
)
```

## 🔧 Configuration

### Environment Variables
```bash
# Server
SERVER_PORT=8086
SERVER_SERVLET_CONTEXT_PATH=/api

# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/review_rating_db
SPRING_DATASOURCE_USERNAME=review_user
SPRING_DATASOURCE_PASSWORD=review_password

# JPA
SPRING_JPA_HIBERNATE_DDL_AUTO=update
SPRING_JPA_SHOW_SQL=false

# Security
SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI=http://localhost:8080/auth
SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_JWK_SET_URI=http://localhost:8080/auth/jwks

# Logging
LOGGING_LEVEL_ROOT=INFO
LOGGING_LEVEL_COM_ECOMMERCE=DEBUG
```

## 📊 Project Structure

```
src/main/java/com/ecommerce/review_rating/
├── ReviewRatingApplication.java      # Main application class
├── config/
│   ├── SecurityConfig.java           # Spring Security configuration
│   └── WebClientConfig.java          # WebClient configuration
├── controller/
│   └── ReviewController.java         # REST endpoints
├── service/
│   ├── ReviewService.java            # Business logic
│   └── ReviewVoteService.java        # Vote logic
├── repository/
│   ├── ReviewRepository.java         # Review data access
│   └── ReviewVoteRepository.java     # Vote data access
├── entity/
│   ├── Review.java                   # Review entity
│   └── ReviewVote.java               # ReviewVote entity
├── dto/
│   ├── request/                      # Request DTOs
│   │   ├── CreateReviewRequest.java
│   │   ├── UpdateReviewRequest.java
│   │   └── VoteReviewRequest.java
│   └── response/                     # Response DTOs
│       ├── ApiResponse.java
│       ├── PageResponse.java
│       ├── ReviewResponse.java
│       └── ReviewSummaryResponse.java
├── mapper/
│   └── ReviewMapper.java             # Entity-DTO mapping
└── exception/
    ├── ResourceNotFoundException.java
    └── GlobalExceptionHandler.java
```

## ✅ Testing

### Run Tests
```bash
mvn test
```

### Test Coverage
```bash
mvn clean test jacoco:report
```

### Integration Tests with API
Use the provided Postman collection: `postman-collection.json`

## 🐳 Docker

### Build Image
```bash
docker build -t review-rating:0.0.1 .
```

### Run Container
```bash
docker run -d \
  --name review-rating-service \
  -p 8086:8086 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/review_rating_db \
  -e SPRING_DATASOURCE_USERNAME=review_user \
  -e SPRING_DATASOURCE_PASSWORD=review_password \
  review-rating:0.0.1
```

### Run with Docker Compose
```bash
docker-compose up -d
```

### Stop Services
```bash
docker-compose down
```

## 📈 Performance & Optimization

- **Database Indexes**: Optimized for product and user lookups
- **Pagination**: Default 10 items per page for efficient browsing
- **Caching**: Review summaries can be cached (5-10 minute TTL)
- **Query Optimization**: Lazy loading and projection queries

## 🔐 Security

- OAuth2 Resource Server with JWT validation
- Method-level security with @PreAuthorize
- Role-based access control (USER, ADMIN)
- CORS configuration for frontend integration
- Input validation on all requests

## 🐛 Troubleshooting

### Service won't start
- Check if port 8086 is available
- Verify PostgreSQL is running
- Check database credentials in application.yaml

### JWT validation fails
- Ensure Auth Service is running on http://localhost:8080
- Verify JWT token is not expired
- Check token issuer matches configuration

### Database connection error
- Verify PostgreSQL is running: `psql -U postgres`
- Check database exists: `psql -U postgres -l`
- Verify user has correct privileges

## 📝 API Response Examples

### Success Response
```json
{
  "success": true,
  "message": "Success",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "productId": "PROD001",
    "rating": 5,
    "title": "Great product",
    "userName": "John Doe",
    "verified": true,
    "approved": true,
    "helpfulCount": 10,
    "unhelpfulCount": 1,
    "createdAt": "2026-03-01T12:00:00"
  }
}
```

### Error Response
```json
{
  "success": false,
  "error": "Review not found with ID: 550e8400-e29b-41d4-a716-446655440000",
  "data": null
}
```

### Validation Error Response
```json
{
  "success": false,
  "error": "Validation failed",
  "data": {
    "rating": "Rating must be at least 1",
    "title": "Title must be between 5 and 200 characters"
  }
}
```

## 🚀 Deployment

For comprehensive deployment instructions, see [DEPLOYMENT.md](./DEPLOYMENT.md)

## 📞 Support

For issues or questions:
1. Check the logs: `tail -f logs/application.log`
2. Review API documentation above
3. Check Postman collection for example requests
4. Verify database connectivity

## 📄 License

Internal use only

## 🎉 Status

✅ **Ready for Production Deployment**

Last Updated: March 1, 2026

