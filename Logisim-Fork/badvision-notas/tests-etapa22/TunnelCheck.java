import java.awt.*; import java.awt.image.BufferedImage; import java.io.File; import java.util.*;
import com.cburch.logisim.circuit.*; import com.cburch.logisim.comp.*; import com.cburch.logisim.comp.Component;
import com.cburch.logisim.data.*; import com.cburch.logisim.file.*; import com.cburch.logisim.instance.*;
import com.cburch.logisim.proj.Project; import com.cburch.logisim.tools.*;
public class TunnelCheck {
  static int fails=0; static void ck(boolean ok,String w){System.out.println((ok?"OK   ":"FAIL ")+w); if(!ok)fails++;}
  @SuppressWarnings("unchecked")
  public static void main(String[] a) throws Exception {
    System.setProperty("java.awt.headless","true");
    Loader loader=new Loader(null); LogisimFile file=LogisimFile.createNew(loader);
    for(Library l:loader.getBuiltin().getLibraries()) file.addLibrary(l);
    Project proj=new Project(file); Library wiring=null; for(Library l:file.getLibraries()) if(l.getName().equals("Wiring")) wiring=l;
    ComponentFactory tf=((AddTool)wiring.getTool("Tunnel")).getFactory();
    Circuit c=file.getMainCircuit(); CircuitMutation m=new CircuitMutation(c);
    String[] names={"themeA","customB"}; 
    for(int i=0;i<2;i++){ AttributeSet at=tf.createAttributeSet(); at.setValue(StdAttr.LABEL,names[i]); at.setValue(StdAttr.FACING,Direction.WEST);
      if(i==1){ Attribute<Object> mode=null,fill=null,line=null,txt=null;
        for(Attribute<?> x:at.getAttributes()){ String n=x.getName(); if(n.equals("tunnelColorMode"))mode=(Attribute<Object>)x; if(n.equals("tunnelFill"))fill=(Attribute<Object>)x; if(n.equals("tunnelLine"))line=(Attribute<Object>)x; if(n.equals("tunnelText"))txt=(Attribute<Object>)x;}
        ck(mode!=null&&fill!=null&&line!=null&&txt!=null,"4 atributos novos presentes");
        java.lang.reflect.Field cf=Class.forName("com.cburch.logisim.std.wiring.TunnelAttributes").getDeclaredField("ATTR_COLORS_CUSTOM"); cf.setAccessible(true); Object custom=cf.get(null);
        at.setValue(mode,custom); at.setValue(fill,new Color(0xFF,0x66,0x00)); at.setValue(line,new Color(0x00,0x33,0xCC)); at.setValue(txt,new Color(0x00,0x80,0x00)); }
      m.add(tf.createComponent(Location.create(100+i*120,100),at)); }
    m.execute(proj);
    // render
    BufferedImage img=new BufferedImage(300,200,BufferedImage.TYPE_INT_ARGB); Graphics2D g=img.createGraphics(); g.setColor(Color.DARK_GRAY); g.fillRect(0,0,300,200);
    ComponentDrawContext ctx=new ComponentDrawContext(new javax.swing.JPanel(),c,proj.getCircuitState(),g,g); c.draw(ctx,null); g.dispose();
    javax.imageio.ImageIO.write(img,"png",new File(a[0]));
    // pixels: theme tunnel (white box) vs custom (orange box). sample inside each box
    int themePx=0,customPx=0;
    for(int x=0;x<300;x++)for(int y=0;y<200;y++){int p=img.getRGB(x,y)&0xFFFFFF; if(p==0xFFFFFF)themePx++; if(p==0xFF6600)customPx++;}
    ck(themePx>50,"túnel no modo tema usa o preenchimento do tema (branco por padrão): "+themePx+" px");
    ck(customPx>50,"túnel personalizado usa laranja: "+customPx+" px");
    // save and reload
    File out=new File(a[1]); ck(file.getLoader().save(file,out),"salvou .circ");
    String xml=new String(java.nio.file.Files.readAllBytes(out.toPath()),"UTF-8");
    ck(xml.contains("tunnelFill")&&xml.contains("#ff6600"),"cor personalizada gravada no arquivo");
    int n=0, idx=-1; while((idx=xml.indexOf("tunnelFill",idx+1))>=0)n++; ck(n==1,"túnel no modo tema não grava atributos de cor extras (ocorrências: "+n+")");
    LogisimFile f2=LogisimFile.load(out,new Loader(null)); int found=0;
    for(Component k:f2.getMainCircuit().getNonWires()){ if(k.getFactory().getName().equals("Tunnel")){ AttributeSet s=k.getAttributeSet(); String lab=s.getValue(StdAttr.LABEL); Color fc=null; for(Attribute<?> x:s.getAttributes()) if(x.getName().equals("tunnelFill")) fc=(Color)s.getValue(x);
       if(lab.equals("customB")){ ck(new Color(0xFF,0x66,0x00).equals(fc),"recarregou cor personalizada"); found++; } else { ck(Color.WHITE.equals(fc),"recarregou túnel de tema com padrão"); found++; } } }
    ck(found==2,"2 túneis recarregados");
    System.out.println(fails==0?"TUDO OK":"FALHAS: "+fails); System.exit(fails==0?0:1);
  }
}
