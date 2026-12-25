import {createServer} from 'node:http';
import {createReadStream} from 'node:fs';
import {mkdir,writeFile} from 'node:fs/promises';
import {pipeline} from 'node:stream/promises';
import {sample} from './store.mjs';

const directory=new URL('../data/',import.meta.url);
const file=new URL('students.json',directory);
await mkdir(directory,{recursive:true});
await writeFile(file,Buffer.from(JSON.stringify(sample,null,2)),{flag:'wx'}).catch(error=>{
  if(error.code!=='EEXIST') throw error;
});
createServer(async (request,response)=>{
  if(request.url!=='/students' || request.method!=='GET'){
    response.writeHead(404,{'Content-Type':'application/json'}).end(JSON.stringify({message:'Route not found'}));
    return;
  }
  response.setHeader('Content-Type','application/json');
  try {await pipeline(createReadStream(file),response);}
  catch(error){console.error(error);}
}).listen(3001,()=>console.info('Student JSON server on http://localhost:3001/students'));
