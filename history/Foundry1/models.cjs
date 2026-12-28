const fs=require('fs'),{createCanvas}=require('@napi-rs/canvas');
const root='resources/assets/theunseen/';
const write=(p,v)=>{fs.mkdirSync(require('path').dirname(root+p),{recursive:true});fs.writeFileSync(root+p,v)};
const ids='nf9_guardian nf12_reaper nf74_hunter nf416_spectre nf90_phantom nf308_sentinel nf249_cerberus nfx01_oblivion nfx02_voidbreaker'.split(' ');
const finish=[
 ['44515e','f2af43','e3fff4'],['883e31','efbd72','ff7940'],['696546','d29b51','ffe194'],
 ['455968','d2e5e9','57e3f7'],['43665e','f2cf66','58ffe0'],['a1aaa5','e29344','88edff'],
 ['75603f','fac158','ff7534'],['a2baca','4963a1','41fcff'],['563d69','b996e5','ff56d7']];
const suits=[['516653','ddb269','9dffd6'],['344e65','a7cad9','5fe8ff'],['865044','edad61','ff813f'],['5b506e','c6b7db','d382ff']];
const fuse=['cf6540','ffda76','c0d0da','9c6afd','42d9ff','5bffce','ff4ad8'];
const gren='frag flashbang smoke uv emp stasis void'.split(' ').map(n=>'grenade_'+n);
const kit={},materials={},textures={};let boxes;
function palette([a,b,c]){return ['161b23','37424c',a,bright(a,1.34),b,c,'adbac3','24262b','473e3b','163246','ed612c','242e39','6d7880',bright(a,.81),'0d1117','fcf4cd']}
function bright(s,k){return s.match(/../g).map(x=>Math.min(255,Math.round(parseInt(x,16)*k)).toString(16).padStart(2,'0')).join('')}
function atlas(key,finish,folder,emissive=false){
 const cols=palette(finish);materials[key]=cols;
 let seed=127;
 const rand=()=>{seed=(Math.imul(seed,1664525)+1013904223)>>>0;return seed/4294967296};
 for(const pass of (emissive?[0,1]:[0])){
  let c=createCanvas(512,512),g=c.getContext('2d'),img=g.createImageData(512,512),buf=img.data;
  for(let m=0;m<16;m++){
   if(pass&&m!==5&&m!==15)continue;
   let rgb=cols[m].match(/../g).map(x=>parseInt(x,16));
   for(let j=0;j<80;j++)for(let i=0;i<128;i++){
    let u=i+128*(m%4),v=j+144+80*(m>>2),o=(v*512+u)*4;
    let k=.94+rand()*.1+.032*Math.sin(.94*j);
    if(m===8||m===7)k+=((i+j)%6<2?-.15:.07)+((i-j+240)%6<2?-.1:.04);
    if(m===13)k+=.09*Math.sin(Math.floor(i/6)*1.7+Math.floor(j/5)*.8)+.06*Math.cos(Math.floor(j/9)+i*.09);
    if(m===11)k+=j%6<2?-.24:.06;
    if(m===9)k+=.58*Math.max(0,Math.sin((j+i*.55)*.32))**6;
    if(m===5||m===15)k=1.04+rand()*.03;
    if(m===1||m===2||m===3||m===6||m===12)k+=rand()<.008?.26:0;
    for(let q=0;q<3;q++)buf[o+q]=Math.max(0,Math.min(255,rgb[q]*k));buf[o+3]=255;
   }
  }
  g.putImageData(img,0,0);let path='textures/'+folder+key+(pass?'_emissive':'')+'.png';write(path,c.toBuffer('image/png'));if(!pass)textures[key]=path;
 }
}
const rnd=x=>Math.round(x*1000)/1000;
function cube(g,m,x,y,z,w,h,d){
 if(!(w>0&&h>0&&d>0&&2*(w+d)<63&&h+d<39))throw Error(JSON.stringify([g,m,x,y,z,w,h,d]));
 boxes.push([g,m,...[x,y,z,w,h,d].map(rnd)])
}
function bar(g,m,x,y,a,b,w,h){cube(g,m,x-w/2,y-h/2,Math.min(a,b),w,h,Math.abs(b-a))}
function slab(g,m,x,y,z,w,h,d){cube(g,m,x-w/2,y-h/2,z-d/2,w,h,d)}
const B='bodyGroup',M='magazine',S='boltOrSlide',F='feedCover',C='energyCore',E='extMag';
const signs=[-1,1];
const bore=[1.55,1.55,1.3,1.3,1.24,1.18,1.16,.85,.78],end=[-6.1,-17.1,-18.5,-20.1,-9.5,-28.7,-22.9,-21.2,-23.2];
function stock(anchor,last,y,mode){
 const height=mode===2?3.9:mode===1?2.4:3.05;
 bar(B,0,0,y,anchor,last,1.24,.82);bar(B,12,0,y-.83,anchor+.18,last-.22,.76,.36);
 if(mode!==1)bar(B,13,0,y-.28,anchor+1.6,last,1.87,height*.63);
 bar(B,2,0,y+.61,anchor+1.3,last-.28,1.99,.65);
 bar(B,3,0,y+.96,anchor+1.67,last-1,.99,.13);
 bar(B,2,0,y-.69,last-1.6,last,2.1,height);bar(B,7,0,y-.69,last,last+.54,2.21,height+.16);
 for(const s of signs){
  slab(B,1,s*1.04,y-.7,last-1.14,.19,1.2,.53);
  slab(B,4,s*1.15,y-.76,last-1.1,.08,.54,.24);
 }
 for(let i=0;i<4;i++)slab(B,11,0,y+.19-i*.56,last+.57,1.84,.2,.17);
}
function grip(z,base,len,w=1.67){
 for(let j=0;j<4;j++)slab(B,j===3?1:7,0,base-(j+.5)*len/4,z+j*.22,w,len/4+.035,1.85);
 for(const s of signs)for(let j=0;j<4;j++)slab(B,8,s*w*.5,base-.49-j*.73,z+.17+j*.18,.13,.48,1.18);
 bar(B,1,0,base-1.26,z-2.67,z-.3,.64,.24);slab(B,1,0,base-.6,z-2.57,.66,1.38,.25);
 slab('trigger',4,0,base-.46,z-1.7,.32,.94,.33);slab('trigger',4,0,base-.88,z-1.52,.32,.18,.5);
}
function muzzle(y,z,len,w,idx){
 bar(B,1,0,y,z,len,w,w);
 for(let j=0;j<3;j++)bar(B,j===1?12:0,0,y,z+j*.39,z+.38+j*.39,w+.25,w+.25);
 bar(B,14,0,y,z-.02,z+.05,w*.62,w*.62);
 if(idx===5||idx===6){bar(B,1,0,y,z+.13,z+2.42,w+.78,w+.33);
 for(let k=0;k<3;k++)for(let s of signs)slab(B,14,s*(w+.79)/2,y,z+.57+k*.65,.06,.65,.31)}
}
function mag(z,w,d,drop,curve,band){
 for(let j=0;j<4;j++){
  const y=-j*drop/4+.06,q=z-curve*(j/3)**2;
  slab(M,j===3?1:2,0,y-drop/8,q,w,drop/4+.035,d);
  for(let s of signs)for(let t of [-1,1])slab(M,0,s*w/2,y-drop/8,q+t*d*.26,.08,drop/4,.14);
 }
 slab(M,band,0,-drop+.17,z-curve,w+.07,.27,d+.04);
 slab(M,0,0,-drop-.09,z-curve,w+.11,.29,d+.13);
 slab(E,1,0,-drop-.82,z-curve*1.25,w+.14,1.23,d+.15);slab(E,4,0,-drop-1.39,z-curve*1.25,w+.23,.22,d+.22);
}
function fitting(i,y,z,h,top,at){
 let glass='opticScope',r='opticReflex',su='barrelSuppressor',fl='barrelFlashlight',la='barrelLaser';
 const a=i===0?.73:1;
 slab(glass,1,0,top+.28,at,1.34,.66,2.6*a);
 bar(glass,0,0,top+1.15,at-2.7*a,at+2.34*a,1.4*a,1.42*a);
 for(let j of [-1,1]){
  slab(glass,2,0,top+1.15,at+j*2.35*a,1.94*a,1.94*a,1.15*a);
  slab(glass,9,0,top+1.15,at+j*2.96*a,1.48*a,1.48*a,.1);
  slab(glass,4,0,top+1.15,at+j*1.91*a,1.99*a,1.99*a,.14);
 }
 slab(glass,1,0,top+2.03,at,.71,.47,.74);
 slab(r,0,0,top+.16,at,1.76,.36,1.6);for(let s of signs)slab(r,1,s*.69,top+.76,at,.27,1.23,.54);
 slab(r,1,0,top+1.39,at,1.57,.2,.56);slab(r,5,0,top+.78,at,.12,.12,.13);
 let l=i===0?2.9:4.7;
 bar(su,0,0,y,z-l,z+.36,1.7,1.68);for(let j=0;j<4;j++)bar(su,j===3?4:1,0,y,z-l+.32+j*l*.24,z-l+.47+j*l*.24,1.8,1.8);
 bar(su,14,0,y,z-l-.08,z-l+.01,.78,.78);
 const p=i===0?-3.31:z*.56;
 for(let a of [[fl,1,15],[la,-1,10]]){
  let [g,s,m]=a;let x=s*(i===0?1.12:i>=7?2.1:1.6);
  slab(g,1,x*.73,y-.2,p,.84,.59,1.29);slab(g,0,x,y-.22,p,1,.93,2.51);
  slab(g,m,x,y-.22,p-1.29,.71,.64,.13);
 }
 for(let [g,s] of [['coreEnergy',1],['coreAntiP',-1]]){
  let x=s*(i===0?1.05:1.56);slab(g,1,x,y-.1,at+1.24,.72,1.35,1.89);
  for(let k=0;k<3;k++)slab(g,s===1?5:10,x+s*.38,y-.1,at+.7+k*.47,.11,.73,.19);
 }
}
for(let i=0;i<9;i++){
 let id=ids[i];boxes=kit[id]=[];atlas(id,finish[i],'weapon/',true);
 const y=bore[i],z=end[i],rear=[3.8,6.1,5.6,5.1,8.35,6.3,5.7,5.85,6.6][i],w=[1.74,2.16,2.12,2.27,2.62,2.16,3.04,2.78,3.14][i];
 const g=[1.35,4.14,3.15,3.13,1.27,4.06,3.75,3.88,4.12][i];
 const top=[2.5,2.51,2.75,2.53,2.72,2.37,2.79,2.54,2.71][i];
 const at=[1.3,.16,.18,-.34,7.27,.5,1.59,0,0][i];
 const face=[0,-4.66,-4.3,-4.7,-6.5,-5.2,-5.8,-5.6,-6.4][i];
 grip(g,i===0?-.12:.12,i===0?3.9:3.6,i===0?1.57:1.74);
 if(i===0){
  bar(B,2,0,.25,-4.95,3.1,w,1.08);bar(B,7,0,-.47,-4.47,-1.47,1.41,.63);
  bar(S,1,0,1.55,-5.7,3.04,1.84,1.49);bar(S,3,0,2.26,-5.26,2.8,1.43,.34);
  bar(S,4,0,1.08,-5.16,2.77,1.91,.17);muzzle(y,z,-3.1,.99,i);
  for(let s of signs)for(let k=0;k<5;k++)slab(S,11,s*.933,1.73,.63+k*.44,.07,.87,.19);
  slab(S,5,0,2.69,-4.67,.24,.46,.39);for(let s of signs)slab(S,5,s*.51,2.68,2.21,.36,.33,.41);
  slab(M,0,0,-2.36,1.62,1.32,4,1.68);slab(M,2,0,-4.3,1.92,1.94,.56,2.31);
  slab(E,1,0,-4.97,1.99,1.92,.88,2.28);slab(E,4,0,-5.41,1.99,2.01,.22,2.39);
 }else{
  bar(B,1,0,.75,face,rear,w,2.13);
  bar(B,2,0,1.91,face+.15,rear-.16,w+.1,.82);
  bar(B,13,0,.09,face+.83,rear-.7,w+.14,.9);
  if(i!==4)stock(rear-.68,[0,12.9,12.7,11.5,0,14.4,12.25,11.8,11.65][i],1.01,i===3||i===7?1:i===5||i===6?2:0);
  if(i!==6&&i!==4){
   bar(B,0,0,2.33,face+.31,rear-1.13,1.41,.27);
   for(let a=face+.49;a<rear-1.28;a+=.61)slab(B,12,0,top-.12,a,1.65,.23,.36);
  }
  for(const s of signs){
   bar(B,4,s*(w*.5+.09),.55,face+.3,rear-.27,.09,.19);
   for(let k=0;k<3;k++)slab(B,6,s*(w*.5+.11),.99,rear-1.45-k*.53,.18,.29,.26);
   slab(B,0,s*(w*.5+.12),1.48,1.68,.22,.62,1.3);
   slab(B,5,s*(w*.5+.25),1.52,1.68,.1,.25,.92);
  }
  if(i!==1){
   bar(S,0,0,1.37,-3.41,.41,w+.23,.75);
   slab(S,12,w*.5+.22,1.41,-1.18,.39,.61,2.34);
   slab(S,1,w*.5+.62,1.47,-.2,1.17,.41,.42);
  }
  if(i===1){
   muzzle(y,z,face+.21,1.16,i);bar(B,0,0,.11,z+1.82,-3.4,1.03,1.03);
   bar(S,8,0,-.14,-13,-7,2.13,1.84);bar(S,2,0,.39,-12.88,-7.12,2.24,1.14);
   for(let k=0;k<8;k++)slab(S,7,0,-.25,-12.61+k*.73,2.32,1.89,.3);
   for(let s of signs)slab(S,4,s*1.17,.02,-11,.11,.43,1.89);
   slab(B,0,0,1,z+2.6,1.61,2.97,.55);slab(B,5,0,2.57,z+2.6,.3,.43,.43);
   slab(M,10,0,-.42,-1.3,.84,.81,2.4);slab(M,4,0,-.42,-.22,.93,.87,.32);
   bar(E,2,0,.11,z+.11,z+2.04,1.12,1.14);
  }else if(i===4){
   muzzle(y,z,-5,1.08,i);bar(B,2,0,1.02,5.55,8.79,2.97,3.34);
   slab(B,7,0,.51,8.9,3.07,4.62,.75);
   for(let s of signs)for(let j=0;j<3;j++)slab(B,3,s*1.27,-1.52,3.5+j*1.17,.37,2.56-j*.52,1.34);
   bar(B,2,0,-3.13,-4.3,2.3,2.22,.84);slab(B,2,0,-1.39,-4.45,2.07,4.05,1.53);
   bar(M,9,0,2.66,-5.5,5.14,2.18,1.06);
   for(let j=0;j<11;j++)slab(M,j%4?4:5,0,2.6,-5+j*.94,2.22,.55,.44);
   bar(M,1,0,3.17,-5.34,5.18,2.26,.19);
   slab(E,3,0,2.72,5.73,2.23,1.24,1.12);
   for(let s of signs)slab(B,0,s*1.17,3.04,7.24,.42,1.98,2.16);
   slab(B,1,0,3.93,7.26,2.86,.28,2.28);
  }else if(i<7){
   muzzle(y,z,face+1,i===5?.84:1.02,i);
   const sh=i===2?-12.77:i===3?-15.46:i===5?-14.6:-15.95;
   bar(B,i===2?8:2,0,1.03,sh,face+.18,2.04,1.89);
   bar(B,1,0,.06,sh+.38,face+.04,1.63,.47);
   for(let s of signs)for(let a=sh+.61;a<face-.28;a+=i===2?1.5:1.12){
    slab(B,14,s*1.036,1.25,a,.12,.43,.7);
    slab(B,3,s*1.04,.46,a,.13,.27,.87);
   }
   for(let p of [sh+.15,face-.51])slab(B,1,0,1.01,p,2.31,2.37,.54);
   if(i===2){
    mag(-1.6,1.85,3.26,5.8,1.68,4);
    bar(B,8,0,1.95,sh+.75,-5.8,1.69,.75);bar(B,1,0,2.01,-16.2,sh+1,.65,.76);
    slab(B,1,0,1.98,-16.07,.75,2.18,.85);slab(B,5,0,3.1,-16.1,.23,.4,.3);
   }else if(i===3){
    mag(-1.34,1.77,3.02,5.17,.45,6);
    for(let j=0;j<6;j++)slab(B,0,0,2.05,sh+1+j*.82,1.75,.34,.52);
    slab(B,7,0,-1.25,-8.6,1.52,2.95,1.72);slab(B,4,0,-2.68,-8.6,1.55,.19,1.81);
   }else if(i===5){
    mag(-.86,1.82,3.76,3.5,.1,4);bar(B,2,0,1.92,7.37,13.07,2.06,1.23);
    for(let s of signs){
     slab(B,1,s*.92,-.42,-14.5,.51,2,.75);
     bar(B,12,s*1.22,-1.44,-14.8,-7.8,.59,.65);slab(B,7,s*1.22,-1.44,-7.57,.81,.94,.68);
    }
    slab(S,0,2.64,.78,1.44,.68,1.8,.71);slab(S,6,2.58,1.5,1.41,2.43,.44,.55);
    for(let s of signs)slab(B,4,s*.51,2.58,4.1,.3,.4,.34);
   }else{
    slab(M,13,0,-2.78,-1.77,5.12,5.44,5.17);slab(M,0,0,-5.38,-1.77,5.34,.52,5.36);
    slab(E,2,0,-6.26,-1.77,5.33,1.47,5.34);
    for(let s of signs)for(let k=0;k<4;k++)slab(M,2,s*2.58,-2.94,-3.6+k*1.21,.18,4.34,.34);
    bar(F,2,0,2.61,-4.86,3.1,3.37,.72);bar(F,1,0,3,-4.36,2.7,1.66,.25);
    for(let j=0;j<6;j++){slab(M,4,-2.31,.99-j*.56,-1,.91,.44,2.35);slab(M,6,-2.31,.99-j*.56,-1.95,.94,.47,.35)}
    slab(B,0,0,1.4,-18.6,1.46,2.67,.72);bar(B,1,0,2.36,-18.7,-14.8,.7,.62);
   }
  }else{
   const twin=i===8;
   bar(B,1,0,y,z+.25,face+.12,1.4,1.42);bar(B,5,0,y,z,z+1.11,1.22,1.2);
   for(let s of signs){
    let x=s*(twin?1.49:1.21);
    bar(B,2,x,y,z+1.56,face+.2,1.04,twin?2.82:2.24);
    bar(B,5,x+s*.55,y,z+2,face-.23,.16,.38);
    for(let j=0;j<(twin?6:4);j++){
     let a=z+1.14+j*(twin?1.28:1.62);
     slab(B,13,x,y,a,1.54,3.24-j*.1,.73);slab(B,6,x+s*.78,y+.78,a,.12,.75,.47);
    }
    bar(B,0,x,y,z-.34,z+1.17,1.15,1.48);
    slab(B,5,x,y,z-.41,.58,.67,.29);
   }
   for(let j=0;j<(twin?5:3);j++){
    const t=-12.3+j*1.29;slab(C,1,0,.1,t,3.91,3.83,.43);slab(C,5,0,.1,t+.4,3.11,3.18,.36);
   }
   slab(M,1,0,-1.69,-1.22,2.77,3.73,4.06);slab(M,2,0,-3.64,-1.22,3.02,.71,4.37);slab(E,4,0,-4.42,-1.22,3.08,1.01,4.39);
   for(let s of signs)for(let j=0;j<4;j++)slab(M,5,s*1.41,-1.83,-2.67+j*.95,.18,2.02,.48);
  }
 }
 // Rear latch, rail witness marks and a paired luminous charge indicator.
 for(let s of signs){
  const atx=s*(w/2+.11);
  if(i===0){
   slab(B,1,s*.87,-.09,.11,.29,.48,.76);slab(B,4,s*1.03,-.08,.11,.09,.19,.38);
   for(let j=0;j<3;j++)slab(S,6,s*.94,1.7,-4.75+j*.49,.09,.59,.19);
  }else{
   slab(B,0,atx,.92,face+1.29,.21,.53,2.28);
   for(let j=0;j<3;j++)slab(B,j===0?5:4,atx+s*.13,.92,face+.63+j*.45,.09,.28,.21);
   for(let a of [rear-.41,face+.21]){slab(B,0,atx,1.82,a,.22,.52,.52);slab(B,6,atx+s*.14,1.82,a,.12,.19,.19)}
   if(i!==4)slab(B,3,s*(w*.5+.04),-.07,rear-1.6,.24,.58,2.07);
  }
 }
 fitting(i,y,z,0,i===4?4.06:i===6?3.1:top,at);
}
const armour={helmet:'field_78116_c',chest:'field_78115_e',left:'field_178724_i',right:'field_178723_h',bootL:'field_178722_k',bootR:'field_178721_j'};
for(let t=1;t<=4;t++){
 const key='nightfall_mk'+t;
 boxes=kit[key]=[];atlas(key+'_layer_1',suits[t-1],'models/armor/');
 const l='textures/models/armor/'+key+'_layer_1.png';write('textures/models/armor/'+key+'_layer_2.png',fs.readFileSync(root+l));
 if(t===4)for(let [n,color] of [['off','292934'],['warning','ff6d28']])atlas(key+'_'+n,[...suits[3].slice(0,2),color],'models/armor/');
 let H='helmet',D='chest',plate=t===1?13:2;
 const h=(...p)=>slab(H,...p),v=(...p)=>slab(D,...p);
 h(plate,0,-8.25,0,9.43,1.12,9.45);h(3,0,-8.94,.09,7.77,.41,7.89);
 h(1,0,-4.42,4.35,8.99,7.26,1);h(1,0,-6.7,-4.42,9.16,2.13,1.19);
 h(2,0,-6.3,-5.17,9.91,.73,t===1?2.54:1.55);
 if(t>1){
  h(0,0,-4.21,-4.51,9.41,3.8,1.06);
  h(9,0,-4.45,-5.11,8.28,2.55,.47);
  h(5,0,-4.73,-5.38,t===3?4.7:7.33,t===4?.61:.29,.12);
  h(2,0,-1.62,-4.65,7.47,2.15,1.25);
  h(11,0,-1.89,-5.49,3.04,1.69,.67);
  for(let j=0;j<3;j++)h(12,0,-2.46+j*.51,-5.85,2.57,.14,.12);
 }else{
  h(7,0,-4.63,-4.43,8.47,2.3,.73);
  h(4,0,-4.63,-4.99,.92,.66,.48);
 }
 for(let s of signs){
  h(plate,s*4.43,-4.82,.26,1.03,6.14,8.69);
  h(0,s*5.09,-3.91,.43,.84,3.6,3.13);h(3,s*5.46,-3.97,.41,.68,2.78,2.45);
  h(4,s*5.83,-3.91,.44,.17,.41,1.74);
  h(3,s*3.77,-7.11,-4.55,1.21,1.97,1.31);
  if(t===1){h(1,s*2.08,-4.65,-5.17,3.59,2.23,1.32);h(9,s*2.08,-4.65,-5.89,2.94,1.73,.34);h(5,s*2.38,-5.06,-6.08,1.37,.22,.11);}
  if(t===2){h(3,s*3.85,-2.23,-4.82,1.26,2.84,1.73);h(6,s*2.91,-8.96,-1.32,.56,.63,6.44);}
  if(t===3){h(2,s*3.34,-1.68,-5.3,2.74,2.83,2.39);h(0,s*3.34,-1.74,-6.64,2.27,2.22,.47);h(4,s*3.34,-1.74,-6.95,1.72,1.69,.29);h(11,s*3.34,-1.74,-7.12,1.26,1.22,.12);}
  if(t===4){h(3,s*4.53,-7.12,1.83,.94,5.25,1.67);h(4,s*4.54,-10.16,2.17,.71,2.06,1.23);h(5,s*4.54,-10.82,1.49,.52,1.21,.18);h(4,s*3.13,-2.38,-5.42,1.34,2.19,.74);h(5,s*3.15,-2.43,-5.88,.41,1.34,.31)}
 }
 if(t===1||t===2){h(0,-5.3,-6.81,2.8,.4,5.27,.42);h(5,-5.3,-9.41,2.8,.52,.62,.51)}
 v(7,0,5.89,0,8.59,11.98,4.75);v(plate,0,4.42,-2.65,8.83,7.02,1.01);
 v(1,0,5.54,2.69,8.48,10.64,1.13);v(0,0,10.66,0,9.12,1.39,5.41);
 v(12,0,10.64,-2.93,2.04,1.21,.48);v(0,0,10.62,-3.26,1.27,.61,.29);
 for(let s of signs){
  v(1,s*3.02,1.56,0,1.62,3.63,5.81);v(4,s*3.02,1.63,-3.33,1.38,.6,.51);
  v(3,s*1.98,3.62,-3.27,3.8,2.43,.57);
  v(13,s*2.42,6.27,-3.22,3.5,2.26,.48);
  for(let j=0;j<3;j++)v(11,s*2.48,5.69+j*.6,-3.5,2.81,.28,.13);
  v(plate,s*3.27,9.12,-3.01,2.42,3.54,1.83);v(1,s*3.27,8.22,-3.92,2.55,1.37,.31);
  v(4,s*3.27,8.89,-4.06,.47,.54,.27);
  const a=s===1?'left':'right',b=s===1?'bootL':'bootR';
  const arm=(m,x,y,z,w,h,d)=>slab(a,m,s*x,y,z,w,h,d);
  const leg=(m,x,y,z,w,h,d)=>slab(b,m,s*x,y,z,w,h,d);
  arm(7,1,.26,0,4.34,4.76,4.51);arm(plate,1.37,-1.41,0,4.44,2.21,5.17);
  let count=t===1?1:t===2?2:3;
  for(let j=0;j<count;j++)arm(j===1?13:2,3.31+j*.21,-.37+j*1.02,0,1.41,1.73,5.07-j*.44);
  arm(4,3.99+(count-1)*.21,(count-1)*1.02,-.31,.28,.39,3.11);
  arm(1,1,6.96,0,4.49,3.18,4.47);arm(2,2.94,6.93,0,1.64,3.56,4.91);
  arm(4,1,8.7,0,4.56,.43,4.59);
  if(t>=3){arm(0,3.52,3.65,0,.62,5.72,1.57);arm(6,3.91,3.71,.12,.41,3.61,.71);arm(0,3.97,3.68,0,.7,1.49,1.7);arm(5,4.36,3.65,0,.15,.61,.72)}
  if(s<0){arm(0,1,6.93,-2.34,2.94,2.72,.72);arm(9,1,6.93,-2.76,2.36,2.11,.22);for(let j=0;j<t;j++)arm(5,1.74-j*.53,6.88,-2.9,.27,1.51,.15)}
  leg(7,.13,9.38,0,4.35,5.3,4.39);leg(0,.14,11.74,-.61,4.61,.78,5.86);
  leg(2,.14,10.78,-2.58,4.56,1.49,2.17);leg(12,.14,10.24,-3.61,4.1,.37,.31);
  leg(plate,.14,7.86,-2.24,3.89,4.35,.95);leg(4,.14,7.19,-2.79,3.75,.41,.22);
  leg(1,2.09,9.1,.12,1,2.53,2.67);leg(3,2.67,9.04,.02,.28,1.42,1.43);
  if(t>=2){leg(plate,.13,5.79,-2.28,3.92,2.8,1.34);leg(3,.13,5.73,-3.05,3.19,1.74,.47)}
  if(t===4){leg(1,2.11,6.28,0,.81,4.81,1.23);leg(5,2.57,6.28,0,.22,3.81,.63);leg(5,.13,10.79,-3.75,2.67,.31,.16)}
 }
 if(t===1){v(0,-1.81,3.62,-3.8,2.98,1.74,.56);v(5,-1.81,3.6,-4.1,2,.29,.12);v(13,0,6.4,3.61,6.58,5.38,1.32)}
 if(t===2){v(1,0,4.88,-3.73,2.7,4.1,.93);for(let j=0;j<3;j++)v(5,0,4.11+j*.75,-4.23,1.68,.37,.17);v(2,0,5.03,3.52,6.64,7.35,1.45)}
 if(t===3||t===4){
  v(1,0,3.92,-3.89,4.76,3.88,1.58);v(0,0,3.91,-4.77,3.56,2.95,.49);
  if(t===4){v(5,0,3.93,-5.11,2.51,2.51,.36);v(9,0,3.93,-5.35,1.66,1.66,.25);v(5,0,3.93,-5.55,.78,.78,.33)}
  else for(let j=0;j<4;j++)v(4,0,2.95+j*.61,-5.09,3.05,.26,.25);
  for(let s of signs){
   v(2,s*2.12,5.15,4.07,3.61,9.07,2.27);v(1,s*2.12,4.91,5.23,2.76,7.18,.72);
   for(let j=0;j<5;j++)v(t===4?5:12,s*2.12,2.12+j*1.39,5.67,2.07,.58,.21);
  }
  v(0,0,4.98,4.45,1.41,10,2.34);v(4,0,4.98,5.72,.62,8.61,.3);
 }
}
for(let i=0;i<7;i++){
 let n=gren[i];boxes=kit[n]=[];atlas(n,[['5e6747','cab69c','7c838c','584372','325877','317c77','592e59'][i],fuse[i],fuse[i]],'item/foundry/');
 let part='shell';const p=(...v)=>slab(part,...v);
 let w=[6,4.5,5.6,4.6,6.4,5,6.1][i],h=[6.7,8.9,8.3,8.7,6.1,8,6.85][i];
 p(1,0,0,0,w-.4,h,w-.4);
 for(let s of signs){p(0,0,s*(h/2-.31),0,w+.08,.82,w+.08);p(2,0,s*(h/2+.24),0,w-.94,.57,w-.94)}
 if(!i){for(let j=0;j<4;j++)for(let k=-1;k<=1;k++)for(let s of signs){let a=j%3===0?2.6:2.86;p(13,k*1.68,(j-1.5)*1.37,s*a,1.49,1.23,.86);p(2,s*a,(j-1.5)*1.37,k*1.68,.86,1.23,1.48)}}
 if(i===1){p(6,0,0,0,w,h-1.6,w);for(let s of signs)for(let j=-1;j<2;j++)for(let k=-1;k<2;k++){p(0,k*1.21,j*1.68,s*2.27,.69,.97,.11);p(0,s*2.27,j*1.68,k*1.21,.11,.97,.69)}}
 if(i===2){p(3,0,0,0,w,h-1.87,w);p(4,0,1.39,0,w+.07,1.47,w+.07);for(let j=-1;j<=1;j++)p(0,0,-1.51+j*.62,0,w+.05,.27,w+.05)}
 if(i===3||i===5){p(9,0,0,0,w,h-1.81,w);for(let s of signs)for(let a of signs){p(2,s*(w/2-.2),0,a*(w/2-.2),.82,h,.82);p(5,s*.87,0,a*w/2,.67,h-2.67,.22);p(5,s*w/2,0,a*.87,.22,h-2.67,.67)}
  if(i===5)for(let j of [-2,0,2])p(3,0,j,0,w+1.01,.57,w+1.01)}
 if(i===4){for(let j=-2;j<=2;j++)p(j%2?5:3,0,j*.9,0,w+(j%2?-.1:.53),.61,w+(j%2?-.1:.53));p(1,0,0,-3.37,2.41,4.71,.74);p(5,0,0,-3.79,1.15,2.68,.26)}
 if(i===6){p(9,0,0,0,6.24,5.17,6.24);for(let s of signs){p(5,0,0,s*3.21,2.41,2.41,.4);p(0,0,0,s*3.5,1.52,1.52,.42);p(5,s*3.21,0,0,.45,3.74,1.01);for(let a of signs)p(3,s*2.88,0,a*2.84,1.18,6.17,1.19)}}
 p(4,0,h/2-.56,0,w+.19,.41,w+.19);
 part='cap';p(1,0,h/2+1.07,0,3.42,1.27,3.36);p(0,.29,h/2+1.79,0,4.36,.55,2.03);
 p(12,2.55,h/2+1.58,0,1.33,.58,1.6);p(12,3.06,h/2+.4,0,.5,2.53,1.53);
 p(12,3.49,h/2-1.88,0,.47,2.21,1.51);p(4,-1.42,h/2+1.23,-1.86,.75,.75,.66);
 for(let j=0;j<10;j++){let phi=j*Math.PI/5;p(6,-2.79+1.19*Math.sin(phi),h/2+.73+1.19*Math.cos(phi),-2.05,.69,.72,.48)}
}
const relics=['eclipse_blade','frenzied_scythe','ward_shield','flashbang_lantern'];
for(let i=0;i<4;i++){
 let n=relics[i];boxes=kit[n]=[];atlas(n,[['433762','edba5a','b481ff'],['743443','c79264','ff5137'],['2c555a','c7984d','65fff5'],['6a502d','ffce65','fff5cf']][i],'item/foundry/');
 const p=(...v)=>slab('relic',...v);
 if(i===0){
  p(1,0,-8,0,1.42,6.41,1.4);p(4,0,-11.42,0,2.13,.91,1.94);p(5,0,-12.1,0,1.2,.88,1.1);
  for(let j=0;j<5;j++)p(8,0,-10.59+j*1.14,0,1.62,.76,1.56);
  p(4,0,-4.75,0,8.52,.88,1.76);p(2,0,-4.26,0,3.54,2.57,2.23);
  for(let s of signs){
   p(4,s*4.12,-4.05,0,1.21,1.54,1.41);p(4,s*4.83,-3.18,0,.81,1.31,1.08);p(5,s*4.86,-2.36,0,.54,.67,.67);
   p(3,s*1.02,2.69,0,1.62,13.54,.97);p(6,s*1.97,1.81,0,.42,11.97,.41);
   p(2,s*1.42,8.94,0,.84,3.16,.83);p(6,s*1.53,9.34,0,.49,2.57,.54);
   p(2,s*.86,10.81,0,1.02,2.75,.71);p(6,s*.92,11.81,0,.49,1.72,.52);
   p(5,0,-4.25,s*1.35,1.48,1.48,.61);p(0,0,-4.25,s*1.72,.8,.82,.16);
  }
  p(0,0,3.54,0,1.39,13.47,1.37);p(5,0,3.81,0,.37,13.74,1.44);p(5,0,11.4,0,.64,3.75,.66);p(6,0,13.73,0,.43,1.04,.42);
 }else if(i===1){
  p(8,3,-2,0,1.49,26.75,1.64);
  for(let j=0;j<8;j++)p(j%3===0?4:1,3,-14+j*3.43,0,1.86,.74,1.98);
  p(2,3,10,0,3.68,4.52,2.98);p(4,3,12.42,0,2.43,.93,2.4);
  for(let j=0;j<10;j++){
   let x=1.11-j*1.42,y=10.14-.09*j*j,w=2.19,h=4.03-j*.18;
   p(j%2?13:2,x,y,0,w,h,1.34-j*.068);p(6,x,y-h/2,0,w,.57,.97-j*.055);
   p(5,x,y+.22,0,w,.31,1.41-j*.068);
   if(j===0||j===3||j===6)p(4,x,y+h/2+.63,0,.83,2.68,.78);
  }
  p(6,-12.48,1.2,0,1.31,2.33,.51);p(6,-13.21,-.19,0,.71,1.54,.41);
  p(1,5.63,9.93,0,2.85,1.91,1.45);p(4,7.42,9.93,0,1.24,.81,.9);
  for(let s of signs){p(0,3,10,s*1.53,2.82,2.76,.48);p(5,3,10,s*1.86,1.94,.76,.32)}
 }else if(i===2){
  p(13,0,1.21,0,13,16,1.83);p(2,0,-7.41,0,10.45,2.27,1.86);p(1,0,-9,0,6.23,1.43,1.79);
  for(let s of signs){
   p(1,s*6.46,1.31,0,1.09,16.91,2.41);p(4,s*6.41,1.42,-1.34,.42,16.42,.34);
   p(12,s*4.86,-7.48,0,1.32,2.73,2.13);p(4,s*3.04,-9.03,0,1.74,1.55,2.18);
   p(1,s*4.45,1.24,-1.11,1.67,15.46,.63);p(4,s*4.53,3.49,-1.53,.39,8.97,.34);
   for(let j=0;j<5;j++){p(6,s*6.36,7.52-j*3.14,-1.67,.67,.66,.28);p(2,s*2.88,6.79-j*2.7,-1.27,1.73,2.43,.48)}
   p(8,s*2,0,1.72,1.11,6.2,1.53);
  }
  p(4,0,9.38,0,13.91,.96,2.51);p(1,0,1,-1.64,5.72,6.12,1.71);p(4,0,1,-2.61,4.86,5.28,.61);p(9,0,1,-3,3.97,4.33,.37);
  p(5,0,1,-3.33,2.81,.61,.41);p(5,0,1,-3.32,.64,3.51,.4);p(4,0,-4.68,-1.57,.73,5.45,.59);
 }else{
  p(5,0,-1,0,5.4,6.89,5.37);
  for(let s of signs){p(2,0,-1+s*3.86,0,7.41,.84,7.41);p(4,0,-1+s*4.59,0,6.3,.77,6.29);for(let t of signs)p(1,s*3.09,-1,t*3.09,.77,7.31,.77)}
  for(let k=0;k<3;k++)p(1,0,-3+k*2,0,6.03,.4,6.04);
  p(2,0,4.26,0,4.49,1.36,4.44);for(let s of signs)p(4,s*2.17,6.11,0,.53,3.35,.67);p(8,0,7.68,0,4.8,.73,1.18);
 }
}
function bounds(bs){let lo=[Infinity,Infinity,Infinity],hi=lo.map(q=>-q);
 for(let b of bs)for(let k=0;k<3;k++){lo[k]=Math.min(lo[k],b[2+k]);hi[k]=Math.max(hi[k],b[2+k]+b[5+k])}
 return [lo.map((x,j)=>(x+hi[j])/2),Math.max(...hi.map((x,j)=>x-lo[j]))]}
