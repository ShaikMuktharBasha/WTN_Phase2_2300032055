import React from 'react';
import {students} from './students';
function Welcome({student}) {
  return <section><h1>Welcome, {student.studentName}</h1><p>Student {student.studentId} · {student.department}</p></section>;
}
export default function App() { return <Welcome student={students[0]}/>; }
