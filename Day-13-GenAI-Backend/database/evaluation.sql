SELECT student_id, student_name, department, marks
FROM studentdb.student
WHERE department = 'Computing' AND marks > 70
ORDER BY marks DESC, student_id;

SELECT department, COUNT(*) AS student_count, ROUND(AVG(marks),2) AS average_marks
FROM studentdb.student
GROUP BY department
ORDER BY department;
