const {createCanvas,loadImage}=require('@napi-rs/canvas'),fs=require('fs');
const [groups,ru]=require('./stage/cast.json');
const labels=['Ловчие жвалы','Костяные горны','Серповидные лапы','Разлом маски','Створки лица','Клинки предплечий','Рёберная пасть','Разветвлённая корона','Грудная пасть','Осколки орбиты','Спинные крюки','Цепкие корни','Вторая пара рук','Подвижная улыбка','Глазные стебли','Лопаточные шипы','Раскрывающийся венец','Тянущиеся рукава'];
const W=1152,H=648,c=createCanvas(W,H),g=c.getContext('2d');
const text=(t,x,y,s,col,align='left',bold=false)=>{g.fillStyle=col;g.font=(bold?'bold ':'')+s+'px "DejaVu Sans"';g.textAlign=align;g.fillText(t,x,y)};
const rect=(x,y,w,h,col)=>{g.fillStyle=col;g.fillRect(x,y,w,h)};
const dim='#97acba',white='#eaf3f2',ice='#9ad6da',gold='#ec9563';
function draw(im,r,f){
 rect(0,0,W,H,'#080e15');
 for(let i=0;i<3;i++){
  const id=groups[r][i],x=192+384*i;
  const glow=g.createRadialGradient(x,300,0,x,300,260);
  glow.addColorStop(0,'#2a404b');glow.addColorStop(.64,'#15242d');glow.addColorStop(1,'#0a1119');
  rect(x-192,78,384,420,glow);
  const a=g.createRadialGradient(x,0,0,x,0,106);a.addColorStop(0,'#0000009e');a.addColorStop(1,'#00000000');
  g.save();g.translate(0,id==0?380:id==2?425:458);g.scale(1,.125);rect(x-110,-106,220,212,a);g.restore();
  g.drawImage(im,(r%2*3+i)*360,Math.floor(r/2)*396,360,396,x-180,86,360,396);
  text(ru[id],x,541,23,white,'center',true);text(labels[id],x,569,16,dim,'center');
  if(i)rect(x-192,98,1,382,'#31434c')
 }
 text('THE UNSEEN',34,48,25,white,'left',true);text('CHORUS   /   01',238,47,15,gold,'left',true);
 text('БЕСТИАРИЙ',W-142,47,14,dim,'right',true);text('0'+(r+1)+'   /   06',W-34,48,17,ice,'right',true);
 for(let i=0;i<6;i++)rect(34+i*181,606,176,3,i<r?'#966042':'#24323a');
 rect(34+r*181,606,176*f/112,3,gold);
}
(async()=>{
 if(process.argv[2]){let f=+process.argv[2];draw(await loadImage('frames/f'+String(f).padStart(4,'0')+'.png'),+(process.argv[3]||0),f);fs.writeFileSync('sample.jpg',c.toBuffer('image/jpeg',90));return}
 for(let r=0;r<6;r++)for(let f=1;f<=112;f++){
  let im=await loadImage('frames/f'+String(f).padStart(4,'0')+'.png');
  draw(im,r,f);
  if(!process.stdout.write(c.data()))await new Promise(ok=>process.stdout.once('drain',ok));
 }
})().catch(err=>{console.error(err);process.exit(1)})
