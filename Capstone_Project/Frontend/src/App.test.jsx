import {afterEach,expect,test,vi} from 'vitest';
import {cleanup,fireEvent,render,screen} from '@testing-library/react';
import {MemoryRouter} from 'react-router-dom';
import {App} from './App';
import {api} from './api';

afterEach(()=>{cleanup();vi.restoreAllMocks();});

test('redirects an anonymous user and submits validated credentials to the API',async ()=>{
  vi.spyOn(api,'get').mockImplementation(url=>{
    if(url==='/auth/me')return Promise.reject({response:{status:401}});
    return Promise.resolve({data:[]});
  });
  const send=vi.spyOn(api,'post').mockResolvedValue({data:{email:'student@example.edu',role:'STUDENT'}});
  render(<MemoryRouter initialEntries={['/enrollment']} future={{v7_startTransition:true,v7_relativeSplatPath:true}}><App/></MemoryRouter>);
  await screen.findByRole('heading',{name:'Sign in'});
  const email=screen.getByLabelText('Email');
  fireEvent.change(email,{target:{value:'invalid'}});
  expect(email.validity.typeMismatch).toBe(true);
  expect(send).not.toHaveBeenCalled();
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
