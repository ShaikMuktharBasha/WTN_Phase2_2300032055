import {createContext,useContext,useEffect,useState} from 'react';
import {Link,Navigate,Outlet,useLocation,useNavigate} from 'react-router-dom';
import {Brand} from './brand';
import {GoogleSignIn} from './google';
import {api,errorMessage} from './api';
import {Editor,Remote,options,useApi,useToast} from './ui';

const Auth=createContext(null);
export const useAuth=()=>useContext(Auth);

export function AuthProvider({children}){
  const [session,setSession]=useState({loading:true,user:null,error:false});
  const [attempt,setAttempt]=useState(0);
  useEffect(()=>{
    const controller=new AbortController();
    api.get('/auth/me',{signal:controller.signal}).then(({data})=>{
      if(!controller.signal.aborted)setSession(current=>current.loading?{loading:false,user:data,error:false}:current);
    }).catch(error=>{
      if(!controller.signal.aborted)setSession(current=>current.loading?{loading:false,user:null,error:error.response?.status!==401}:current);
    });
    return ()=>controller.abort();
  },[attempt]);
  useEffect(()=>{
    const id=api.interceptors.response.use(response=>response,error=>{
      if(error.response?.status===401 && !['/auth/login','/auth/register','/auth/me','/auth/google','/auth/google/challenge'].includes(error.config?.url)){
        setSession({loading:false,user:null,error:false});
      }
      return Promise.reject(error);
    });
    return ()=>api.interceptors.response.eject(id);
  },[]);
  const login=async input=>{
    const {data}=await api.post('/auth/login',input);
    setSession({loading:false,user:data,error:false});
  };
  const googleLogin=async (credential,password)=>{
    const {data,status}=await api.post('/auth/google',{credential,password});
    if(status===202)return false;
    setSession({loading:false,user:data,error:false});
    return true;
  };
  const completeGoogleProfile=async profile=>{
    const {data}=await api.post('/auth/google/profile',profile);
    setSession({loading:false,user:data,error:false});
  };
  const logout=async ()=>{
    await api.post('/auth/logout');
    setSession({loading:false,user:null,error:false});
  };
  return <Auth.Provider value={{...session,login,googleLogin,completeGoogleProfile,logout,retry:()=>{setSession({loading:true,user:null,error:false});setAttempt(value=>value+1);}}}>{children}</Auth.Provider>;
}

export function Guard({allow,onboarding=false}){
  const {loading,user,error,retry}=useAuth();
  const location=useLocation();
  if(loading)return <div className="state" role="status">Checking session…</div>;
  if(error)return <div className="state error" role="alert">Could not check your session. <button onClick={retry}>Try again</button></div>;
  if(!user)return <Navigate to="/login" state={{from:location.pathname}} replace/>;
  if(user.profileRequired)return onboarding?<Outlet/>:<Navigate to="/complete-profile" replace/>;
  if(onboarding)return <Navigate to="/dashboard" replace/>;
  return !allow || allow.includes(user.role)?<Outlet/>:<Navigate to="/unauthorized" replace/>;
}

function Gate({title,prompt,to,link,children,registration=false}){
  return <main className={registration?'entry entry-registration':'entry'}>
    <aside className="entry-brand">
      <Brand/>
      <div className="entry-story">
        <h2>Make the most of<br/><em>your semester.</em></h2>
      </div>
    </aside>
    <section className="entry-form">
      <Link className="entry-home" to="/"><span aria-hidden="true">←</span> Portal home</Link>
      <div className="entry-card">
        <h1>{title}</h1>{children}{link&&<p className="entry-switch">{prompt} <Link to={to}>{link}</Link></p>}
      </div>
    </section>
  </main>;
}

export function Login(){
  const {user,login,googleLogin}=useAuth();
  const location=useLocation();
  if(user)return <Navigate to={user.profileRequired?'/complete-profile':location.state?.from||'/dashboard'} replace/>;
  return <Gate title="Sign in" prompt="New student?" to="/register" link="Create an account">
    <Editor fields={[{name:'email',label:'Email',type:'email',autoComplete:'username'},{name:'password',label:'Password',type:'password',maxLength:72,autoComplete:'current-password'}]}
      submit={login} label="Sign in"/>
    <GoogleSignIn onSignIn={googleLogin}/>
  </Gate>;
}

export const studentFields=departments=>[
  {name:'studentName',label:'Full name',maxLength:100},
  {name:'rollNumber',label:'Roll number',pattern:'[A-Za-z0-9\\-]{4,24}',help:'4–24 letters, digits or hyphens'},
  {name:'email',label:'Email',type:'email',maxLength:254},
  {name:'gender',label:'Gender',options:['Female','Male','Non-binary','Prefer not to say'].map(value=>({label:value,value}))},
  {name:'departmentId',label:'Department',type:'number',options:options(departments)},
  {name:'semester',label:'Semester',type:'number',min:1,max:12},
  {name:'phone',label:'Phone',type:'tel',maxLength:25,required:false},
  {name:'address',label:'Address',type:'textarea',maxLength:255,required:false},
];
export function Register(){
  const {user}=useAuth();
  const departments=useApi('/departments/catalogue');
  const navigate=useNavigate();
  const toast=useToast();
  if(user?.profileRequired)return <Navigate to="/complete-profile" replace/>;
  return <Gate registration title="Student registration" prompt="Already registered?" to="/login" link="Sign in">
    <Remote resource={departments}>{data=><Editor fields={[...studentFields(data),{name:'password',label:'Password',type:'password',minLength:10,maxLength:72,autoComplete:'new-password'}]}
      initial={{semester:1}} label="Create account" submit={async ({password,...profile})=>{
        await api.post('/auth/register',{profile,password});
        toast('Account created. You can sign in now.');
        navigate('/login',{replace:true});
      }}/>}</Remote>
  </Gate>;
}

export function CompleteProfile(){
  const {user,completeGoogleProfile,logout}=useAuth();
  const departments=useApi('/departments/catalogue');
  const navigate=useNavigate();
  const toast=useToast();

  async function signOut(){
    try {
      await logout();
      navigate('/login',{replace:true});
    } catch(error) { toast(errorMessage(error)); }
  }

  return <Gate registration title="Complete your profile">
    <Remote resource={departments}>{data=><Editor
      fields={studentFields(data).map(field=>field.name==='email'?{...field,disabled:true}:field)}
      initial={{email:user.email,semester:1}} label="Save profile"
      submit={async profile=>{
        await completeGoogleProfile(profile);
        toast('Your student profile is ready.');
        navigate('/dashboard',{replace:true});
      }}/>}</Remote>
    <button type="button" className="quiet mt-2" onClick={signOut}>Sign out</button>
  </Gate>;
}
