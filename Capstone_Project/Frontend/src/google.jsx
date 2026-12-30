import {useEffect,useRef,useState} from 'react';
import {api,errorMessage} from './api';
import {Editor} from './ui';

let scriptLoad;
function loadGoogle(){
  if (!scriptLoad) {
    scriptLoad=new Promise((resolve,reject)=>{
      const script=document.createElement('script');
      script.src='https://accounts.google.com/gsi/client';
      script.async=true;
      script.onload=()=>resolve(window.google.accounts.id);
      script.onerror=()=>{
        script.remove();
        scriptLoad=undefined;
        reject(new Error('Google sign-in could not load'));
      };
      document.head.appendChild(script);
    });
  }
  return scriptLoad;
}

export function GoogleSignIn({onSignIn}){
  const button=useRef(null);
  const submit=useRef(onSignIn);
  submit.current=onSignIn;
  const [attempt,setAttempt]=useState(0);
  const [challenge,setChallenge]=useState(null);
  const [linkCredential,setLinkCredential]=useState('');
  const [busy,setBusy]=useState(false);
  const [error,setError]=useState('');

  function retry(){
    setChallenge(null);
    setLinkCredential('');
    setError('');
    setAttempt(current=>current+1);
  }

  useEffect(()=>{
    const controller=new AbortController();
    api.post('/auth/google/challenge',null,{signal:controller.signal})
      .then(({data})=>{
        if (!controller.signal.aborted && data?.clientId && data?.nonce) setChallenge(data);
      }).catch(()=>{
        // Password login remains available if the optional provider is unavailable.
      });
    return ()=>controller.abort();
  },[attempt]);

  useEffect(()=>{
    if (!challenge || linkCredential) return;
    let cancelled=false;
    const container=button.current;
    loadGoogle().then(google=>{
      if (cancelled) return;
      google.initialize({
        client_id:challenge.clientId,
        nonce:challenge.nonce,
        use_fedcm_for_button:true,
        callback:async ({credential})=>{
          if (cancelled || !credential) return;
          setError('');
          setBusy(true);
          try {
            if (!(await submit.current(credential))) setLinkCredential(credential);
          } catch (failure) {
            if (!cancelled) setError(errorMessage(failure));
          } finally {
            if (!cancelled) setBusy(false);
          }
        },
      });
      google.renderButton(container,{theme:'outline',size:'large',text:'continue_with'});
    }).catch(()=>{
      if (!cancelled) setError('Google sign-in could not load.');
    });
    return ()=>{
      cancelled=true;
      container.replaceChildren();
    };
  },[challenge,linkCredential]);

  if (!challenge) return null;
  return <section className="google-signin" aria-label="Google sign-in">
    {linkCredential ? <>
      <h2>Link your Google account</h2>
      <p>Confirm your student portal password once to link this Google account.</p>
      <Editor fields={[{name:'password',label:'Portal password',type:'password',maxLength:72,autoComplete:'current-password'}]}
        label="Link and sign in" onCancel={retry} submit={({password})=>submit.current(linkCredential,password)}/>
    </> : <>
      <div ref={button} hidden={busy||Boolean(error)}/>
      {busy&&<p role="status">Signing in with Google…</p>}
      {error&&<><p className="state error" role="alert">{error}</p><button type="button" className="secondary" onClick={retry}>Retry Google sign-in</button></>}
    </>}
  </section>;
}
