import java.awt.image.BufferedImage;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
class Bake{
 static int sat(double x){return Math.max(0,Math.min(255,(int)x));}
 public static void main(String[] args)throws Exception{
  var tex=ImageIO.read(new File("material.png"));
  int[] colors={0x1d1922,0x762236,0xb0977c,0xdc482f,0xead8ae,0xffca76,0x314654,0x0d1523};
  var img=new BufferedImage(256,256,2);
  for(int y=0;y<256;y++)for(int x=0;x<256;x++){
   int id=x/128+y/64*2,c=colors[id],u=x%128,v=y%64;
   int ref=tex.getRGB((id%2==1?tex.getWidth()/2:0)+10+u*3,40+v*5+id*17);
   double k=(id==5?1.08:.84+.16*Math.sin(x*.45)+((ref>>8&255)-(id%2==0?80:30))*.003);
   img.setRGB(x,y,0xff000000|sat((c>>16)*k)<<16|sat((c>>8&255)*k)<<8|sat((c&255)*k));
  }
  ImageIO.write(img,"PNG",new File("other_you_echo.png"));
  try(var f=new ZipFile("base.jar")){java.nio.file.Files.write(java.nio.file.Path.of("skin.png"),f.getInputStream(f.getEntry("assets/theunseen/textures/entity/other_you.png")).readAllBytes());}
 }
}
