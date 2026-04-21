# Tasktrack Spring Postman Flow

## Run application

```powershell
.\mvnw.cmd spring-boot:run
```

Base URL:

```text
http://localhost:8080
```

## Authentication overview

- Only these APIs are public:
  - `POST /auth/signup`
  - `POST /auth/login`
- All other APIs require JWT authentication
- Send the token in Postman using:

```text
Authorization: Bearer <your_jwt_token>
```

## Recommended API test order

1. Signup user
2. Login user
3. Set JWT token in Postman
4. Create user
5. Get all users
6. Get user by id
7. Update user
8. Upload single file
9. Upload multiple files
10. Download file by id
11. Upload users via CSV
12. Attach file to user
13. Get user files
14. Remove file from user
15. Assign role to user
16. Get user roles
17. Delete file
18. Delete user

## Postman setup

Create these collection variables:

- `baseUrl = http://localhost:8080`
- `token =`
- `userId =`
- `fileId =`
- `roleId = 3`

For secured APIs, either:

- Use `Authorization` tab -> `Bearer Token` -> `{{token}}`
- Or add header manually:

```text
Authorization: Bearer {{token}}
```

## 1. Signup user

Request:

```text
POST /auth/signup
```

Postman:

- Method: `POST`
- URL: `{{baseUrl}}/auth/signup`
- Header: `Content-Type: application/json`
- Body: `raw -> JSON`

```json
{
  "name": "Satya",
  "email": "satya101@example.com",
  "phone": "9876543210",
  "password": "123456"
}
```

Expected:

- `201 Created`
- Response text: `User registered`

Notes:

- `email` must be unique
- `phone` is required
- Password is stored hashed in database

## 2. Login user

Request:

```text
POST /auth/login
```

Postman:

- Method: `POST`
- URL: `{{baseUrl}}/auth/login`
- Header: `Content-Type: application/json`
- Body: `raw -> JSON`

```json
{
  "email": "satya101@example.com",
  "password": "123456"
}
```

Expected:

- `200 OK`
- Response contains `token`

