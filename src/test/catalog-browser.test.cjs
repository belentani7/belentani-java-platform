const assert = require('node:assert/strict');
const vm = require('node:vm');
const fs = require('node:fs');
const src = fs.readFileSync('src/main/resources/static/app.js','utf8');
function element(tag){return {tag,children:[],append(...items){for(const x of items){if(x.tag==='fragment')this.children.push(...x.children);else this.children.push(x)}},replaceChildren(){this.children=[]},addEventListener(k,f){this[k]=f},setAttribute(k,v){this[k]=v}}}
async function boot(host, data){
 const q=element('input'), target=element('section'), status=element('p'), retry=element('button');q.value='';
 const document={querySelector:s=>({'#q':q,'#catalog':target,'#status':status,'#retry':retry}[s]),createElement:element,createDocumentFragment:()=>element('fragment')};
 vm.runInNewContext(src,{document,URL,AbortController,setTimeout,clearTimeout,location:{hostname:host},fetch:()=>data===null?Promise.reject(new Error('offline')):Promise.resolve({ok:true,json:()=>Promise.resolve(data)})});
 await new Promise(resolve=>setImmediate(resolve));return {q,target,status,retry};
}
(async()=>{
 const items=[{id:'one',name:'Música',url:'https://example.com'},{id:'two',name:'Local',url:'http://localhost:3000'},{id:'three',name:'Bad',url:'javascript:alert(1)'},{id:'four',name:'Insecure',url:'http://example.com'},{id:'five',name:'Credentials',url:'https://user:pass@example.com'}];
 const {q,target,retry}=await boot('belentani.es',items);
 assert.equal(target.children.length,5);
 assert.equal(target.children[0].children.at(-1).tag,'a');
 for(const card of target.children.slice(1))assert.equal(card.children.at(-1).tag,'span');
 assert.equal(retry.hidden,true);
 q.value='musica';q.input();assert.equal(target.children.length,1);
 const fallback=await boot('belentani.es',null);assert.match(fallback.status.textContent,/API no disponible/);assert.equal(fallback.retry.hidden,false);
 const local=await boot('localhost',items);assert.equal(local.target.children[1].children.at(-1).tag,'a');
 console.log('PASS: accents, safe links, local-only links, offline status and retry');
})().catch(err=>{console.error(err);process.exitCode=1});
