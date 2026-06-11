import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

/**
 * Duke's Byte Dodge — a minimal Java game starring Duke, the Java mascot.
 *
 * Gameplay: Dodge falling corrupt bytes raining down from cyberspace.
 * LEFT/RIGHT arrow keys move Duke. Each dodged byte scores a point.
 * Speed increases every 10 points. Three lives. Press SPACE to start.
 *
 * Size discipline: single .class file, zero asset files, no libraries.
 * Rendering is pure AWT/Swing primitives — no image files required.
 *
 * Official measured size: target/classes/DukeGame.class
 */
public final class DukeGame extends JPanel implements ActionListener, KeyListener {

    private static final int W=400,H=500,MS=16,DW=32,DH=40,FLOOR=H-80,SPD=5,BW=12,N=8;

    // Palette as packed RGB; c(i) creates Color on demand — avoids constant-pool bloat from named fields
    private static final int[] P={0x0A0A1E,0x1A1A3E,0xF5A623,0xCC2222,0x1A1A1A,
                                   0x00FF88, 0x007744, 0xFF4444, 0xF5A623};
    private static Color c(int i){return new Color(P[i]);}

    private static final char[] HEX="0123456789ABCDEF".toCharArray();

    private int  dukeX=W/2-DW/2,score,lives=3,level=1;
    private long frame;
    private boolean lft,rgt,dead,on;
    private final int[]  bt =new int[N*4];
    private final Random rng=new Random();
    private final Timer  clk;

    public DukeGame(){
        setPreferredSize(new Dimension(W,H));setBackground(c(0));
        setFocusable(true);addKeyListener(this);
        fill(true);clk=new Timer(MS,this);clk.start();
    }

    private void fill(boolean s){for(int i=0;i<N;i++)put(i,s);}

    private void put(int i,boolean s){
        int b=i*4;
        bt[b]=rng.nextInt(W-BW);bt[b+1]=s?-rng.nextInt(H):-BW;
        bt[b+2]=2+level+rng.nextInt(2);bt[b+3]=rng.nextInt(HEX.length);
    }

    @Override public void actionPerformed(ActionEvent e){
        if(!on||dead){repaint();return;}
        frame++;
        if(lft&&dukeX>0)    dukeX-=SPD;
        if(rgt&&dukeX<W-DW) dukeX+=SPD;
        for(int i=0;i<N;i++){
            int b=i*4;bt[b+1]+=bt[b+2];
            if(frame%8==0)bt[b+3]=rng.nextInt(HEX.length);
            if(bt[b+1]>H){put(i,false);score++;if(score%10==0)level=Math.min(level+1,8);continue;}
            if(bt[b]<dukeX+DW-4&&bt[b]+BW>dukeX+4&&bt[b+1]<FLOOR+DH-4&&bt[b+1]+BW>FLOOR+4){
                put(i,false);if(--lives<=0){dead=true;clk.stop();}
            }
        }
        repaint();
    }

    /** Duke drawn entirely from AWT primitives — hat, head, body, legs, eye, star badge. */
    private void duke(Graphics2D g,int x,int y){
        g.setColor(c(3));g.fillRoundRect(x+4,y,24,10,6,6);g.fillRect(x+2,y+7,28,5);
        g.setColor(c(2));g.fillOval(x+6,y+10,20,20);g.fillRoundRect(x+4,y+26,24,12,4,4);
        g.fillRect(x+6,y+35,8,5);g.fillRect(x+18,y+35,8,5);
        g.setColor(c(4));
        if((frame/30)%10==0)g.drawLine(x+12,y+18,x+16,y+18);else g.fillOval(x+11,y+16,5,5);
        g.setColor(Color.WHITE);g.setFont(new Font(Font.SANS_SERIF,Font.BOLD,9));g.drawString("\u2605",x+11,y+34);
    }

