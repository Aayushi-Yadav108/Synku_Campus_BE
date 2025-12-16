# Synkup Campus Management System - Backend (Microservice)

A campus management microservice built with Java 21, Spring Boot 3.2.0, and MongoDB.

**Note:** This is a microservice that handles campus registration and management. Authentication is handled by the `SYNKUP_CAMPUS_AUTH` microservice. This service expects authenticated requests with `X-User-Id` header.

## Architecture

- **Authentication Service**: `SYNKUP_CAMPUS_AUTH` - Handles user registration, login, and JWT token generation
- **Campus Service**: This service - Handles campus registration forms and campus management

## Features

### 2. Campus Management
- Campus registration with comprehensive details
- Campus profile management
- Public/private visibility settings
- Campus search functionality

### 3. Course Management
- Add, update, and delete courses
- Course capacity management
- Course listing and details

### 4. Faculty Management
- Add faculty members with detailed profiles
- Faculty profile viewing
- Professional information management

### 5. Company Management
- Track companies visited
- Company logo upload
- Company visit history

### 6. Social Features
- Post creation with text and images
- Like and report posts
- Campus announcements

### 7. Notifications
- Real-time notifications
- Notification categories
- Unread notification tracking

### 8. Prospectus Management
- Upload prospectus documents
- Multiple file format support
- Document management

### 9. Reviews
- Campus reviews
- Review approval system
- Latest reviews display

## Technology Stack

- **Java**: 21
- **Spring Boot**: 3.2.0
- **MongoDB**: Latest
- **Spring Security**: JWT authentication
- **Maven**: Build tool
- **Lombok**: Code generation
- **Thumbnailator**: Image processing

## Prerequisites

- Java 21 or higher
- Maven 3.6+
- MongoDB 4.4+
- IDE (IntelliJ IDEA, Eclipse, VS Code)

## Setup Instructions

### 1. Clone the Repository
```bash
git clone <repository-url>
cd Synkup_Campus_BE
```

### 2. Configure MongoDB
Ensure MongoDB is running on `localhost:27017` or update the connection string in `application.properties`:
```properties
spring.data.mongodb.uri=mongodb://localhost:27017/synkup_campus
```

### 3. Configure Application Properties
Update `src/main/resources/application.properties`:
- Set JWT secret key (use a strong random string)
- Configure email settings (if using email features)
- Adjust file upload directory path

### 4. Build the Project
```bash
mvn clean install
```

### 5. Run the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080/api`

## Request Headers

All authenticated endpoints require:
- `X-User-Id`: User ID from the authentication service (set by SYNKUP_CAMPUS_AUTH after authentication)

## API Endpoints

### Campus Registration & Management
- `POST /api/campus/register` - Register campus
- `GET /api/campus/profile` - Get campus profile
- `PUT /api/campus/profile` - Update campus profile
- `GET /api/campus/public` - Get public campuses
- `GET /api/campus/{campusId}` - Get campus by ID

### Courses
- `POST /api/courses` - Add course
- `GET /api/courses` - Get all courses
- `GET /api/courses/{courseId}` - Get course by ID
- `PUT /api/courses/{courseId}` - Update course
- `DELETE /api/courses/{courseId}` - Delete course

### Faculty
- `POST /api/faculty` - Add faculty
- `GET /api/faculty` - Get all faculty
- `GET /api/faculty/{facultyId}` - Get faculty by ID
- `PUT /api/faculty/{facultyId}` - Update faculty
- `DELETE /api/faculty/{facultyId}` - Delete faculty

### Companies
- `POST /api/companies` - Add company
- `GET /api/companies` - Get all companies
- `GET /api/companies/{companyId}` - Get company by ID
- `DELETE /api/companies/{companyId}` - Delete company

### Posts
- `POST /api/posts` - Create post
- `GET /api/posts` - Get posts (paginated)
- `GET /api/posts/{postId}` - Get post by ID
- `POST /api/posts/{postId}/like` - Like/unlike post
- `POST /api/posts/{postId}/report` - Report post
- `DELETE /api/posts/{postId}` - Delete post

### Notifications
- `GET /api/notifications` - Get notifications (paginated)
- `GET /api/notifications/unread` - Get unread notifications
- `GET /api/notifications/today` - Get today's notifications
- `GET /api/notifications/count` - Get unread count
- `PUT /api/notifications/{notificationId}/read` - Mark as read

### Prospectus
- `POST /api/prospectus/upload` - Upload prospectus
- `GET /api/prospectus/campus/{campusId}` - Get prospectuses by campus
- `GET /api/prospectus/{prospectusId}` - Get prospectus by ID
- `DELETE /api/prospectus/{prospectusId}` - Delete prospectus

### Landing Page (Public)
- `POST /api/public/landing/search` - Search campuses
- `GET /api/public/landing/campuses` - Get public campuses
- `GET /api/public/landing/reviews/latest` - Get latest reviews
- `GET /api/public/landing/campus/{campusId}` - Get campus details

## Security

- Authentication handled by `SYNKUP_CAMPUS_AUTH` microservice
- This service validates `X-User-Id` header from authenticated requests
- CORS configuration enabled
- Input validation and sanitization
- All requests must come through the authentication gateway

## File Upload

- Supported image formats: JPEG, PNG, WebP
- Maximum file size: 5MB (configurable)
- Minimum image resolution: 300x300 pixels
- Automatic image compression
- Files stored in `./uploads` directory (configurable)

## Validation Rules

### Course
- Course name: 2-10 characters, alphanumeric only
- Duration: 1-6 years
- Total seats: 1-100

## Error Handling

The application includes comprehensive error handling:
- Validation errors with specific field messages
- Authentication errors
- Resource not found errors
- Generic exception handling

## Integration with Auth Service

This microservice expects that:
1. User registers/login via `SYNKUP_CAMPUS_AUTH` service
2. After authentication, `SYNKUP_CAMPUS_AUTH` sets `X-User-Id` header
3. All requests to this service include `X-User-Id` header
4. This service validates the header and processes requests

### Example Request Flow

```
1. User registers → SYNKUP_CAMPUS_AUTH
2. User selects role (Campus) → SYNKUP_CAMPUS_AUTH  
3. User redirected to campus registration form
4. Frontend calls this service with X-User-Id header
5. This service processes campus registration
```

## Development

### Project Structure
```
src/main/java/com/synkup/campus/
├── config/          # Configuration classes
├── controller/     # REST controllers
├── dto/            # Data Transfer Objects
├── exception/      # Exception handlers
├── model/          # Domain models
├── repository/     # MongoDB repositories
├── security/       # Security configuration
├── service/        # Business logic
└── util/           # Utility classes
```

## Testing

Run tests with:
```bash
mvn test
```

## Contributing

1. Create a feature branch
2. Make your changes
3. Ensure all tests pass
4. Submit a pull request

## License

[Your License Here]

## Support

For issues and questions, please contact [support email] or create an issue in the repository.

