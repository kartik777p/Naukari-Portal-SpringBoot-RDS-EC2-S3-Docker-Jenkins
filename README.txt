README - SpringBoot Naukari S3 Application
===========================================

Project Overview:
-----------------
This Spring Boot application allows candidates to upload their resumes to AWS S3 and stores their details in a MySQL database.,
and recruiters to fetch candidate details and download resumes securely via pre-signed URLs.

Technologies Used:
-----------------
- Java 17 / 11
- Spring Boot
- Spring Data JPA
- MySQL (local and AWS RDS)
- AWS SDK for Java (S3 & S3Presigner)
- Lombok
- Maven

Configuration:
--------------
1) application.properties / application.yml

spring.application.name=SpringBoot-Naukari-S3-APP

# MySQL configuration (Local)
spring.datasource.url=jdbc:mysql://localhost:3306/naukari_db?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=Akola@123

# MySQL configuration (AWS RDS)
# spring.datasource.url=jdbc:mysql://<RDS_ENDPOINT>:3306/naukari_db?useSSL=false&serverTimezone=UTC
# spring.datasource.username=<RDS_USERNAME>
# spring.datasource.password=<RDS_PASSWORD>

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

# AWS S3 configuration
aws.access-key=YOUR_ACCESS_KEY
aws.secret-key=YOUR_SECRET_KEY
aws.s3.region=ap-south-1
aws.s3.bucket-name=naukari-bucket-12345
aws.s3.presigned-url.expiry-minutes=10

---

Entities:
---------
1) Candidate
   - id (Long) : Primary Key
   - firstName (String)
   - lastName (String)
   - email (String)
   - phone (String)
   - totalYearsOfExperience (Double) : e.g., 3.5 years
   - currentCTC (Double) : current CTC in lakhs
   - expectedCTC (Double) : expected CTC in lakhs
   - servingNoticePeriod (Boolean) : true if serving notice
   - lastWorkingDay (LocalDate) : optional, relevant if serving notice
   - fileName (String) : original resume filename
   - s3Key (String) : S3 object key
   - fileType (String) : MIME type of resume (e.g., application/pdf)
   - uploadDate (LocalDate) : upload date
   - resumeUrl (String) : Pre-signed S3 URL for resume download
       * Stored as @Lob and columnDefinition="TEXT" to handle long URLs safely.

---

Repositories:
-------------
- ICandidateRepository extends JpaRepository<Candidate, Long>
- Custom methods:
  * Optional<Candidate> findByEmail(String email)
  * boolean existsByEmail(String email)

---

Service Layer: NaukariPortalService
-----------------------------------
1) uploadCandidateResume(Candidate candidate, MultipartFile resume)
   - Validates candidate & resume
   - Checks duplicate email
   - Generates unique S3 key
   - Uploads file to S3 with AES256 encryption
   - Generates pre-signed URL
   - Saves candidate metadata in DB
   - Returns saved Candidate

2) fetchAllCandidates()
   - Returns all candidates from the DB

3) downloadResumeUrl(String emailId)
   - Validates emailId
   - Checks if candidate exists
   - Generates pre-signed URL for downloading resume
   - Returns the URL

---

Controller Layer:
-----------------
1) RecruiterRestController
   - Base URL: /recruiter
   - GET /recruiter/candidates : Fetch all candidates
   - GET /recruiter/candidate?email={email} : Fetch candidate by email & generate resume URL

2) CandidateRestController (Optional)
   - Base URL: /candidate
   - POST /candidate/upload : Upload candidate resume

---

Exception Handling:
-------------------
- CandidateAlreadyExistException
- CandidateNotFoundException
- ResumeUploadException
- ResumeAccessException
- EmailNotNullException

---

AWS S3 Integration Notes:
-------------------------
- S3 Bucket: naukari-bucket-12345
- Files stored under folder: "resumes/"
- AES256 server-side encryption enabled
- Pre-signed URLs generated using S3Presigner
- Expiry time configurable (default 10 minutes)

---

MySQL Notes:
------------
1) Local MySQL:
   - Database: naukari_db
   - Username: root
   - Password: Akola@123
   - Port: 3306

2) AWS RDS MySQL:
   - Create RDS MySQL instance
   - Set DB name, username, and password
   - Use RDS endpoint in spring.datasource.url
   - Security group must allow inbound traffic from your IP
