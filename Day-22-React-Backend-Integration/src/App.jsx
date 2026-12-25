import React,{useEffect,useState} from 'react';
import {Header,Footer} from './students';
const emptyForm={studentName:'',department:'',email:'',marks:''};
const fields=[['studentName','Student name','text'],['department','Department','text'],['email','Email','email'],['marks','Marks','number']];
async function request(path='', options={}){
  const response=await fetch('/students-api/students'+path,options);
  if (!response.ok) {
    const body=await response.json().catch(() => null);
    throw new Error(body?.message || 'Request failed (HTTP '+response.status+')');
  }
  return response.status===204 ? null : response.json();
}
export default function App(){
  const [records,setRecords]=useState([]);
  const [loading,setLoading]=useState(true);
  const [busy,setBusy]=useState(false);
  const [error,setError]=useState('');
  const [notice,setNotice]=useState('');
  const [query,setQuery]=useState('');
  const [form,setForm]=useState(emptyForm);
  const [editing,setEditing]=useState(null);
  const [sort,setSort]=useState('studentName');
  async function refresh(){
    setLoading(true);setError('');
    try {setRecords(await request());}
    catch (failure){setError(failure.message);}
    finally {setLoading(false);}
  }
  useEffect(() => {refresh();},[]);
  function reset(){setEditing(null);setForm(emptyForm);}
  async function submit(event){
    event.preventDefault();setBusy(true);setError('');setNotice('');
    try {
      await request(editing===null?'':'/'+editing,{method:editing===null?'POST':'PUT',
        headers:{'Content-Type':'application/json'},body:JSON.stringify({...form,marks:Number(form.marks)})});
      setNotice(editing===null?'Student registered.':'Student updated.');reset();await refresh();
    } catch (failure){setError(failure.message);}
    finally {setBusy(false);}
  }
  async function remove(student){
    if (!window.confirm('Delete '+student.studentName+'?')) return;
    setBusy(true);setError('');setNotice('');
    try {await request('/'+student.studentId,{method:'DELETE'});if(editing===student.studentId)reset();setNotice('Student deleted.');await refresh();}
    catch (failure){setError(failure.message);}
    finally {setBusy(false);}
  }
  const needle=query.trim().toLowerCase();
  const visible=records.filter(student => [student.studentName,student.department,student.email].some(value => value.toLowerCase().includes(needle)))
    .sort((a,b) => sort==='marks' ? b.marks-a.marks : a[sort].localeCompare(b[sort]));
  return <><Header/><div className="workspace"><section><h2>{editing===null?'Register student':'Edit student'}</h2>
    <form onSubmit={submit}>{fields.map(([key,label,type]) => <label key={key}>{label}<input required type={type}
      min={type==='number'?0:undefined} max={type==='number'?100:undefined} value={form[key]}
      onChange={event=>setForm({...form,[key]:event.target.value})}/></label>)}
      <button disabled={busy}>{editing===null?'Register':'Save changes'}</button> {editing!==null && <button type="button" onClick={reset}>Cancel</button>}</form></section>
    <section><h2>Student directory</h2><label>Search<input value={query} onChange={event => setQuery(event.target.value)}/></label>
      <label>Sort<select value={sort} onChange={event => setSort(event.target.value)}><option value="studentName">Name</option><option value="department">Department</option><option value="marks">Highest marks</option></select></label>
      {error && <p role="alert">{error} <button onClick={refresh}>Reload</button></p>}{notice && <p role="status">{notice}</p>}
      {loading ? <p role="status">Loading students…</p> : visible.length===0 ? <p>No matching students.</p> :
      <div className="table"><table><thead><tr><th>Name</th><th>Department</th><th>Email</th><th>Marks</th><th>Actions</th></tr></thead>
      <tbody>{visible.map(student => <tr key={student.studentId}><td>{student.studentName}</td><td>{student.department}</td><td>{student.email}</td><td>{student.marks}</td>
        <td><button disabled={busy} onClick={() => {setEditing(student.studentId);setForm(student);}}>Edit</button> <button disabled={busy} onClick={() => remove(student)}>Delete</button></td></tr>)}</tbody></table></div>}</section></div><Footer/></>;
}
