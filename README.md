# House Cleaning Cloud

House Cleaning Cloud is a Spring Boot web application for managing a shared weekly cleaning rotation. It gives housemates one dashboard where they can see this week's assignments, update contact details, mark tasks complete, upload proof photos, and send SMS reminders.

## What The App Does

- Creates a weekly 7-person cleaning rotation starting every Monday.
- Shows all current-week cleaning tasks on a shared dashboard.
- Lets housemates update their name and phone number from the dashboard.
- Sends weekly assignment reminders by SMS through Twilio.
- Sends a notification to everyone when a task is completed.
- Accepts notes describing what was cleaned.
- Supports photo proof uploads.
- Stores photos locally by default, with optional AWS S3 storage for cloud deployments.
- Runs in demo mode when Twilio credentials are not configured, so the app can be tested without sending real SMS.

## Tech Stack

- Java 17
- Spring Boot 3.3.5
- Spring MVC
- Thymeleaf
- Maven
- Twilio Java SDK
- AWS SDK for S3
- Docker

## Project Structure

```text
src/main/java/com/cleaning/app/
  CleaningApplication.java          Spring Boot entry point
  DashboardController.java          Dashboard routes and form handlers
  CleaningService.java              Weekly rotation and task completion logic
  NotificationService.java          Twilio SMS and demo notification logging
  UploadService.java                Local and S3 photo upload handling
  PhotoController.java              Signed S3 photo redirects
  WeeklyAssignmentScheduler.java    Scheduled weekly reminder trigger
  Housemate.java                    Housemate model
  CleaningTask.java                 Cleaning task model

src/main/resources/
  application.properties            App, Twilio, upload, and S3 configuration
  templates/dashboard.html          Main dashboard page
  static/css/app.css                Dashboard styling
  static/js/app.js                  Dashboard interactions
  static/uploads/.gitkeep           Local upload directory placeholder
```

## Run Locally

Make sure Java 17 and Maven are installed, then run:

```bash
mvn spring-boot:run
```

Open the dashboard:

```text
http://localhost:8080
```

Run tests:

```bash
mvn test
```

Build the application:

```bash
mvn clean package
```

Run the packaged jar:

```bash
java -jar target/house-cleaning-cloud-0.0.1-SNAPSHOT.jar
```

## Dashboard Workflow

1. Open the shared dashboard link.
2. Review the current week's cleaning assignments.
3. Use **Send weekly SMS** to text assignments to each housemate.
4. When a task is finished, enter the cleaning notes and optionally upload a photo.
5. Submit the completion form.
6. The dashboard updates and the app sends a completion notification to all housemates.

## Configuration

The app reads configuration from environment variables. Defaults are defined in:

```text
src/main/resources/application.properties
```

### Core App Settings

```bash
PORT=8080
APP_PUBLIC_URL=http://localhost:8080
APP_UPLOAD_DIR=src/main/resources/static/uploads
```

`APP_PUBLIC_URL` should be set to the deployed app URL in production so SMS messages include the correct dashboard link.

### Twilio SMS Settings

```bash
TWILIO_ACCOUNT_SID=your_account_sid
TWILIO_AUTH_TOKEN=your_auth_token
TWILIO_FROM_NUMBER=+15551234567
```

Phone numbers should use E.164 format:

```text
+15551234567
```

If these values are empty, the app still runs and records notification messages in demo mode instead of sending real SMS.

### AWS S3 Photo Storage

Local file upload storage is used by default. To store proof photos in S3, set:

```bash
AWS_S3_ENABLED=true
AWS_S3_BUCKET=your-cleaning-photo-bucket
AWS_REGION=us-east-1
AWS_ACCESS_KEY_ID=your_access_key
AWS_SECRET_ACCESS_KEY=your_secret_key
AWS_S3_PUBLIC_BASE_URL=
```

Uploaded files are saved under:

```text
cleaning-proof/
```

If `AWS_S3_PUBLIC_BASE_URL` is empty, dashboard images are served through short-lived signed links from `/photos`. If you use a public bucket or CloudFront, set `AWS_S3_PUBLIC_BASE_URL` to that public base URL.

## Default Housemates

The default housemate list is seeded in:

```text
src/main/java/com/cleaning/app/CleaningService.java
```

The dashboard also has a Housemates section where names and phone numbers can be updated without editing code.

## Main Routes

| Route | Method | Purpose |
| --- | --- | --- |
| `/` | GET | Shows the dashboard |
| `/weekly-notifications` | POST | Sends this week's SMS assignments |
| `/tasks/{taskId}/finish` | POST | Marks a task complete with notes and optional photo |
| `/housemates/{housemateId}` | POST | Updates a housemate profile |
| `/photos?key=...` | GET | Redirects to a signed S3 photo URL |

## Docker

Build the image:

```bash
docker build -t house-cleaning-cloud .
```

Run it locally:

```bash
docker run -p 8080:8080 --env-file .env house-cleaning-cloud
```

Example `.env` file:

```bash
APP_PUBLIC_URL=http://localhost:8080
APP_UPLOAD_DIR=/app/uploads
TWILIO_ACCOUNT_SID=
TWILIO_AUTH_TOKEN=
TWILIO_FROM_NUMBER=
AWS_S3_ENABLED=false
AWS_S3_BUCKET=
AWS_REGION=us-east-1
AWS_S3_PUBLIC_BASE_URL=
```

## Deployment Notes

This project can be deployed to Java-friendly hosts such as Render, Railway, Fly.io, AWS Elastic Beanstalk, or any platform that supports Docker.

Common production commands:

```bash
mvn clean package
java -jar target/house-cleaning-cloud-0.0.1-SNAPSHOT.jar
```

For cloud deployments, set `APP_PUBLIC_URL` to the public app URL and configure Twilio credentials if real SMS messages should be sent.

## Notes

- Build output in `target/` is ignored by Git.
- Local uploaded files are ignored, except for the `.gitkeep` placeholder.
- Do not commit real Twilio credentials, AWS keys, or private phone numbers.
