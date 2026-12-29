import axios from 'axios';

export const api=axios.create({
  baseURL:'/api',
  timeout:import.meta.env.PROD ? 75000 : 12000,
  headers:{'X-Portal-Request':'same-origin'},
});

export function errorMessage(error){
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
