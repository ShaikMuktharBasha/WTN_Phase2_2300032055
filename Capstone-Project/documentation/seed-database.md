# Database initialization and sample records

Run database/00-schemas.sql as a MySQL administrator. Each service connects through its own account with access to its schema alone. Compose creates those accounts through database/10-accounts.sh.

Spring Data JPA creates the tables and same-schema foreign keys at startup. Docker keeps the database files in a named volume. The opt-in demo seed populates an administrator, lecturer Asha Patel, semester-1 student Diya Rao, Computer Science and Programming Fundamentals. Turn demo seeding on only on an empty local database and set all three demo emails and the password together. Seed references assume the first faculty member and department receive ID 1.

Use the Postman workflow or documentation/smoke.py to add a separate set of linked records, including an enrollment, two attendance entries and a published assessment. Keep Docker volumes for subsequent runs.
