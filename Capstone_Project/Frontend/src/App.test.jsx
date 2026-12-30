import {afterEach,expect,test,vi} from 'vitest';
import {act,cleanup,fireEvent,render,screen,waitFor,within} from '@testing-library/react';
import {MemoryRouter} from 'react-router-dom';
import {App} from './App';
import {api} from './api';

afterEach(()=>{cleanup();vi.restoreAllMocks();});

test('redirects an anonymous user and submits validated credentials to the API',async ()=>{
  vi.spyOn(api,'get').mockImplementation(url=>{
    if(url==='/auth/me')return Promise.reject({response:{status:401}});
    return Promise.resolve({data:[]});
  });
  const send=vi.spyOn(api,'post').mockImplementation(url=>Promise.resolve(url.endsWith('/challenge')
    ?{status:204}:{data:{email:'student@example.edu',role:'STUDENT'}}));
  render(<MemoryRouter initialEntries={['/enrollment']} future={{v7_startTransition:true,v7_relativeSplatPath:true}}><App/></MemoryRouter>);
  await screen.findByRole('heading',{name:'Sign in'});
  const email=screen.getByLabelText('Email');
  fireEvent.change(email,{target:{value:'invalid'}});
  expect(email.validity.typeMismatch).toBe(true);
  expect(send).not.toHaveBeenCalledWith('/auth/login',expect.anything());
  fireEvent.change(email,{target:{value:'student@example.edu'}});
  fireEvent.change(screen.getByLabelText('Password'),{target:{value:'DemoPassword1!'}});
  fireEvent.click(screen.getByRole('button',{name:'Sign in'}));
  await screen.findByRole('heading',{name:'Course enrollment'});
  expect(send).toHaveBeenCalledWith('/auth/login',{email:'student@example.edu',password:'DemoPassword1!'});
});

test('blocks the student route to administrative pages',async ()=>{
  vi.spyOn(api,'get').mockResolvedValue({data:{email:'student@example.edu',role:'STUDENT'}});
  render(<MemoryRouter initialEntries={['/faculty']} future={{v7_startTransition:true,v7_relativeSplatPath:true}}><App/></MemoryRouter>);
  expect(await screen.findByRole('heading',{name:'Access denied'})).toBeTruthy();
});

test('shows required registration fields and a department from the API',async ()=>{
  vi.spyOn(api,'get').mockImplementation(url=>url==='/departments/catalogue'
    ?Promise.resolve({data:[{id:1,name:'Computer Science'}]}):Promise.reject({response:{status:401}}));
  render(<MemoryRouter initialEntries={['/register']} future={{v7_startTransition:true,v7_relativeSplatPath:true}}><App/></MemoryRouter>);
  expect((await screen.findByLabelText('Full name')).required).toBe(true);
  expect(screen.getByRole('option',{name:'Computer Science'}).value).toBe('1');
  expect(screen.getByLabelText('Password').minLength).toBe(10);
  const roll=screen.getByRole('textbox',{name:'Roll number'});
  fireEvent.change(roll,{target:{value:'!bad'}});
  expect(roll.validity.patternMismatch).toBe(true);
  fireEvent.change(roll,{target:{value:'CS-1001'}});
  expect(roll.validity.patternMismatch).toBe(false);
});

test('shows the public landing page and links to login and registration',async ()=>{
  vi.spyOn(api,'get').mockRejectedValue({response:{status:401}});
  render(<MemoryRouter future={{v7_startTransition:true,v7_relativeSplatPath:true}}><App/></MemoryRouter>);
  expect(screen.getByRole('heading',{name:'Academic work in one place.'})).toBeTruthy();
  expect(screen.getByRole('link',{name:'Create an account'}).getAttribute('href')).toBe('/register');
  fireEvent.click(screen.getByRole('link',{name:'Enter the portal'}));
  expect(await screen.findByRole('heading',{name:'Sign in'})).toBeTruthy();
});

test('sends a returning signed-in student from the landing page to the dashboard',async ()=>{
  vi.spyOn(api,'get').mockImplementation(url=>Promise.resolve({data:{
    '/auth/me':{email:'student@example.edu',role:'STUDENT'},
    '/students/me':{studentName:'Demo Student'},
    '/enrollments/me':[],
    '/attendance/me':{overall:{percentage:90,sessions:10},courses:[]},
    '/results/me':{cgpa:8.5,semesters:[]},
  }[url]}));
  render(<MemoryRouter future={{v7_startTransition:true,v7_relativeSplatPath:true}}><App/></MemoryRouter>);
  const nav=screen.getByRole('navigation',{name:'Home navigation'});
  fireEvent.click(await within(nav).findByRole('link',{name:'Open dashboard'}));
  expect(await screen.findByRole('heading',{name:'Student dashboard'})).toBeTruthy();
  expect(await screen.findByText('Welcome, Demo Student.')).toBeTruthy();
});

