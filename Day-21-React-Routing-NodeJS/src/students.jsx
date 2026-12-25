import React from 'react';
export const students = [
  {studentId:1,studentName:'Diya Rao',department:'Computing',marks:87},
  {studentId:2,studentName:'Asha Patel',department:'Engineering',marks:76},
  {studentId:3,studentName:'Isha Banerjee',department:'Computing',marks:91},
  {studentId:4,studentName:'Ravi Singh',department:'Mathematics',marks:68},
  {studentId:5,studentName:'Noor Ahmed',department:'Engineering',marks:82},
];
export const courses = ['Programming', 'Engineering Design', 'Linear Algebra'];
export function Header({children}) { return <header><h1>Student Management</h1>{children}</header>; }
export function Footer() { return <footer>Wipro TalentNext practical</footer>; }
export function StudentDetails({student}) {
  return <dl><dt>ID</dt><dd>{student.studentId}</dd><dt>Department</dt><dd>{student.department}</dd><dt>Marks</dt><dd>{student.marks}</dd></dl>;
}
export function StudentCard({student}) {
  return <article><h3>{student.studentName}</h3><StudentDetails student={student}/></article>;
}
export function StudentList({records=students}) {
  return records.length ? <section className="cards">{records.map(student => <StudentCard key={student.studentId} student={student}/>)}</section> : <p>No matching students.</p>;
}
export function CourseList() { return <ul>{courses.map(course => <li key={course}>{course}</li>)}</ul>; }
