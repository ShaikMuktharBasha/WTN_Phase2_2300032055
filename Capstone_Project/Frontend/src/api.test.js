import {afterEach,expect,test,vi} from 'vitest';
import axios from 'axios';
import {api} from './api';

afterEach(()=>{
  vi.useRealTimers();
  vi.unstubAllGlobals();
});

test('waits for Render before sending either of two simultaneous hosted requests',async ()=>{
  vi.useFakeTimers();
  vi.stubGlobal('location',new URL('https://wtn-student-portal-2300032055.vercel.app/login'));
  const health=vi.fn().mockRejectedValueOnce(new TypeError('Render is starting')).mockResolvedValue({
    ok:true,json:async()=>({status:'UP'}),
  });
  vi.stubGlobal('fetch',health);
  const adapter=vi.fn(async config=>({data:{},status:200,headers:{},config}));

  const identity=api.get('/auth/me',{adapter});
  const login=api.post('/auth/login',{}, {adapter});
  await vi.advanceTimersByTimeAsync(0);
  expect(health).toHaveBeenCalledTimes(1);
  expect(adapter).not.toHaveBeenCalled();
  await vi.advanceTimersByTimeAsync(2000);
  await Promise.all([identity,login]);
  expect(health).toHaveBeenCalledTimes(2);
  expect(adapter).toHaveBeenCalledTimes(2);
});

test('retries a read after a proxy failure and leaves writes for the user to retry',async ()=>{
  vi.stubGlobal('location',new URL('https://wtn-student-portal-2300032055.vercel.app/login'));
  const health=vi.fn().mockResolvedValue({ok:true,json:async()=>({status:'UP'})});
  vi.stubGlobal('fetch',health);
  const failure=config=>new axios.AxiosError('Bad Gateway',undefined,config,undefined,{status:502});
  const read=vi.fn().mockImplementationOnce(async config=>{throw failure(config);})
    .mockImplementationOnce(async config=>({data:{},status:200,headers:{},config}));
  const write=vi.fn(async config=>{throw failure(config);});

  await expect(api.get('/auth/me',{adapter:read})).resolves.toMatchObject({status:200});
  await expect(api.post('/auth/login',{}, {adapter:write})).rejects.toMatchObject({response:{status:502}});
  expect(read).toHaveBeenCalledTimes(2);
  expect(write).toHaveBeenCalledTimes(1);
});
