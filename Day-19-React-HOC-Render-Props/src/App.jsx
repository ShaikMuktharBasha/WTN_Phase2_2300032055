import React,{useEffect,useState} from 'react';
import {Header,StudentList,CourseList,StudentCard,students} from './students';
export function withLogger(Wrapped){
  function Logged(props){
    useEffect(() => {console.info(Wrapped.name,'rendered',props);},[props]);
    return <Wrapped {...props}/>;
  }
  Logged.displayName='withLogger('+Wrapped.name+')';
  return Logged;
}
const LoggedStudents=withLogger(StudentList);
const LoggedCourses=withLogger(CourseList);
function StudentSelection({render}){
  const [selected,setSelected]=useState(0);
  return <><label>Preview student<select value={selected} onChange={event => setSelected(Number(event.target.value))}>{students.map((student,index) => <option value={index} key={student.studentId}>{student.studentName}</option>)}</select></label>{render(students[selected])}</>;
}
export default function App(){return <><Header/><LoggedStudents/><LoggedCourses/><StudentSelection render={student => <StudentCard student={student}/>}/></>;}