function item(n,key,bs,type){
 let [center,extent]=bounds(bs),alpha=14.75/extent,texture='theunseen:'+textures[key].slice(9,-4);
 const el=bs.map(([group,m,x,y,z,w,h,d],j)=>{
  let min=[x,y,z].map((x,k)=>rnd(8+(x-center[k])*alpha)),max=[w,h,d].map((x,k)=>rnd(min[k]+x*alpha));
  let faces={};
  for(let [face,a,b] of [['up',w,d],['down',w,d],['north',w,h],['south',w,h],['west',d,h],['east',d,h]]){
   let u=(m%4)*4+.18,v=4.65+(m>>2)*2.5;
   faces[face]={uv:[u,v,u+Math.max(.32,a/12),v+Math.max(.32,b/12)].map(rnd),texture:'#metal'}
  }
  return {name:group+'_'+j,from:min,to:max,faces}
 });
 let dp=(rot,xyz,scale)=>({rotation:rot,translation:xyz,scale:[scale,scale,scale]});
 let display={gui:dp([19,151,-7],[0,0,0],.89),ground:dp([0,0,0],[0,2,0],.48),fixed:dp([0,180,0],[0,0,0],.81)};
 if(type==='long')display.gui=dp([8,169,32],[0,0,0],1.11);
 for(let s of signs){
  const suffix=s===1?'righthand':'lefthand';
  let fp=dp([0,151*s,0],[0,.8,0],.46),tp=dp([0,150*s,0],[0,2,1],.43);
  if(type==='long'){
   fp=dp([2,-32*s,18*s],[0,3,0],n==='frenzied_scythe'?1.16:1.04);
   tp=dp([2,-54*s,38*s],[0,5,0],n==='frenzied_scythe'?1.73:1.41);
  }else if(type==='shield'||type==='guard'){
   const guard=type==='guard';fp=dp([0,(guard?168:137)*s,guard?0:6*s],[guard?-5:-1,guard?1:-1,-1],guard?1.12:.9);tp=dp([0,90*s,0],[0,2,0],1.16);
  }else if(type==='gr'){fp=dp([6,147*s,-7*s],[0,.1,0],.41);tp=dp([0,142*s,0],[0,1,0],.34)}
  display['firstperson_'+suffix]=fp;display['thirdperson_'+suffix]=tp;
 }
 let data={gui_light:'side',textures:{metal:texture,particle:texture},display,elements:el};
 if(type==='shield')data.overrides=[{predicate:{blocking:1},model:'theunseen:item/ward_shield_blocking'}];
 write('models/item/'+n+'.json',JSON.stringify(data));
}
for(let n of gren)item(n,n,kit[n],'gr');
for(let [i,n] of relics.entries()){
 let type=i<2?'long':i===2?'shield':'lamp';
 for(let suffix of ['','_2d','_3d'])item(n+suffix,n,kit[n],type);
 if(i===2)for(let suffix of ['','_3d'])item(n+'_blocking'+suffix,n,kit[n],'guard');
}
for(let t=1;t<=4;t++){
 let key='nightfall_mk'+t,tex=key+'_layer_1',bs=kit[key];
 for(let [slot,parts] of Object.entries({helmet:['helmet'],chestplate:['chest','left','right'],boots:['bootL','bootR']})){
  let b=bs.filter(v=>parts.includes(v[0])).map(([g,m,x,y,z,w,h,d])=>[g,m,x+({left:5,right:-5,bootL:2,bootR:-2}[g]||0),-y-h-(['left','right'].includes(g)?2:0),z,w,h,d]);
  item(key+'_'+slot,tex,b,'armour');
 }
}
const attachments={scope:'opticScope',reflex:'opticReflex',suppressor:'barrelSuppressor',flashlight:'barrelFlashlight',laser:'barrelLaser',extended_mag:'extMag',energy_module:'coreEnergy',anti_paranormal_amp:'coreAntiP'};
for(let [slot,p] of Object.entries(attachments))item('attach_'+slot,ids[3],kit[ids[3]].filter(v=>v[0]===p),'accessory');
let src='package com.theunseen.client.nightfall;\nimport com.theunseen.client.nightfall.model.AbstractNightfallWeaponModel;\nimport net.minecraft.client.renderer.entity.model.BipedModel;\nimport net.minecraft.client.renderer.model.ModelRenderer;\npublic final class Foundry {\n';
let gen=(bs,armor)=>bs.map(([g,m,...v])=>'  AbstractNightfallWeaponModel.addBox(a.'+(armor?armour[g]:g)+','+(64*(m%4)+1)+','+(73+40*(m>>2))+','+v.map(q=>q+'f').join(',')+');').join('\n');
src+=' public static AbstractNightfallWeaponModel weapon(AbstractNightfallWeaponModel a){switch(a.id){\n'+ids.map((n,i)=>' case "'+n+'":gun'+i+'(a);break;').join('\n')+'\n default:throw new IllegalArgumentException(a.id); }return a;}\n';
for(let [i,n] of ids.entries())src+=' private static void gun'+i+'(AbstractNightfallWeaponModel a){\n'+gen(kit[n],false)+'\n }\n';
src+=' public static void suit(BipedModel a,int t){switch(t){\n';
for(let i=1;i<=4;i++)src+=' case '+i+':\n'+gen(kit['nightfall_mk'+i],true)+'\n break;\n';
fs.writeFileSync('src/Foundry.java',src+' }}\n}\n');
fs.writeFileSync('kit.json',JSON.stringify({ids,kit,gren,relics,materials,textures,attachments}));
console.log(Object.entries(kit).map(([k,b])=>k+' '+b.length).join('\n'));
