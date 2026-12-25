import React,{useState,useRef} from 'react';
import {Header} from './students';
const initial={studentName:'',rollNumber:'',email:'',department:'',gender:''};
const fields={studentName:'Student name',rollNumber:'Roll number',email:'Email',department:'Department',gender:'Gender'};
function StudentRegistrationForm({controlled}){
  const [values,setValues]=useState(initial);
  const [errors,setErrors]=useState({});
  const [student,setStudent]=useState(null);
  const form=useRef(null);
  function submit(event){
    event.preventDefault();
    const data=controlled ? values : Object.fromEntries(new FormData(form.current));
    const nextErrors={};
    for (const key of Object.keys(fields)) if (!data[key]?.trim()) nextErrors[key]='Required';
    if (data.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(data.email)) nextErrors.email='Enter a valid email';
    if (data.rollNumber && !/^[A-Z0-9-]{4,20}$/i.test(data.rollNumber)) nextErrors.rollNumber='Use 4–20 letters, digits or hyphens';
    setErrors(nextErrors);
    setStudent(Object.keys(nextErrors).length ? null : data);
  }
  return <section><h2>{controlled?'Controlled form':'Uncontrolled form'}</h2><form ref={form} noValidate onSubmit={submit}>
    {Object.entries(fields).map(([key,label]) => <label key={key}>{label}
      <input name={key} type={key==='email'?'email':'text'} aria-invalid={Boolean(errors[key])}
        {...(controlled?{value:values[key],onChange:event => setValues({...values,[key]:event.target.value})}:{})}/>
      {errors[key] && <small role="alert">{errors[key]}</small>}</label>)}<button>Register</button></form>
    {student && <dl>{Object.entries(fields).map(([key,label]) => <React.Fragment key={key}><dt>{label}</dt><dd>{student[key]}</dd></React.Fragment>)}</dl>}</section>;
}
export default function App(){return <><Header/><StudentRegistrationForm controlled/><StudentRegistrationForm controlled={false}/></>;}
