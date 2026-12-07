# Certify – Hiring Portal (Spring Boot)

Your original Certify project, kept in your style (Spring Boot + Thymeleaf + JPA + MySQL, `style.css`, `script.js`),
with the features of the TrueCert portal added.

## Run
1. Create nothing by hand: Hibernate creates/updates the tables (`spring.jpa.hibernate.ddl-auto=update`).
2. Check the MySQL user/password in `src/main/resources/application.properties`.
3. `./mvnw spring-boot:run` then open http://localhost:8082
4. Admin panel: http://localhost:8082/admin  (user `admin`, password `admin123` – change both in `application.properties`).
5. Demo candidates (only when the tables are empty): `demo1@example.com` … password `demo123`.
   Turn the sample data off with `certify.seed-demo-data=false`.

## What was added
- Welcome pop-up on the login page, then login/register, then Home
- One combined registration form (no Candidate ID box, the server numbers candidates)
- Resume upload (PDF/DOCX/TXT, 5 MB) with skill matching inside the resume text
- Certificate verification by credential ID (VERIFIED / PENDING / REJECTED) + admin approve/reject
- Score out of 100: qualification 25, skills 30, experience 20, certificates 15, resume/profile 10 (`logic/ScoreCalculator.java`)
- Ranking per job and shortlist = number of vacancies (`openings`) of the job
- Candidate pages: Home, My Score, Certificates, Job Posts (Apply), Profile (edit + resume)
- Admin pages: Dashboard, Jobs (add/delete), Candidates (+ detail), Ranking, Events & News
- Events and company news on the candidate Home page
- Animated background, dark/light toggle kept, toast messages, mobile menu

## Problems fixed in the original
- Admin pages had no protection and `/loginadmin` accepted anything → now a real admin login + guard
- Passwords were saved as plain text → BCrypt hashes (old accounts are upgraded at their next login)
- Login only showed a page → now a session; pages like Home/Profile need a login
- Typed IDs for candidates/jobs → server picks max+1 (see "Database" below)
- `success.html`/`login.html` pages replaced by redirects with toast messages
- Duplicate emails are rejected; inputs are validated

## Database notes
- New columns/tables are added automatically. Old rows keep working (new columns are nullable).
- Your old tables have non-auto-increment ids, so the code uses `MAX(id)+1`. For a real project, switch the ids to
  `@GeneratedValue(strategy = GenerationType.IDENTITY)` on a fresh database.
- Where the company's own database plugs in: the `Repository` interfaces and the `service` package; certificate checks
  in `logic/CertificateVerifier.java`; resume storage in `service/ResumeService.java`; demo data in `config/DataSeeder.java`.

## Not done yet (for a production system)
- CSRF protection (add Spring Security), admin accounts in the database, cloud storage for resumes, e-mail notifications.

## Tests
`src/test/.../logic` has unit tests for the score, certificate check and resume reader (`./mvnw test`).