test('confirms a portal password before linking a first Google sign-in',async ()=>{
  vi.spyOn(api,'get').mockImplementation(url=>Promise.resolve({data:{
    '/students/me':{studentName:'Google Student'},
    '/enrollments/me':[],
    '/attendance/me':{overall:{percentage:0,sessions:0},courses:[]},
    '/results/me':{cgpa:0,semesters:[]},
  }[url]}));
  const send=vi.spyOn(api,'post').mockImplementation((url,body)=>Promise.resolve(
    url.endsWith('/challenge')?{data:{clientId:'test-client',nonce:'test-nonce'}}
      :body.password?{status:200,data:{email:'student@example.edu',role:'STUDENT'}}:{status:202}));
  const initialize=vi.fn();
  vi.stubGlobal('google',{accounts:{id:{initialize,renderButton:vi.fn()}}});
  try {
    render(<MemoryRouter initialEntries={['/login']} future={{v7_startTransition:true,v7_relativeSplatPath:true}}><App/></MemoryRouter>);
    await waitFor(()=>expect(document.querySelector('script[src="https://accounts.google.com/gsi/client"]')).toBeTruthy());
    fireEvent.load(document.querySelector('script[src="https://accounts.google.com/gsi/client"]'));
    await waitFor(()=>expect(initialize).toHaveBeenCalled());
    await act(()=>initialize.mock.calls[0][0].callback({credential:'test-credential'}));
    fireEvent.change(await screen.findByLabelText('Portal password'),{target:{value:'DemoPassword1!'}});
    fireEvent.click(screen.getByRole('button',{name:'Link and sign in'}));
    expect(await screen.findByRole('heading',{name:'Student dashboard'})).toBeTruthy();
    expect(send).toHaveBeenCalledWith('/auth/google',{credential:'test-credential',password:'DemoPassword1!'});
  } finally {
    vi.unstubAllGlobals();
  }
});

test('resumes Google onboarding after reload and completes the profile without a password',async ()=>{
  vi.spyOn(api,'get').mockImplementation(url=>Promise.resolve({data:{
    '/auth/me':{email:'newstudent@gmail.com',role:'STUDENT',profileRequired:true},
    '/departments/catalogue':[{id:1,name:'Computer Science'}],
    '/students/me':{studentName:'New Student'},
    '/enrollments/me':[],
    '/attendance/me':{overall:{percentage:0,sessions:0},courses:[]},
    '/results/me':{cgpa:0,semesters:[]},
  }[url]}));
  const send=vi.spyOn(api,'post').mockResolvedValue({
    data:{email:'newstudent@gmail.com',role:'STUDENT',profileRequired:false},
  });
  render(<MemoryRouter initialEntries={['/enrollment']} future={{v7_startTransition:true,v7_relativeSplatPath:true}}><App/></MemoryRouter>);
  expect(await screen.findByRole('heading',{name:'Complete your profile'})).toBeTruthy();
  const name=await screen.findByLabelText('Full name');
  expect(screen.queryByLabelText(/password/i)).toBeNull();
  expect(screen.getByLabelText('Email').disabled).toBe(true);
  fireEvent.change(name,{target:{value:'New Student'}});
  fireEvent.change(screen.getByLabelText('Roll number'),{target:{value:'GGL-1001'}});
  fireEvent.change(screen.getByLabelText('Gender'),{target:{value:'Prefer not to say'}});
  fireEvent.change(screen.getByLabelText('Department'),{target:{value:'1'}});
  fireEvent.click(screen.getByRole('button',{name:'Save profile'}));
  expect(await screen.findByRole('heading',{name:'Student dashboard'})).toBeTruthy();
  expect(send).toHaveBeenCalledWith('/auth/google/profile',{
    studentName:'New Student',rollNumber:'GGL-1001',email:'newstudent@gmail.com',
    gender:'Prefer not to say',departmentId:1,semester:1,
  });
});


test('allows staff role selection and sends faculty details with the invitation',async ()=>{
  vi.spyOn(api,'get').mockImplementation(url=>url==='/departments/catalogue'
    ?Promise.resolve({data:[{id:1,name:'Computer Science'}]}):Promise.reject({response:{status:401}}));
  const send=vi.spyOn(api,'post').mockResolvedValue({status:201});
  render(<MemoryRouter initialEntries={['/register']} future={{v7_startTransition:true,v7_relativeSplatPath:true}}><App/></MemoryRouter>);
  const role=screen.getByLabelText('Role');
  expect(role.value).toBe('STUDENT');
  expect(screen.getByRole('option',{name:'Admin'})).toBeTruthy();
  fireEvent.change(role,{target:{value:'FACULTY'}});
  const invite=await screen.findByLabelText('Invitation code');
  expect(invite.required).toBe(true);
  const code='a'.repeat(32);
  fireEvent.change(invite,{target:{value:code}});
  fireEvent.change(screen.getByLabelText('Email'),{target:{value:'staff@example.edu'}});
  fireEvent.change(screen.getByLabelText('Password'),{target:{value:'DemoPassword1!'}});
  fireEvent.change(screen.getByLabelText('Full name'),{target:{value:'New Faculty'}});
  fireEvent.change(screen.getByLabelText('Designation'),{target:{value:'Instructor'}});
  fireEvent.change(screen.getByLabelText('Department'),{target:{value:'1'}});
  fireEvent.click(screen.getByRole('button',{name:'Create account'}));
  await screen.findByRole('heading',{name:'Sign in'});
  expect(send).toHaveBeenCalledWith('/auth/register/staff',{
    email:'staff@example.edu',code,password:'DemoPassword1!',role:'FACULTY',
    facultyProfile:{name:'New Faculty',designation:'Instructor',departmentId:1},
  });
});
