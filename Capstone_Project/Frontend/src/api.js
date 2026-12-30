import axios from 'axios';
import {rewrites} from '../vercel.json';

const hostedPortal='wtn-student-portal-2300032055.vercel.app';
const renderOrigin=new URL(rewrites.find(rule=>rule.source==='/api/:path*').destination).origin;
const readinessUrl=renderOrigin+'/api/actuator/health';
let readyUntil=0;
let readinessCheck;

async function waitForRender(){
  const deadline=Date.now()+240000;
  while (Date.now()<deadline) {
    try {
      const response=await fetch(readinessUrl,{
        cache:'no-store',
        credentials:'omit',
        signal:AbortSignal.timeout(Math.min(15000,deadline-Date.now())),
      });
      if (response.ok && (await response.json()).status==='UP') {
        readyUntil=Date.now()+600000;
        return;
      }
    } catch {
      // Render may close or delay requests while the free instance starts.
    }
    if (Date.now()<deadline) await new Promise(resolve=>setTimeout(resolve,2000));
  }
  throw new axios.AxiosError('The portal is still starting. Please try again in a moment.','ERR_PORTAL_STARTING');
}

export const api=axios.create({
  baseURL:'/api',
  timeout:import.meta.env.PROD ? 75000 : 12000,
  headers:{'X-Portal-Request':'same-origin'},
});

// Check Render directly so Vercel does not forward authenticated requests to a cold instance.
api.interceptors.request.use(async config=>{
  if (location.hostname===hostedPortal && Date.now()>=readyUntil) {
    readinessCheck??=waitForRender().finally(()=>{readinessCheck=undefined;});
    await readinessCheck;
  }
  return config;
});

api.interceptors.response.use(undefined,error=>{
  const config=error.config;
  if (location.hostname===hostedPortal && [502,503,504].includes(error.response?.status)) {
    readyUntil=0;
    // Only reads are safe to send again when a proxy reports an ambiguous failure.
    if (config?.method==='get' && !config.portalRetried && !config.signal?.aborted) {
      return api.request({...config,portalRetried:true});
    }
  }
  throw error;
});

export function errorMessage(error){
  if (error.code==='ERR_PORTAL_STARTING') return error.message;
  const body=error.response?.data;
  if (body?.fields && Object.keys(body.fields).length) return Object.values(body.fields).join('. ');
  return body?.message || (error.code==='ECONNABORTED'?'The request timed out. Try again.':error.response
    ? 'Request failed (HTTP '+error.response.status+').' : 'Could not reach the portal API.');
}

export async function downloadReport(){
  const {data}=await api.get('/reports/me.csv',{responseType:'blob'});
  const url=URL.createObjectURL(data);
  const anchor=document.createElement('a');
  anchor.href=url;
  anchor.download='academic-report.csv';
  anchor.click();
  setTimeout(()=>URL.revokeObjectURL(url),1000);
}
