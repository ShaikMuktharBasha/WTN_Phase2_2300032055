import React, {useState} from 'react';
import {Header, StudentList, students} from './students';
export default function App() {
  const [count,setCount]=useState(0);
  const [query,setQuery]=useState('');
  const [marks,setMarks]=useState(['','','']);
  const complete=marks.every(mark => mark !== '' && Number(mark)>=0 && Number(mark)<=100);
  const total=marks.reduce((sum, mark) => sum+Number(mark),0);
  const average=total/marks.length;
  return <><Header/><section><h2>Counter</h2><button onClick={() => setCount(count+1)}>Count {count}</button></section>
    <section><h2>Marks calculator</h2>{marks.map((mark,i) => <label key={i}>Subject {i+1}<input type="number" min="0" max="100" value={mark}
      onChange={event => setMarks(marks.map((value,index) => index===i ? event.target.value : value))}/></label>)}
      <output>{complete ? 'Total: '+total+', average: '+average.toFixed(2)+', '+(average>=40?'Pass':'Fail') : 'Enter each mark from 0 to 100.'}</output></section>
    <label>Search students<input value={query} onChange={event => setQuery(event.target.value)}/></label>
    <StudentList records={students.filter(student => student.studentName.toLowerCase().includes(query.trim().toLowerCase()))}/></>;
}