    @Override protected void paintComponent(Graphics g0){
        super.paintComponent(g0);
        Graphics2D g=(Graphics2D)g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,     RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(c(1));
        for(int x=0;x<W;x+=40)g.drawLine(x,0,x,H);
        for(int y=0;y<H;y+=40)g.drawLine(0,y,W,y);

        if(!on){
            duke(g,W/2-16,H/2-80);
            g.setFont(new Font(Font.MONOSPACED,Font.BOLD,28));g.setColor(c(8));g.drawString("DUKE'S",W/2-72,H/2+10);
            g.setFont(new Font(Font.MONOSPACED,Font.BOLD,22));g.setColor(c(5));g.drawString("BYTE DODGE",W/2-80,H/2+38);
            g.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));g.setColor(c(5));
            g.drawString("Dodge the corrupt bytes!",W/2-88,H/2+70);
            g.drawString("[ LEFT / RIGHT ] to move",W/2-88,H/2+88);
            g.drawString("Press SPACE to begin",    W/2-75,H/2+120);
            g.setFont(new Font(Font.MONOSPACED,Font.BOLD,11));
            for(int i=0;i<N;i++){g.setColor(c(5));g.drawChars(HEX,bt[i*4+3],1,bt[i*4],(int)((frame*1.5+i*60)%H));}
            return;
        }

        g.setFont(new Font(Font.MONOSPACED,Font.BOLD,11));
        for(int i=0;i<N;i++){
            int bx=bt[i*4],by=bt[i*4+1];
            g.setColor(c(6));g.fillRoundRect(bx,by,BW,BW,3,3);
            g.setColor(c(5));g.drawRoundRect(bx,by,BW,BW,3,3);
            g.drawChars(HEX,bt[i*4+3],1,bx+2,by+10);
        }
        duke(g,dukeX,FLOOR);
        g.setFont(new Font(Font.MONOSPACED,Font.BOLD,13));g.setColor(Color.WHITE);
        g.drawString("SCORE: "+score,10,20);g.drawString("LVL:"+level,W-70,20);
        for(int i=0;i<lives;i++){g.setColor(c(7));g.fillOval(10+i*18,28,14,14);g.setColor(c(3));g.fillRect(10+i*18,26,14,4);}

        if(dead){
            g.setColor(new Color(0,0,0,160));g.fillRect(0,0,W,H);
            g.setFont(new Font(Font.MONOSPACED,Font.BOLD,32));g.setColor(c(7));g.drawString("GAME OVER",W/2-112,H/2-20);
            g.setFont(new Font(Font.MONOSPACED,Font.BOLD,16));g.setColor(Color.WHITE);
            g.drawString("FINAL SCORE: "+score, W/2-80,H/2+20);
            g.drawString("LEVEL REACHED: "+level,W/2-80,H/2+44);
            g.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));g.setColor(c(5));
            g.drawString("Press SPACE to retry",W/2-72,H/2+80);
        }
    }

    @Override public void keyPressed(KeyEvent e){
        int k=e.getKeyCode();
        if(k==KeyEvent.VK_LEFT) lft=true;
        if(k==KeyEvent.VK_RIGHT)rgt=true;
        if(k==KeyEvent.VK_SPACE&&(!on||dead)){
            score=0;lives=3;level=1;frame=0;dead=false;on=true;
            dukeX=W/2-DW/2;fill(false);if(!clk.isRunning())clk.start();
        }
    }
    @Override public void keyReleased(KeyEvent e){
        int k=e.getKeyCode();if(k==KeyEvent.VK_LEFT)lft=false;if(k==KeyEvent.VK_RIGHT)rgt=false;
    }
    @Override public void keyTyped(KeyEvent e){}

    public static void main(String[] args){
        SwingUtilities.invokeLater(()->{
            JFrame w=new JFrame("Duke's Byte Dodge");
            w.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);w.setResizable(false);
            DukeGame gp=new DukeGame();w.add(gp);w.pack();
            w.setLocationRelativeTo(null);w.setVisible(true);gp.requestFocusInWindow();
        });
    }
}
