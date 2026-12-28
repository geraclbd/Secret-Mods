const fs=require('fs'),vm=require('vm'),{createCanvas,Image}=require('@napi-rs/canvas');
const cv=createCanvas(770,490);
Object.assign(cv,{clientWidth:770,clientHeight:490});
let elem=()=>({setAttribute(){},append(){},value:'1',style:{setProperty(){}}}),els={canvas:cv};
Object.assign(global,{matchMedia:()=>({matches:true}),requestAnimationFrame:()=>{},Image,devicePixelRatio:1,window:{},Option:function(){},document:{body:elem(),querySelector:s=>els[s]??(els[s]=elem()),querySelectorAll:()=>[],createElement:t=>t=='canvas'?createCanvas(1,1):elem()},fs});
const js=fs.readFileSync('release/Nightfall-Foundry.html','utf8').split('<script>')[1].split('</script>')[0];
vm.runInThisContext(js+`
;(async()=>{
let total=0;
for(let i=0;i<24;i++){
 await switchTab(ranges.findIndex(([a,b])=>i>=a&&i<b),i);
 let sample=[];
 for(let [k] of (category===0?modes:[[0],[-1]])){
  action=k;t=.39;draw();const bi=ctx.getImageData(0,0,770,490).data;
  let n=0,s=0,edge=0;
  for(let j=0;j<bi.length;j+=4)if(bi[j+3]){n++;s+=bi[j]+bi[j+1]+bi[j+2];if(j/4%770==0||j/4%770==769||j/4<770||j/4>=770*489)edge++}
  if(n<100||edge>0)throw Error([i,action,n,edge]);sample.push(s);total++;
 }
 if(new Set(sample).size!==sample.length)throw Error('frozen '+i);
 t=0;draw();fs.writeFileSync('visual/look'+String(i).padStart(2,'0')+'.png',cv.toBuffer('image/png'))
 if(i<9)for(let a of attachments){active.clear();active.add(a);extent();draw();total++;}
 if(i===12)for(let a of ['off','warning']){mode=a;await loadTexture();draw();total++}
 console.log(i,title(i),'OK');
}
console.log('PASS viewer',total)
})().catch(err=>{console.error(err);process.exit(1)})`)
