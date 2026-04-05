# Discussion Forum Backend

Spring Boot capstone project for a backend discussion forum system.

This application provides REST APIs for:

- user management
- question/post creation
- answers for posts
- comments on posts and answers
- nested replies using parent comments
- upvote and downvote actions
- pagination and sorting
- keyword-based post search
- validation and structured exception handling

The project is built as a backend-only application and follows the layered architecture required in the assignment.

## Project Objective

The goal of this project is to implement a forum backend where users can ask questions, answer existing posts, participate through comments, and interact through votes.

The implementation uses:

- `Controller` layer for REST endpoints
- `Service` layer for business logic
- `Repository` layer for data access
- DTOs and mapper classes to avoid exposing entities directly
- MySQL and H2 database support

## Technology Stack

- Java 17 compatible code
- Spring Boot 3.5.13
- Spring Web
- Spring Data JPA
- Jakarta Validation
- H2 Database
- MySQL
- Maven
- Lombok

## Features Implemented

- Create user
- Get user by id
- Get all users with pagination
- Create post
- Update post
- Delete post
- Get post by id
- Get all posts with pagination and sorting
- Search posts by keyword in title or content
- Add answer to post
- Update answer
- Delete answer
- Get answers for a post with pagination
- Add comment to post
- Add comment to answer
- Support nested comments through `parentCommentId`
- Get top-level comments for a post
- Get top-level comments for an answer
- Get replies for a comment
- Upvote and downvote for post, answer, and comment
- Validation for request bodies
- Structured JSON error responses

## Faculty Quick Start

For evaluation, the fastest option is to run the project with the H2 profile.

### 1. Open the project

Open PowerShell in:

```text
D:\discussion-forum
```

### 2. Run the application with H2

```powershell
.\mvnw.cmd "-Dspring-boot.run.profiles=h2" spring-boot:run
```

If port `8080` is already in use, run on `8081`:

```powershell
.\mvnw.cmd "-Dspring-boot.run.profiles=h2" "-Dspring-boot.run.arguments=--server.port=8081" spring-boot:run
```

### 3. Access the application

- Base URL: `http://localhost:8080`
- H2 Console: `http://localhost:8080/h2-console`

If running on port `8081`, replace the port in both URLs.

### 4. H2 Console login

- JDBC URL: `jdbc:h2:mem:discussion_forum_db`
- Username: `sa`
- Password: leave blank

### 5. Run tests

Stop the running application first, then run:

```powershell
.\mvnw.cmd test
```

### 6. Build the jar

```powershell
.\mvnw.cmd -DskipTests package
```

## MySQL Setup

The default `application.properties` is configured for MySQL.

### Database creation command

```sql
CREATE DATABASE discussion_forum_db;
```

### Default MySQL configuration

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/discussion_forum_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

If required, update the username and password in:

```text
src/main/resources/application.properties
```

### Run with MySQL

```powershell
.\mvnw.cmd spring-boot:run
```

## Recommended Postman Setup

1. Open Postman.
2. Create a collection named `Discussion Forum Backend`.
3. Create a collection variable:

```text
baseUrl = http://localhost:8080
```

If the application is running on port `8081`, use:

```text
baseUrl = http://localhost:8081
```

4. Optional variables:

```text
userId
postId
answerId
commentId
```

5. For all `POST` and `PUT` requests, select:

```text
Body -> raw -> JSON
```

## Step-by-Step Testing Flow

This is the recommended sequence for testing the complete project from scratch.

### Step 1. Create a user

`POST {{baseUrl}}/api/users`

```json
{
  "username": "vishal",
  "email": "vishal@example.com"
}
```

Save the returned id as `userId`.

### Step 2. Get the user

`GET {{baseUrl}}/api/users/{{userId}}`

### Step 3. Get all users

`GET {{baseUrl}}/api/users?page=0&size=10&sortBy=createdAt&sortDir=asc`

### Step 4. Create a post

`POST {{baseUrl}}/api/posts`

```json
{
  "title": "How does Spring Boot pagination work?",
  "content": "I want a clear explanation of Pageable and sorting in Spring Boot.",
  "authorId": 1
}
```

Use the actual `userId` value. Save the returned id as `postId`.

### Step 5. Get the post

`GET {{baseUrl}}/api/posts/{{postId}}`

### Step 6. Get all posts

`GET {{baseUrl}}/api/posts?page=0&size=10&sortBy=createdAt&sortDir=desc`

### Step 7. Search posts

`GET {{baseUrl}}/api/posts/search?keyword=spring&page=0&size=10&sortBy=createdAt&sortDir=desc`

