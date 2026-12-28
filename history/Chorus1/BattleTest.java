import com.theunseen.hunt.Chorus;
import com.theunseen.entity.ai.AbstractAdvancedHorrorEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
class BattleTest{
 public static void main(String[] args){
  int cases=0;
  double[] reach={2.1,2.4,3.1,2.6,2.4,2.3};int[] wind={8,7,12,10,8,9};
  for(int j=0;j<6;j++)for(int scenario=0;scenario<10;scenario++){
   var e=new AbstractAdvancedHorrorEntity();var p=new ServerPlayerEntity();
   e.see=true;p.x=reach[j]-.04;
   int t=wind[j];double r=reach[j];
   assert !Chorus.ready(e,p,t,r)&&e.action==t+6;
   for(int f=1;f<t;f++){e.field_70173_aa=f;Chorus.check(e);assert !Chorus.ready(e,p,t,r);}
   e.field_70173_aa=t;
   switch(scenario){
    case 1:e.see=false;break;
    case 2:p.alive=false;break;
    case 3:p.spectate=true;break;
    case 4:p.x=r+.001;break;
    case 5:p.x=Double.NaN;break;
    case 6:p=new ServerPlayerEntity();break;
    case 7:e.field_70173_aa+=4;break;
    case 8:e.field_70173_aa+=3;break;
    case 9:e.field_70173_aa=-1;break;
   }
   Chorus.check(e);
   assert Chorus.ready(e,p,t,r)==(scenario==0||scenario==8):scenario;
   assert !Chorus.ready(e,p,t,r);cases++;
  }
  System.out.println("PASS "+cases+" windup cases including changed targets, loss of sight, tick slip and duplicate calls");
  int seq=0;
  for(int i=0;i<60;i++){
   seq=Chorus.next(seq,14);assert seq==i%3+1;
   assert Chorus.next(seq,6)==seq&&Chorus.next(seq,0)==seq;
  }
  int calls=0;
  for(int kind:new int[]{0,2,3,4,5,6,8,9,11,12,13,14,15,17}){
   var e=new AbstractAdvancedHorrorEntity();
   for(int v=1;v<=3;v++)for(int mode=0;mode<5;mode++){
    var p=new ServerPlayerEntity();p.x=mode==2?0:mode==3?6:1.9;p.immune=mode==1;p.alive=mode!=4;
    assert Chorus.contact(p,null,7,e,kind,v)==!p.immune;
    assert p.damage==(p.immune?0:7)&&p.vy==0;
    assert p.field_70133_I==(mode==0&&v!=1);
    if(p.field_70133_I){
     if(v==2)assert p.vx==0&&Math.abs(p.vz)>.16;
     if(v==3)assert (p.vx<0)==java.util.Set.of(0,4,8,9,11,17).contains(kind);
    }else assert p.vx==0&&p.vz==0;
    calls++;
   }
  }
  System.out.println("PASS "+calls+" damage and motion scenarios / 14 species + 60 move changes");
 }
}
