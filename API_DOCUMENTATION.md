# REST API Documentation

Base URL while running locally: `http://localhost:8080/api`

## Authentication

The application uses HTTP Basic authentication. The browser frontend sends an `Authorization: Basic ...` header after login. For manual testing, use a REST client that supports Basic Auth.

Initial administrator on a new empty database:

- Username: `admin`
- Password: `admin123`

Change this password after the first login. Password values are stored as BCrypt hashes and are not returned by the API.

## Endpoints

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | `/me` | Any signed-in user | Return current user's profile |
| GET | `/notices` | Any signed-in user | Return latest five notices |
| GET | `/timetable` | Any signed-in user | Return timetable rows visible to that user |
| GET | `/admin/{name}` | ADMIN | List records |
| POST | `/admin/{name}` | ADMIN | Create or update a record |
| DELETE | `/admin/{name}/{id}` | ADMIN | Delete a record |
| POST | `/admin/publish` | ADMIN | Publish timetable entries and add a notice |

Supported `{name}` values for admin record endpoints:

- `departments`
- `sections`
- `subjects`
- `rooms`
- `periods`
- `users`
- `entries`

## Visibility rules

- ADMIN can see all timetable entries, including drafts.
- FACULTY can see only their own published entries.
- STUDENT can see only published entries for their assigned section.
- Only ADMIN can access `/api/admin/**`.

## Example request bodies

These examples show the relationship format expected by the API. Use real IDs returned by the corresponding list endpoints.

### Department
`POST /api/admin/departments`
```json
{"name":"Computer Science"}
```

### Section
`POST /api/admin/sections`
```json
{"name":"2nd Year - A","department":{"id":1}}
```

### Subject
`POST /api/admin/subjects`
```json
{"name":"Java","section":{"id":1}}
```

### Room
`POST /api/admin/rooms`
```json
{"name":"Lab 1"}
```

### Period
`POST /api/admin/periods`
```json
{"name":"Period 1","startTime":"09:00","endTime":"10:00"}
```

### Faculty user
`POST /api/admin/users`
```json
{"username":"faculty1","password":"change-this-password","name":"Faculty One","role":"FACULTY"}
```

### Student user
`POST /api/admin/users`
```json
{"username":"student1","password":"change-this-password","name":"Student One","role":"STUDENT","section":{"id":1}}
```

### Timetable entry
`POST /api/admin/entries`
```json
{"day":"Monday","period":{"id":1},"section":{"id":1},"subject":{"id":1},"faculty":{"id":2},"room":{"id":1}}
```

When an entry is saved, it remains unpublished until an administrator calls `POST /api/admin/publish`.

## Timetable validation

When saving an entry, the API checks that required fields are supplied, the selected user is a faculty member, and the subject belongs to the selected section. It also checks for section, faculty and room clashes in the same day and period. A conflict is returned with HTTP 409.

## Common HTTP responses

- `200 OK`: successful GET or update action.
- `401 Unauthorized`: missing or incorrect login credentials.
- `403 Forbidden`: signed-in user does not have the required admin role.
- `400 Bad Request`: invalid or incomplete input.
- `404 Not Found`: unknown admin record type.
- `409 Conflict`: timetable clash or duplicate/related database record.