### Step 8. Add an answer to the post

`POST {{baseUrl}}/api/posts/{{postId}}/answers`

```json
{
  "content": "Use PageRequest.of(page, size, Sort.by(direction, field)).",
  "authorId": 1
}
```

Use the actual `userId` value. Save the returned id as `answerId`.

### Step 9. Get answers for the post

`GET {{baseUrl}}/api/posts/{{postId}}/answers?page=0&size=10&sortBy=createdAt&sortDir=asc`

### Step 10. Add a comment to the post

`POST {{baseUrl}}/api/posts/{{postId}}/comments`

```json
{
  "content": "This is a helpful question.",
  "authorId": 1
}
```

Save the returned id as `commentId`.

### Step 11. Add a nested reply to that comment

`POST {{baseUrl}}/api/posts/{{postId}}/comments`

```json
{
  "content": "I agree with this comment.",
  "authorId": 1,
  "parentCommentId": 1
}
```

Use the actual `commentId` value.

### Step 12. Get replies for a comment

`GET {{baseUrl}}/api/comments/{{commentId}}/replies?page=0&size=10&sortBy=createdAt&sortDir=asc`

### Step 13. Add a comment to an answer

`POST {{baseUrl}}/api/answers/{{answerId}}/comments`

```json
{
  "content": "Nice explanation.",
  "authorId": 1
}
```

### Step 14. Get comments for an answer

`GET {{baseUrl}}/api/answers/{{answerId}}/comments?page=0&size=10&sortBy=createdAt&sortDir=asc`

### Step 15. Test voting

- `POST {{baseUrl}}/api/posts/{{postId}}/upvote`
- `POST {{baseUrl}}/api/posts/{{postId}}/downvote`
- `POST {{baseUrl}}/api/answers/{{answerId}}/upvote`
- `POST {{baseUrl}}/api/comments/{{commentId}}/upvote`

### Step 16. Test update APIs

Update post:

`PUT {{baseUrl}}/api/posts/{{postId}}`

```json
{
  "title": "How does Spring Boot pagination and sorting work?",
  "content": "Please explain Pageable, Sort, and practical usage with examples."
}
```

Update answer:

`PUT {{baseUrl}}/api/answers/{{answerId}}`

```json
{
  "content": "Use Pageable and PageRequest.of(page, size, Sort.by(direction, field))."
}
```

Update comment:

`PUT {{baseUrl}}/api/comments/{{commentId}}`

```json
{
  "content": "Updated comment text."
}
```

### Step 17. Test delete APIs

- `DELETE {{baseUrl}}/api/comments/{{commentId}}`
- `DELETE {{baseUrl}}/api/answers/{{answerId}}`
- `DELETE {{baseUrl}}/api/posts/{{postId}}`

## What Should Be Verified During Evaluation

- User creation works correctly
- Posts are linked to users
- Answers are linked to posts and users
- Comments can be added to posts and answers
- Nested replies work through `parentCommentId`
- Vote count changes correctly
- Pagination returns correct metadata
- Sorting works for valid fields
- Keyword search works
- Validation errors return `400`
- Missing resources return `404`
- Bad request cases return structured JSON

## Negative Test Cases

These are useful for checking validation and exception handling.

### Invalid email

`POST {{baseUrl}}/api/users`

```json
{
  "username": "abc",
  "email": "wrong-email"
}
```

Expected result: `400 Bad Request`

### Blank post title

`POST {{baseUrl}}/api/posts`

```json
{
  "title": "",
  "content": "Valid content for testing",
  "authorId": 1
}
```

Expected result: `400 Bad Request`

### Non-existing post

`GET {{baseUrl}}/api/posts/999`

Expected result: `404 Not Found`

### Search without keyword

`GET {{baseUrl}}/api/posts/search`

Expected result: `400 Bad Request`

### Invalid sort field

`GET {{baseUrl}}/api/posts?sortBy=unknownField&sortDir=asc`

Expected result: `400 Bad Request`

## API Reference

Base URL:

```text
http://localhost:8080
```

### User Module

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/users` | Create a user |
| GET | `/api/users/{userId}` | Get user by id |
| GET | `/api/users` | Get all users with pagination |

### Post Module

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/posts` | Create a post |
| PUT | `/api/posts/{postId}` | Update a post |
| DELETE | `/api/posts/{postId}` | Delete a post |
| GET | `/api/posts/{postId}` | Get post by id |
| GET | `/api/posts` | Get all posts with pagination and sorting |
| GET | `/api/posts/search` | Search posts by keyword |
| POST | `/api/posts/{postId}/upvote` | Upvote a post |
| POST | `/api/posts/{postId}/downvote` | Downvote a post |

