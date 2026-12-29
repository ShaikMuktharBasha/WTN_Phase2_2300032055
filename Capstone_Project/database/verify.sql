-- Run as a local administrator after the demo or smoke test.
SELECT id, roll_number, student_name, department_id, semester FROM studentdb.students ORDER BY id;
SELECT id, name, faculty_id, capacity FROM coursedb.courses ORDER BY id;
SELECT student_id, course_id, active, enrolled_at FROM coursedb.enrollments ORDER BY id;
SELECT course_id, status, COUNT(*) AS sessions FROM attendancedb.attendance GROUP BY course_id, status;
SELECT student_id, course_code, semester, total, grade, published FROM resultdb.examination_results ORDER BY id;
SELECT type, COUNT(*) AS delivered FROM resultdb.notifications GROUP BY type ORDER BY type;
