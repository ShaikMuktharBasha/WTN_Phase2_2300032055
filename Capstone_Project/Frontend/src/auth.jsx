import {createContext,useContext,useEffect,useState} from 'react';
import {ArrowLeft,BookOpen,CalendarCheck,ShieldCheck} from 'lucide-react';
import {Link,Navigate,Outlet,useLocation,useNavigate} from 'react-router-dom';
import {Brand} from './brand';
import {GoogleSignIn} from './google';
import {api,errorMessage} from './api';
import {Editor,Field,Page,Panel,Remote,options,useApi,useToast} from './ui';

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
      if(error.response?.status===401 && !['/auth/login','/auth/register','/auth/register/staff','/auth/me','/auth/google','/auth/google/challenge'].includes(error.config?.url)){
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

function Gate({title,prompt,to,link,children,registration=false,headingAction}){
  return <main className={registration?'entry entry-registration':'entry'}>
    <aside className="entry-brand">
      <Brand/>
      <div className="entry-story">
        <h2>Your academic workspace</h2>
        <p>Course activity, academic records, and reporting for your role.</p>
        <ul className="entry-benefits">
          <li><BookOpen size={20} aria-hidden="true"/> Course enrollment and rosters</li>
          <li><CalendarCheck size={20} aria-hidden="true"/> Attendance and semester results</li>
          <li><ShieldCheck size={20} aria-hidden="true"/> Role-based access</li>
        </ul>
      </div>
    </aside>
    <section className="entry-form">
      <Link className="entry-home" to="/"><ArrowLeft size={16} aria-hidden="true"/> Portal home</Link>
      <div className="entry-card">
        <div className="entry-heading"><h1>{title}</h1>{headingAction}</div>{children}{link&&<p className="entry-switch">{prompt} <Link to={to}>{link}</Link></p>}
      </div>
    </section>
  </main>;
}

export function Login(){
  const {user,login,googleLogin}=useAuth();
  const location=useLocation();
  if(user)return <Navigate to={user.profileRequired?'/complete-profile':location.state?.from||'/dashboard'} replace/>;
  return <Gate title="Sign in" prompt="New here?" to="/register" link="Create an account">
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
const staffRoles=[{value:'ADMIN',label:'Admin'},{value:'FACULTY',label:'Faculty'}];
const signupRoles=[{value:'STUDENT',label:'Student'},...staffRoles];
const emailField={name:'email',label:'Email',type:'email',maxLength:254,autoComplete:'email'};
const newPassword={name:'password',label:'Password',type:'password',minLength:10,maxLength:72,autoComplete:'new-password'};
const staffFields=[emailField,{name:'code',label:'Invitation code',minLength:32,maxLength:32,autoComplete:'off'},newPassword];

export function Register(){
  const {user}=useAuth();
  const [role,setRole]=useState('STUDENT');
  const departments=useApi(role==='ADMIN'?null:'/departments/catalogue');
  const navigate=useNavigate();
  const toast=useToast();
  if(user?.profileRequired)return <Navigate to="/complete-profile" replace/>;

  async function finish(path,input){
    await api.post(path,input);
    toast('Account created. You can sign in now.');
    navigate('/login',{replace:true});
  }

  function form(data){
    if(role==='STUDENT'){
      return <Editor key={role} fields={[...studentFields(data),newPassword]} initial={{semester:1}}
        label="Create account" submit={({password,...profile})=>finish('/auth/register',{profile,password})}/>;
    }
    const facultyFields=role==='FACULTY'?[
      {name:'name',label:'Full name',maxLength:100},
      {name:'designation',label:'Designation',maxLength:100},
      {name:'departmentId',label:'Department',type:'number',options:options(data)},
    ]:[];
    return <>
      <p className="registration-note">Use the invitation code and email provided by a portal administrator.</p>
      <Editor key={role} fields={[...staffFields,...facultyFields]} label="Create account"
        submit={({email,code,password,name,designation,departmentId})=>
          finish('/auth/register/staff',{email,code,password,role,
            facultyProfile:role==='FACULTY'?{name,designation,departmentId}:undefined})}/>
    </>;
  }

  return <Gate registration title="Register" prompt="Already registered?" to="/login" link="Sign in"
    headingAction={<Field field={{name:'role',label:'Role',options:signupRoles}} value={role}
      onChange={next=>{if(next)setRole(next);}}/>}>
    {role==='ADMIN'?form():<Remote resource={departments}>{form}</Remote>}
  </Gate>;
}

export function StaffInvitationPage(){
  const [invite,setInvite]=useState(null);
  const toast=useToast();

  async function copyCode(){
    try {
      await navigator.clipboard.writeText(invite.code);
      toast('Invitation code copied.');
    } catch { toast('Select and copy the invitation code shown on the page.'); }
  }

  return <Page title="Staff invitations" description="Invite an Admin or Faculty member to create an account.">
    <Panel title="Create a one-time invitation">
      <Editor fields={[emailField,{name:'role',label:'Role',options:staffRoles}]}
        label="Generate invitation" submit={async input=>{
          const {data}=await api.post('/auth/staff-invitations',input);
          setInvite(data);
        }}/>
    </Panel>
    {invite&&<Panel title="Invitation ready">
      <p>Share this code privately with <strong>{invite.email}</strong>. It expires {new Date(invite.expiresAt).toLocaleString()}.</p>
      <div className="actions mt-4">
        <label className="field">Invitation code<input readOnly value={invite.code}/></label>
        <button type="button" className="secondary" onClick={copyCode}>Copy code</button>
      </div>
    </Panel>}
  </Page>;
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
