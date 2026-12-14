const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict');
const html=fs.readFileSync('app/src/main/assets/index.html','utf8'), js=html.match(/<script>([\s\S]*?)<\/script>/)[1];
const ctx=vm.createContext({localStorage:{getItem:()=>null,setItem:()=>{}},console,setInterval:()=>0,clearInterval:()=>{},crypto:require('node:crypto').webcrypto,Date});
const app=js.replace(/render\(\);if\('serviceWorker'in navigator[\s\S]*$/,'');
assert.notEqual(app,js,'remove only startup DOM rendering');
vm.runInContext(app,ctx);
vm.runInContext(`
const u={id:'test',name:'Test profile',goal:'Maximum performance',days:[0,1,2,3,4,5,6],scheduleMode:'full',weekIntensity:[...DEFAULT_WEEK],logs:[],exercises:templates.map((x,i)=>({...x,id:'e'+i,baseline:[25,30,40,30,90][i],records:[],days:null,custom:null}))};
state={users:[u],active:'test',challenges:[]};
function check(ok,msg){if(!ok)throw Error(msg)}
check(u.exercises.every(e=>scheduled(e,u,1)),'all five full-body on Monday');
check(u.exercises.every(e=>!scheduled(e,u,0)),'Sunday recovery');
check(actualPlan(u.exercises[1],u,2).sets<actualPlan(u.exercises[1],u,1).sets,'light volume less than hard');
check(actualPlan(u.exercises[0],u,2).amount>actualPlan(u.exercises[0],u,1).amount,'light shuttle slower');
u.scheduleMode='split';check(scheduled(u.exercises[1],u,1)&&!scheduled(u.exercises[2],u,1),'split upper/lower');
u.scheduleMode='custom';u.exercises[1].days=[3];check(!scheduled(u.exercises[1],u,1)&&scheduled(u.exercises[1],u,3),'custom days');
u.scheduleMode='adaptive';check(!scheduled(u.exercises[1],u,1),'adaptive respects days');
u.scheduleMode='full';check(scheduled(u.exercises[1],u,1),'full ignores old exercise days');
u.exercises[1].custom={sets:2,amount:7,rest:55,goal:40};check(actualPlan(u.exercises[1],u,2).amount===7,'manual exact');
u.exercises[1].custom=null;u.logs=[{date:'2020-01-01',exercise:'e1',value:5,effort:'Stopped early'}];check(actualPlan(u.exercises[1],u,1).adjusted===true,'prior effort recovery');
u.scheduleMode='adaptive';u.weekIntensity=Array(7).fill('hard');let prev=new Date();prev.setDate(prev.getDate()-1);let yesterday=prev.getFullYear()+'-'+String(prev.getMonth()+1).padStart(2,'0')+'-'+String(prev.getDate()).padStart(2,'0');u.logs.push({date:yesterday,exercise:'e1',value:4,effort:'Stopped early'});check(levelOf(u)==='moderate','adaptive lowers hard day after fatigue');
check(validState(state),'backup schema remains compatible');
check(scheduleSummary(u).includes('Weekly schedule'),'weekly schedule renders');
`,ctx);
console.log('Schedule tests passed');