Example response:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}
```

## 3. Save token in Postman

After login:

- Copy the token value
- Save it into collection variable `token`
- Use `Bearer {{token}}` for every secured API below

If token is missing, invalid, or expired:

- Response will be `401 Unauthorized`

## 4. Create user

Request:

```text
POST /users
```

Postman:

- Method: `POST`
- URL: `{{baseUrl}}/users`
- Header: `Authorization: Bearer {{token}}`
- Header: `Content-Type: application/json`
- Body: `raw -> JSON`

```json
{
  "name": "Asha",
  "email": "asha501@example.com",
  "passwordHash": "pass123",
  "status": "ACTIVE"
}
```

Expected:

- `201 Created`
- Response contains `id`
- Save that value as `userId`

Important:

- `passwordHash` here is accepted by old user APIs, but backend hashes it before storing
- Prefer `ACTIVE` for status

## 5. Get all users

Request:

```text
GET /users
```

Postman:

- Method: `GET`
- URL: `{{baseUrl}}/users`
- Header: `Authorization: Bearer {{token}}`

Expected:

- `200 OK`
- Response is a user list

## 6. Get user by id

Request:

```text
GET /users/{id}
```

Postman:

- Method: `GET`
- URL: `{{baseUrl}}/users/{{userId}}`
- Header: `Authorization: Bearer {{token}}`

Expected:

- `200 OK`
- Response contains selected user

## 7. Update user

Request:

```text
PUT /users/{id}
```

Postman:

- Method: `PUT`
- URL: `{{baseUrl}}/users/{{userId}}`
- Header: `Authorization: Bearer {{token}}`
- Header: `Content-Type: application/json`
- Body: `raw -> JSON`

```json
{
  "name": "Asha Updated",
  "email": "asha501@example.com",
  "passwordHash": "newpass123",
  "status": "ACTIVE"
}
```

Expected:

- `200 OK`
- User details updated

## 8. Upload single file

Request:

```text
POST /files/upload?userId={userId}
```

Postman:

- Method: `POST`
- URL: `{{baseUrl}}/files/upload?userId={{userId}}`
- Header: `Authorization: Bearer {{token}}`
- Body: `form-data`
- Key: `file`
- Type: `File`

Allowed file types:

- `jpg`
- `jpeg`
- `png`
- `pdf`
- `csv`

Expected:

- `201 Created`
- Response contains file `id`
- Save that value as `fileId`

## 9. Upload multiple files

Request:

```text
POST /files/upload-multiple?userId={userId}
```

Postman:

- Method: `POST`
- URL: `{{baseUrl}}/files/upload-multiple?userId={{userId}}`
- Header: `Authorization: Bearer {{token}}`
- Body: `form-data`

Add one row per file:

- Key: `files`, Type: `File`, choose file 1
- Key: `files`, Type: `File`, choose file 2
- Key: `files`, Type: `File`, choose file 3

Important:

- Use `files`, not `file`
- Do not send `userId` in request body
- Do not use `raw` or `binary`

Expected:

- `201 Created`
- Response is a JSON array
- Each file gets a separate `id`

## 10. Download file by id

Request:

```text
GET /files/{id}
```

Postman:

- Method: `GET`
- URL: `{{baseUrl}}/files/{{fileId}}`
- Header: `Authorization: Bearer {{token}}`
- Use `Send and Download`

Expected:

- `200 OK`
- File download starts

## 11. Upload users via CSV

Request:

```text
POST /users/upload-csv
```

Postman:

- Method: `POST`
- URL: `{{baseUrl}}/users/upload-csv`
- Header: `Authorization: Bearer {{token}}`
- Body: `form-data`
- Key: `file`
- Type: `File`

Example CSV:

```csv
name,email,passwordHash,status
Kiran,kiran501@example.com,pass123,ACTIVE
Ravi,ravi501@example.com,pass456,ACTIVE
Meena,meena501@example.com,pass789,ACTIVE
```

Expected:

- Valid rows inserted
- Invalid rows returned in `results`
- Response includes `successCount`, `failureCount`, `results`

## 12. Attach file to user

Request:

```text
POST /users/{userId}/files/{fileId}
```

Postman:

- Method: `POST`
- URL: `{{baseUrl}}/users/{{userId}}/files/{{fileId}}`
- Header: `Authorization: Bearer {{token}}`
- Header: `Content-Type: application/json`
- Body: `raw -> JSON`

```json
{
  "tag": "profile"
}
```

Expected:

- `201 Created`
- Row created in `user_files`

## 13. Get user files

Request:

```text
GET /users/{userId}/files
```

Postman:

- Method: `GET`
- URL: `{{baseUrl}}/users/{{userId}}/files`
- Header: `Authorization: Bearer {{token}}`

Expected:

- `200 OK`
- Response contains attached files

## 14. Remove file from user

Request:

```text
DELETE /users/{userId}/files/{fileId}
```

Postman:

- Method: `DELETE`
- URL: `{{baseUrl}}/users/{{userId}}/files/{{fileId}}`
- Header: `Authorization: Bearer {{token}}`

Expected:

- `204 No Content`
- Mapping removed from `user_files`

## 15. Assign role to user

Request:

```text
POST /users/{userId}/roles/{roleId}
```

Default role ids:

- `1 = ADMIN`
- `2 = MANAGER`
- `3 = USER`

Postman:

- Method: `POST`
- URL: `{{baseUrl}}/users/{{userId}}/roles/1`
- Header: `Authorization: Bearer {{token}}`

Expected:

- `201 Created`
- Row created in `user_roles`

## 16. Get user roles

Request:

```text
GET /users/{userId}/roles
```

Postman:

- Method: `GET`
- URL: `{{baseUrl}}/users/{{userId}}/roles`
- Header: `Authorization: Bearer {{token}}`

Expected:

- `200 OK`
- Response contains assigned roles

## 17. Delete file

Request:

```text
DELETE /files/{id}
```

Postman:

- Method: `DELETE`
- URL: `{{baseUrl}}/files/{{fileId}}`
- Header: `Authorization: Bearer {{token}}`

Expected:

- `204 No Content`

## 18. Delete user

Request:

```text
DELETE /users/{id}
```

Postman:

- Method: `DELETE`
- URL: `{{baseUrl}}/users/{{userId}}`
- Header: `Authorization: Bearer {{token}}`

Expected:

- `204 No Content`

## Common error responses

### 401 Unauthorized

Common reasons:

- Missing `Authorization` header
- Wrong bearer token format
- Invalid token
- Expired token

Correct format:

```text
Authorization: Bearer {{token}}
```

### 400 Bad Request

Common reasons:

- Missing required JSON fields
- Invalid email format
- Missing file in multipart request
- Wrong request body type

### 404 Not Found

Common reasons:

- Wrong `userId`
- Wrong `fileId`
- Wrong `roleId`

### 409 Conflict

Common reasons:

- Reusing an email that already exists

## MySQL verification queries

Open MySQL Workbench and run:

```sql
use tasktrackapp;
```

Users:

```sql
select id, name, email, phone, status, created_at
from users
order by id desc;
```

Files:

```sql
select id, file_name, file_type, file_size, uploaded_by, created_at
from files
order by id desc;
```

User-file mappings:

```sql
select * from user_files order by id desc;
```

User-role mappings:

```sql
select * from user_roles order by user_id, role_id;
```

Joined user files:

```sql
select uf.id, uf.user_id, u.name, uf.file_id, f.file_name, uf.tag
from user_files uf
join users u on u.id = uf.user_id
join files f on f.id = uf.file_id
order by uf.id desc;
```

Joined user roles:

```sql
select ur.user_id, u.name, ur.role_id, r.name as role_name
from user_roles ur
join users u on u.id = ur.user_id
join roles r on r.id = ur.role_id
order by ur.user_id, ur.role_id;
```

## Common mistakes

- Trying secured APIs before login
- Forgetting `Bearer ` before the token
- Using old `/users` create flow without JWT header
- Using `file` instead of `files` for multiple upload
- Sending `userId` in request body instead of query param
- Leaving trailing spaces in URL
- Uploading unsupported file types like `.txt`
- Reusing emails already present in `users`
- Using wrong `userId`, `fileId`, or `roleId`

## Main code files

- `src/main/java/com/example/tasktrack_spring/controller/AuthController.java`
- `src/main/java/com/example/tasktrack_spring/controller/UserController.java`
- `src/main/java/com/example/tasktrack_spring/controller/FileController.java`
- `src/main/java/com/example/tasktrack_spring/controller/UserFileController.java`
- `src/main/java/com/example/tasktrack_spring/controller/UserRoleController.java`
- `src/main/java/com/example/tasktrack_spring/security/SecurityConfig.java`
- `src/main/java/com/example/tasktrack_spring/security/JwtFilter.java`
- `src/main/java/com/example/tasktrack_spring/security/JwtUtil.java`
- `src/main/java/com/example/tasktrack_spring/security/CustomUserDetailsService.java`
- `src/main/java/com/example/tasktrack_spring/service/impl/AuthServiceImpl.java`
- `src/main/java/com/example/tasktrack_spring/service/impl/UserServiceImpl.java`
- `src/main/java/com/example/tasktrack_spring/service/impl/FileServiceImpl.java`
- `src/main/java/com/example/tasktrack_spring/service/impl/UserFileServiceImpl.java`
- `src/main/java/com/example/tasktrack_spring/service/impl/UserRoleServiceImpl.java`
