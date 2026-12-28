const fs=require('fs'),{createCanvas,loadImage}=require('@napi-rs/canvas'),D=require('./studio.json');
const W=1152,H=864,C=createCanvas(W,H),g=C.getContext('2d');
const ice='#eaf3f3',frost='#9faeb8',mint='#8ae3cc',line='#32414b';
const sub=['Пистолет','Дробовик','Автомат','Карабин','Пистолет-пулемёт','Винтовка','Пулемёт','Импульсное оружие','Энергетическое оружие'];
const gear=['Разведчик','Штурмовик','Бастион','Экзокостюм','Осколочная','Светошумовая','Дымовая','Ультрафиолет','ЭМИ','Стазис','Бездна','Клинок Затмения','Коса Безумия','Щит Изгнанника','Фонарь-Вспышка'];
const text=(t,x,y,s,c=ice,b=false,a='left')=>{g.fillStyle=c;g.font=(b?'bold ':'')+s+'px "DejaVu Sans"';g.textAlign=a;g.fillText(t,x,y)};
const rect=(x,y,w,h,c)=>{g.fillStyle=c;g.fillRect(x,y,w,h)};
function frame(src,b,f){
 let accent=b<3?'#ffc36c':mint;
 rect(0,0,W,H,'#0c1419');text('NIGHTFALL',44,57,28,ice,true);text('FOUNDRY   /   01',256,56,16,accent,true);
 text(['Оружие','Оружие','Оружие','Броня','Гранаты','Артефакты'][b].toUpperCase(),942,56,16,frost,true,'right');
 text('0'+(b+1)+'   /   06',1108,56,19,ice,true,'right');
 let first=[0,3,6,9,13,20][b],num=[3,3,3,4,7,4][b];
 for(let i=0;i<num;i++){
  let idx=first+i,[id,parts,key]=D.titles[idx],[sx,sy,sw,sh]=D.layout[id],col='#'+D.materials[key][4];
  let isGun=b<3,cols=isGun?1:b===4?(i<4?4:3):2;
  let dx=isGun?0:b===4&&i>=4?i-4:i%cols,dy=isGun?i:b===4?+(i>=4):Math.floor(i/cols);
  let w=1080/cols,h=isGun?231:346.5,x=36+dx*w,y=88+dy*h;
  let px=x+(isGun?716:w*.5),py=y+h*.5-(isGun?0:26);
  let bg=g.createRadialGradient(px,py,0,px,py,isGun?480:w*.81);bg.addColorStop(0,'#2c3d46');bg.addColorStop(1,'#111d24');rect(x+3,y+3,w-6,h-6,bg);
  let scale=isGun?.807:Math.min((w-25)/sw,(h-67)/sh);
  g.drawImage(src,Math.round(sx),sy,Math.round(sx+sw)-Math.round(sx),sh,px-sw*scale/2,py-sh*scale/2,sw*scale,sh*scale);
  if(isGun){
   let [code,label]=id.split('_');text(code.toUpperCase(),x+35,y+73,16,col,true);
   text(label[0].toUpperCase()+label.slice(1),x+34,y+121,34,ice,true);
   text(sub[idx],x+34,y+158,17,frost);
  }else{
   let code=idx<13?'MK–'+['I','II','III','IV'][idx-9]:idx<20?'NF / '+id.split('_')[1].toUpperCase():'R–0'+(idx-19);
   text(code,x+21,y+35,14,col,true);
   text(gear[idx-9],px,y+h-25,b===4?19:22,ice,true,'center');
  }
 }
 text(b<3?f<16?'Выстрел':f<66?'Перезарядка':'Осмотр':'Обзор моделей',44,831,17,ice,true);
 rect(330,820,778,3,line);rect(330,820,778*f/90,3,accent);
}
(async()=>{
 fs.mkdirSync('shots',{recursive:true});
 for(let f=1;f<=90;f++){
  let src=await loadImage('frames/f'+String(f).padStart(4,'0')+'.png');
  for(let b=0;b<6;b++){
   frame(src,b,f);fs.writeFileSync('shots/s'+String(90*b+f).padStart(4,'0')+'.jpg',C.toBuffer('image/jpeg',96));
  }
  if(f%15===0)console.log(f)
 }
})().catch(err=>{console.error(err);process.exit(1)});
