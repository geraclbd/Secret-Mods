package com.theunseen.horror;
import org.junit.Test;
import static org.junit.Assert.*;
public class RememberTest {
    @Test public void fearBounds(){assertEquals(0,RememberDirector.fear(5,false,false,true));assertEquals(100,RememberDirector.fear(99,true,true,true));}
    @Test public void calmAndStress(){assertEquals(43,RememberDirector.fear(50,false,false,false));assertEquals(69,RememberDirector.fear(50,true,true,true));}
    @Test public void routes(){for(int x=-5;x<=5;x++)assertTrue(RememberDirector.aisle(x,0));for(int z=-3;z<=0;z++)for(int x:new int[]{-5,5})assertTrue(RememberDirector.aisle(x,z));for(int z=1;z<=5;z++)assertTrue(RememberDirector.aisle(0,z));assertFalse(RememberDirector.aisle(3,2));}
    @Test public void broadcasts(){for(int i=1;i<=21;i++)assertEquals(i/5,RememberDirector.chapter(i));}
}
