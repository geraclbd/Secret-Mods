const fs=require('fs'),vm=require('vm'),{createCanvas,Image}=require('@napi-rs/canvas');
const cv=createCanvas(790,592);
Object.assign(cv,{clientWidth:790,clientHeight:592});
let elem=()=>({setAttribute(){},append(){},value:"1"}),els={canvas:cv};
Object.assign(global,{matchMedia:()=>({matches:true}),Audio:class{pause(){}},requestAnimationFrame:()=>{},Image,devicePixelRatio:1,window:{},Option:function(){},document:{querySelector:s=>els[s]??(els[s]=elem()),querySelectorAll:()=>[],createElement:t=>t=='canvas'?createCanvas(1,1):elem()},fs});
const js=fs.readFileSync('release/Chorus-Bestiary.html','utf8').split('<script>')[1].split('</script>')[0];
vm.runInThisContext(js+`
;(async()=>{
 for(let i=0;i<18;i++){
  await select(i);let a=[];
  for(let f of [0,1,2,3,4]){
   change(f);frame=f===0?45:13;draw();let pix=ctx.getImageData(0,0,cv.width,cv.height).data,sum=0,n=0;
   for(let j=0;j<pix.length;j+=4){if(pix[j+3])n++;sum+=pix[j]+pix[j+1]+pix[j+2]}
   if(n<300)throw Error('empty '+i);a.push(sum);
   if(f===1)fs.writeFileSync('pic'+String(i).padStart(2,'0')+'.png',cv.toBuffer('image/png'));
  }
  if(a[0]==a[1])throw Error('identical '+i);
  console.log(data[i][0],...a);
 }
 console.log('PASS 18 x 5 sample poses rendered, strike differs from reveal');
})()`)