### Answer Module

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/posts/{postId}/answers` | Add answer to post |
| PUT | `/api/answers/{answerId}` | Update answer |
| DELETE | `/api/answers/{answerId}` | Delete answer |
| GET | `/api/posts/{postId}/answers` | Get answers for a post |
| POST | `/api/answers/{answerId}/upvote` | Upvote answer |
| POST | `/api/answers/{answerId}/downvote` | Downvote answer |

### Comment Module

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/posts/{postId}/comments` | Add comment to post |
| GET | `/api/posts/{postId}/comments` | Get top-level comments for a post |
| POST | `/api/answers/{answerId}/comments` | Add comment to answer |
| GET | `/api/answers/{answerId}/comments` | Get top-level comments for an answer |
| GET | `/api/comments/{commentId}/replies` | Get replies for a comment |
| PUT | `/api/comments/{commentId}` | Update comment |
| DELETE | `/api/comments/{commentId}` | Delete comment |
| POST | `/api/comments/{commentId}/upvote` | Upvote comment |
| POST | `/api/comments/{commentId}/downvote` | Downvote comment |

### Pagination and Sorting Parameters

All list endpoints support:

- `page`
- `size`
- `sortBy`
- `sortDir`

Rules used in the project:

- maximum allowed `size` is `100`
- `sortDir` accepts `asc` or `desc`
- invalid `sortBy` values return `400`

## Sample Successful Responses

### User response

```json
{
  "id": 1,
  "username": "vishal",
  "email": "vishal@example.com",
  "createdAt": "2026-04-05T16:30:00"
}
```

### Post response

```json
{
  "id": 1,
  "title": "How does Spring Boot pagination work?",
  "content": "I want a clear explanation of Pageable and sorting in Spring Boot.",
  "voteCount": 0,
  "createdAt": "2026-04-05T16:31:00",
  "updatedAt": "2026-04-05T16:31:00",
  "author": {
    "id": 1,
    "username": "vishal",
    "email": "vishal@example.com",
    "createdAt": "2026-04-05T16:30:00"
  }
}
```

### Answer response

```json
{
  "id": 1,
  "content": "Use PageRequest.of(page, size, Sort.by(direction, field)).",
  "voteCount": 0,
  "createdAt": "2026-04-05T16:32:00",
  "updatedAt": "2026-04-05T16:32:00",
  "author": {
    "id": 1,
    "username": "vishal",
    "email": "vishal@example.com",
    "createdAt": "2026-04-05T16:30:00"
  },
  "post": {
    "id": 1,
    "title": "How does Spring Boot pagination work?"
  }
}
```

### Comment response

```json
{
  "id": 1,
  "content": "This is a helpful question.",
  "voteCount": 0,
  "createdAt": "2026-04-05T16:33:00",
  "updatedAt": "2026-04-05T16:33:00",
  "author": {
    "id": 1,
    "username": "vishal",
    "email": "vishal@example.com",
    "createdAt": "2026-04-05T16:30:00"
  },
  "parentComment": null,
  "post": {
    "id": 1,
    "title": "How does Spring Boot pagination work?"
  },
  "answer": null
}
```

### Validation / error response

```json
{
  "timestamp": "2026-04-05T16:34:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed. Please check the request body.",
  "path": "/api/users",
  "validationErrors": {
    "email": "Email must be a valid email address."
  }
}
```

## Project Structure

```text
src/main/java/com/forum/discussionforum
├── config
├── controller
├── dto
├── entity
├── exception
├── mapper
├── payload
├── repository
└── service
    └── impl
```

## Important Design Notes

- DTOs are used for API requests and responses
- entities are not returned directly to the client
- constructor injection is used throughout the project
- `createdAt` and `updatedAt` are maintained for the required modules
- nested comments are implemented using `parentComment`
- validation is handled with Jakarta Validation annotations
- exception handling is centralized using `@RestControllerAdvice`
- H2 is provided for quick evaluation and MySQL is provided for actual database integration
- authentication is intentionally not included because it was not required in the assignment

## Verification Completed

The following checks were completed successfully:

- `.\mvnw.cmd test`
- `.\mvnw.cmd -DskipTests package`

## Submission Note

For college evaluation, the recommended approach is:

1. run the project using the H2 profile
2. test the APIs in Postman using the sequence given above
3. check error handling using the negative test cases
4. optionally inspect tables through the H2 console

This keeps the evaluation simple because no external database setup is required.
