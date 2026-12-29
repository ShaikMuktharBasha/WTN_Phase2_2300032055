import React,{createContext,useContext,useState} from 'react';
import {BrowserRouter,Routes,Route,Link,Navigate,Outlet,useParams} from 'react-router-dom';
import {Header,StudentList,CourseList,StudentCard,students} from './students';
const AuthContext=createContext(null);
function AuthProvider({children}){
  const [signedIn,setSignedIn]=useState(false);
  return <AuthContext.Provider value={{signedIn,setSignedIn}}>{children}</AuthContext.Provider>;
}
function Layout(){
  const {signedIn,setSignedIn}=useContext(AuthContext);
  return <><Header><nav><Link to="/">Home</Link><Link to="/students">Students</Link><Link to="/courses">Courses</Link><Link to="/about">About</Link>
    <Link to="/dashboard">Dashboard</Link><button onClick={() => setSignedIn(!signedIn)}>{signedIn?'Sign out':'Sign in'}</button></nav></Header><Outlet/></>;
}
function Authenticated(){
  return useContext(AuthContext).signedIn ? <Outlet/> : <Navigate to="/sign-in" replace/>;
}
function SignIn(){
  const {signedIn,setSignedIn}=useContext(AuthContext);
  return signedIn ? <Navigate to="/dashboard" replace/> : <section><h2>Sign in for the routing demonstration</h2><button onClick={() => setSignedIn(true)}>Start demo session</button></section>;
}

function StudentLinks(){
  return <><nav>{students.map(student => <Link key={student.studentId} to={String(student.studentId)}>{student.studentName}</Link>)}</nav><Outlet/></>;
}
function StudentRoute(){
  const {id}=useParams();
  const student=students.find(record => String(record.studentId)===id);
  return student ? <StudentCard student={student}/> : <p>Student not found.</p>;
}

export default function App(){return <AuthProvider><BrowserRouter><Routes><Route element={<Layout/>}>
  <Route index element={<p>Explore student resources and courses.</p>}/>
  <Route path="students" element={<StudentLinks/>}><Route index element={<StudentList/>}/><Route path=":id" element={<StudentRoute/>}/></Route>
  <Route path="courses" element={<CourseList/>}/><Route path="about" element={<p>Wipro TalentNext routing practical.</p>}/>
  <Route path="sign-in" element={<SignIn/>}/>
  <Route element={<Authenticated/>}><Route path="dashboard" element={<h2>Student dashboard</h2>}/></Route>
  <Route path="*" element={<p>Page not found</p>}/></Route></Routes></BrowserRouter></AuthProvider>;}
