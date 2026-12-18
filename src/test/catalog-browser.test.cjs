const assert = require('node:assert/strict');
const vm = require('node:vm');
const fs = require('node:fs');
const src = fs.readFileSync('src/main/resources/static/app.js','utf8');
function element(tag){return {tag,children:[],append(...x){this.children.push(...x)},replaceChildren(){this.children=[]},addEventListener(k,f){this[k]=f}}}
async function boot(host, data){
 const q=element('input'), target=element('section'), status=element('p');q.value='';
 const document={querySelector:s=>({'#q':q,'#catalog':target,'#status':status}[s]),createElement:element};
 vm.runInNewContext(src,{document,URL,location:{hostname:host},fetch:()=>data===null?Promise.reject(new Error('offline')):Promise.resolve({ok:true,json:()=>Promise.resolve(data)})});
 await new Promise(resolve=>setImmediate(resolve));return {q,target,status};
}
(async()=>{
 const items=[{id:'one',name:'Música',url:'https://example.com'},{id:'two',name:'Local',url:'http://localhost:3000'},{id:'three',name:'Bad',url:'javascript:alert(1)'}];
 const {q,target,status}=await boot('belentani.es',items);
 assert.equal(target.children.length,3);
 assert.equal(target.children[0].children.at(-1).tag,'a');
 assert.equal(target.children[1].children.at(-1).tag,'span');
 assert.equal(target.children[2].children.at(-1).tag,'span');
 q.value='musica';q.input();assert.equal(target.children.length,1);
 const fallback=await boot('belentani.es',null);assert.match(fallback.status.textContent,/respaldo/);
 const local=await boot('localhost',items);assert.equal(local.target.children[1].children.at(-1).tag,'a');
 console.log('PASS: accents, safe links, local-only links, offline status');
})().catch(err=>{console.error(err);process.exitCode=1});
