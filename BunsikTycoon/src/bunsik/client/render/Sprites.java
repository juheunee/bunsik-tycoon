package bunsik.client.render;

import bunsik.common.*;
import bunsik.common.Menu;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Locale;

/** 프로젝트 픽셀 리소스와 누락 시 Java2D 대체 그림. */
public final class Sprites {
    private Sprites() { }
    private static final Font PIXEL_FONT = loadFont();
    private static Font loadFont() {
        try (InputStream in = Sprites.class.getResourceAsStream("/fonts/DOSMyungjo.ttf")) {
            if (in == null) return new Font("Malgun Gothic", Font.PLAIN, 12);
            return Font.createFont(Font.TRUETYPE_FONT, in);
        } catch (Exception e) {
            return new Font("Malgun Gothic", Font.PLAIN, 12);
        }
    }
    public static Font font(int size, int style) { return PIXEL_FONT.deriveFont(style, (float)size); }
    private static String supportedText(String value) {
        return value.replace("·", "|").replace("…", "...").replace("←", "<-")
                .replace("→", "->").replace("▲", "^").replace("▼", "v").replace("♯", "#");
    }
    private static final java.util.Map<String, java.util.Optional<java.awt.image.BufferedImage>> images = new java.util.HashMap<>();
    private static final java.util.Map<Menu,Rectangle> foodBounds = new java.util.EnumMap<>(Menu.class);
    private static final java.util.Map<String,BufferedImage> scaledFood = new java.util.HashMap<>();
    private static final BufferedImage EMPTY_DISH = emptyDishArt();
    /** 준비된 클래스패스 리소스만 읽는다. 없거나 손상됐으면 도형 렌더링을 유지한다. */
    public static synchronized java.util.Optional<java.awt.image.BufferedImage> image(String path) {
        return images.computeIfAbsent(path, key -> {
            var resource = Sprites.class.getResource(key);
            if (resource == null) return java.util.Optional.empty();
            try { return java.util.Optional.ofNullable(javax.imageio.ImageIO.read(resource)); }
            catch (java.io.IOException e) { return java.util.Optional.empty(); }
        });
    }
    public static final Color RED=new Color(217,54,37), INK=new Color(65,39,24), YELLOW=new Color(255,208,62);
    private static final java.util.Optional<BufferedImage> CHEF_ART =
            image("/sprites/chef-pixel.png").map(Sprites::chefHeadArt);
    public static void quality(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }
    public static void text(Graphics2D g,String value,int x,int y,int size,Color color) {
        g.setFont(font(size, Font.BOLD)); g.setColor(color); g.drawString(supportedText(value),x,y);
    }
    public static void center(Graphics2D g,String value,int x,int y,int size,Color color) {
        g.setFont(font(size, Font.BOLD)); g.setColor(color);
        String display = supportedText(value);
        g.drawString(display,x-g.getFontMetrics().stringWidth(display)/2,y);
    }
    public static void rounded(Graphics2D g,int x,int y,int w,int h,int radius,Color fill,Color stroke) {
        g.setColor(fill); g.fillRoundRect(x,y,w,h,radius,radius);
        if(stroke!=null) { g.setColor(stroke); g.setStroke(new BasicStroke(2)); g.drawRoundRect(x,y,w,h,radius,radius); }
    }
    public static void plate(Graphics2D source,Menu menu,int x,int y,int diameter) {
        if (menu == null) {
            Graphics2D pixels = (Graphics2D)source.create();
            pixels.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            pixels.drawImage(EMPTY_DISH,x-diameter/2,y-diameter/2,diameter,diameter,null);
            pixels.dispose();
            return;
        }
        if (menu != null) {
            var food = image("/food/" + menu.name().toLowerCase(Locale.ROOT) + ".png");
            if (food.isPresent()) {
                Graphics2D pixels = (Graphics2D)source.create();
                pixels.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                pixels.drawImage(food.get(), x-diameter/2, y-diameter/2, diameter, diameter, null);
                pixels.dispose();
                return;
            }
        }
        Graphics2D g=(Graphics2D)source.create(); g.translate(x-diameter/2.0,y-diameter/2.0); g.scale(diameter/100.0,diameter/100.0);
        g.setColor(new Color(0,0,0,35)); g.fillOval(3,8,98,92);
        g.setColor(new Color(83,157,84)); g.fillOval(0,0,98,92);
        g.setColor(new Color(129,198,125)); g.fillOval(4,4,90,84);
        g.setColor(new Color(244,251,238)); g.fillOval(13,12,72,65);
        if(menu!=null) switch(menu) {
            case TTEOKBOKKI -> {
                g.setColor(new Color(217,48,30)); g.fillOval(17,16,64,57);
                for(int i=0;i<9;i++) {
                    double a=i*2.4; int px=43+(int)(Math.cos(a)*21),py=40+(int)(Math.sin(a)*17);
                    Graphics2D food=(Graphics2D)g.create(); food.rotate(a,px+9,py+3);
                    rounded(food,px,py,23,7,6,new Color(255,231,188),new Color(239,163,119)); food.dispose();
                }
                g.setColor(new Color(79,153,73)); g.fillRect(31,29,7,4);g.fillRect(62,55,7,4);
            }
            case GIMBAP -> {
                for(int i=0;i<7;i++) { double a=i*Math.PI/3; int px=i==6?49:49+(int)(Math.cos(a)*23),py=i==6?44:44+(int)(Math.sin(a)*19);
                    g.setColor(new Color(29,58,35));g.fillOval(px-10,py-9,20,18);g.setColor(Color.WHITE);g.fillOval(px-8,py-7,16,14);
                    g.setColor(YELLOW);g.fillOval(px-4,py-4,6,5);g.setColor(RED);g.fillOval(px+2,py,4,4);g.setColor(new Color(61,146,64));g.fillOval(px-5,py+2,4,4);
                }
            }
            case SUNDAE -> { for(int i=0;i<8;i++) { double a=i*2.4;int px=43+(int)(Math.cos(a)*22),py=36+(int)(Math.sin(a)*20);
                g.setColor(new Color(62,28,39));g.fillOval(px-8,py-5,18,13);g.setColor(new Color(137,83,101));g.drawOval(px-4,py-2,6,5); }
            }
            case TWIGIM -> { for(int i=0;i<5;i++) { Graphics2D food=(Graphics2D)g.create();food.rotate(i*.6,50,45);
                rounded(food,25+i*4,22+i*7,32,11,7,new Color(228,162,49),new Color(205,142,31));
                food.setColor(new Color(255,220,126));for(int j=0;j<4;j++)food.fillOval(29+i*4+j*6,25+i*7,2,2);food.dispose(); }
            }
            case EOMUK -> { for(int i=0;i<3;i++) {g.setColor(new Color(145,102,47));g.setStroke(new BasicStroke(2));g.drawLine(27+i*16,70,62+i*12,15);
                for(int j=0;j<3;j++)rounded(g,23+i*16+j*6,49-j*10,18,11,3,new Color(242,207,139),new Color(207,166,95));}
            }
        }
        g.dispose();
    }
    private static BufferedImage emptyDishArt() {
        BufferedImage art = new BufferedImage(32,32,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = art.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setColor(new Color(58,43,36,80));g.fillOval(3,13,26,13);
        g.setColor(new Color(61,83,93));g.fillOval(2,9,28,15);
        g.setColor(new Color(157,185,190));g.fillOval(3,8,26,14);
        g.setColor(new Color(241,246,236));g.fillOval(6,10,20,9);
        g.setColor(new Color(204,114,72));g.fillRect(15,14,2,2);
        g.dispose();
        return art;
    }
    /** 투명 여백을 제외해 메뉴판 안에서 음식 자체가 크게 보이도록 그린다. */
    private static void menuFood(Graphics2D source,Menu menu,int x,int y,int width,int height) {
        var image = image("/food/" + menu.name().toLowerCase(Locale.ROOT) + ".png");
        if (image.isEmpty()) {plate(source,menu,x+width/2,y+height/2,Math.min(width,height));return;}
        var food=image.get();
        Rectangle bounds=foodBounds.computeIfAbsent(menu,unused->{
            int minX=food.getWidth(),minY=food.getHeight(),maxX=0,maxY=0;
            for(int py=0;py<food.getHeight();py+=2)for(int px=0;px<food.getWidth();px+=2)
                if((food.getRGB(px,py)>>>24)>32){minX=Math.min(minX,px);minY=Math.min(minY,py);maxX=Math.max(maxX,px);maxY=Math.max(maxY,py);}
            return new Rectangle(minX,minY,maxX-minX+1,maxY-minY+1);
        });
        if(bounds.width<=1||bounds.height<=1){plate(source,menu,x+width/2,y+height/2,Math.min(width,height));return;}
        String key=menu.name()+":"+width+":"+height;
        BufferedImage scaled=scaledFood.computeIfAbsent(key,unused->scaledFoodArt(food,bounds,width,height));
        source.drawImage(scaled,x,y,null);
    }
    private static BufferedImage scaledFoodArt(BufferedImage food,Rectangle bounds,int width,int height) {
        BufferedImage current=food.getSubimage(bounds.x,bounds.y,bounds.width,bounds.height);
        while(current.getWidth()>width*2||current.getHeight()>height*2) {
            int nextWidth=Math.max(width,current.getWidth()/2);
            int nextHeight=Math.max(height,current.getHeight()/2);
            current=resizeFood(current,nextWidth,nextHeight);
        }
        return resizeFood(current,width,height);
    }
    private static BufferedImage resizeFood(BufferedImage food,int width,int height) {
        BufferedImage scaled=new BufferedImage(width,height,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=scaled.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(food,0,0,width,height,null);
        g.dispose();
        return scaled;
    }
    /** 식당 상단 간판. 메뉴판 높이와 식당의 게임 좌표는 그대로 둔다. */
    public static void storeHeader(Graphics2D g) {
        background(g,640,85);
        rounded(g,8,7,80,32,4,RED,new Color(161,39,26));center(g,"분식왕",48,30,17,YELLOW);
        Graphics2D awning=(Graphics2D)g.create();awning.translate(0,40);awning.clipRect(0,0,90,29);
        awning.scale(.28,.43);awning(awning,320,60);awning.dispose();
        rounded(g,94,8,445,54,5,new Color(255,220,77),new Color(137,91,40));
        rounded(g,100,14,47,40,4,RED,null);center(g,"메뉴",124,41,15,Color.WHITE);
        int i=0;
        for(Menu menu:Menu.values()){
            int cx=184+i*70;
            menuFood(g,menu,cx-32,10,64,42);
            g.setColor(new Color(255,239,178,224));g.fillRect(cx-34,48,68,13);
            center(g,menu.label+" "+menu.price+"G",cx,58,9,INK);
            i++;
        }
        g.setPaint(new GradientPaint(0,5,Color.WHITE,0,65,new Color(162,178,185)));
        g.fillPolygon(new int[]{547,631,636,542},new int[]{6,6,60,60},4);
        g.setColor(new Color(121,140,149));g.drawPolygon(new int[]{547,631,636,542},new int[]{6,6,60,60},4);
        rounded(g,555,21,70,22,3,RED,null);center(g,"주 방",590,37,13,Color.WHITE);
        g.setColor(RED);g.fillRect(0,68,640,10);g.setColor(new Color(255,208,60));g.fillRect(0,65,640,3);
        g.setColor(new Color(125,137,139));g.setStroke(new BasicStroke(4));g.drawRect(1,1,637,477);
    }
    public static void chef(Graphics2D source,int x,int y,boolean left,Menu holding) {
        chef(source, x, y, left, new StoreSnapshot.Hand(holding, false), StoreSnapshot.Hand.EMPTY);
    }

    public static void chef(Graphics2D source, int x, int y, boolean left,
            StoreSnapshot.Hand leftHand, StoreSnapshot.Hand rightHand) {
        var sprite=CHEF_ART;
        if(sprite.isPresent()){
            Graphics2D pixels=(Graphics2D)source.create();
            pixels.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            pixels.translate(x,y);
            if(left)pixels.scale(-1,1);
            pixels.drawImage(sprite.get(),-30,-47,60,90,null);
            pixels.dispose();
            if(!leftHand.empty())plate(source,leftHand.menu(),x-28,y+14,30);
            if(!rightHand.empty())plate(source,rightHand.menu(),x+28,y+14,30);
            return;
        }
        Graphics2D g=(Graphics2D)source.create();g.translate(x,y);g.scale(.78,.78);
        g.setColor(new Color(0,0,0,45));g.fillOval(-23,22,46,10);
        g.setColor(new Color(55,42,35));g.fillRoundRect(-15,9,10,18,5,5);g.fillRoundRect(6,9,10,18,5,5);
        rounded(g,-25,-27,50,42,20,Color.WHITE,null);
        g.setColor(RED);g.fillRoundRect(-17,-24,34,38,7,7);
        g.setColor(YELLOW);g.fillRoundRect(-9,-7,18,12,4,4);
        g.setColor(new Color(255,210,166));g.fillOval(-23,-71,46,47);g.fillOval(-28,-11,12,12);g.fillOval(17,-11,12,12);
        g.setColor(RED);g.fillArc(-25,-77,50,44,0,180);g.fillOval(left?18:-32,-61,13,10);
        g.setColor(Color.WHITE);for(int i=0;i<5;i++)g.fillOval(-17+i*8,-65-(i%2)*7,4,4);
        g.setColor(INK);g.fillOval(-11,-49,5,6);g.fillOval(7,-49,5,6);g.drawArc(-8,-45,17,14,180,180);
        if (!leftHand.empty()) plate(g, leftHand.menu(), -25, -7, 26);
        if (!rightHand.empty()) plate(g, rightHand.menu(), 25, -7, 26);
        g.dispose();
    }
    private static BufferedImage chefHeadArt(BufferedImage source) {
        BufferedImage art = new BufferedImage(source.getWidth(),source.getHeight(),BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = art.createGraphics();
        g.drawImage(source,0,0,null);
        g.setComposite(AlphaComposite.Clear);g.fillRect(0,2,60,54);
        g.setComposite(AlphaComposite.SrcOver);
        g.setColor(new Color(61,31,27));
        g.fillRect(20,16,20,3);g.fillRect(16,19,28,4);g.fillRect(12,23,36,9);
        g.fillRect(11,32,38,16);g.fillRect(13,48,34,5);g.fillRect(17,53,26,3);
        g.setColor(new Color(217,54,37));
        g.fillRect(21,18,18,3);g.fillRect(17,21,26,4);g.fillRect(14,25,32,7);
        g.fillRect(47,26,8,3);g.fillRect(51,29,5,4);
        g.setColor(new Color(245,93,72));g.fillRect(19,22,15,2);g.fillRect(16,26,24,2);
        g.setColor(new Color(255,211,167));
        g.fillRect(14,32,32,16);g.fillRect(16,48,28,4);g.fillRect(20,52,20,2);
        g.fillRect(9,43,5,6);g.fillRect(46,43,5,6);
        g.setColor(new Color(236,139,119));g.fillRect(15,44,5,3);g.fillRect(40,44,5,3);
        g.setColor(new Color(61,31,27));
        g.fillRect(20,38,4,5);g.fillRect(36,38,4,5);
        g.fillRect(23,47,3,2);g.fillRect(26,49,8,2);g.fillRect(34,47,3,2);
        g.dispose();
        return art;
    }
    public static void customer(Graphics2D g,int x,int y,int patience,int appearance) {
        customer(g, x, y, patience, appearance, -1, CustomerType.NORMAL);
    }
    public static void customer(Graphics2D g,int x,int y,int patience,int appearance,int walkFrame) {
        customer(g, x, y, patience, appearance, walkFrame, CustomerType.NORMAL);
    }

    // 픽셀 그림 글자: k 갈색 테두리, y 노랑, r 빨강, w 흰색, b 하늘색
    public static final String[] CROWN={"k..k..k","ky.ky.k","kyykyyk","kyyyyyk","kyryryk","kyyyyyk","kkkkkkk"};
    public static final String[] CUP={"..b..b...","...b..b..","kkkkkkk..","kwwwwwkkk","kwwbwwk.k","kwwwwwkkk","kwwwwwk..",".kkkkk...","kkkkkkk.."};
    private static final String[] HEART={".rr.rr.","rrrrrrr","rrwrrrr","rrrrrrr",".rrrrr.","..rrr..","...r..."};
    private static final String[] ANGER={"r..r.","rr.rr",".....","rr.rr","r..r."};
    public static final String[] TROPHY={"..kkkkkkk..","kkkyyywykkk","k.kyyyyyk.k","k.kyyyyyk.k","kkkyyyyykkk",
            "...kyyyk...","....kyk....","....kyk....","..kkkkkkk..","..kyyyyyk..","..kkkkkkk.."};
    public static final String[] STAR={"....k....","...kyk...","...kyk...","kkkkyykkk","kyyyyyyk.",".kyyyyk..","..kyyyk..",".kyk.kyk.","kk.....kk"};
    private static final Color PIXEL_BROWN=new Color(126,43,27), SKY=new Color(110,180,240), GOLD_BAR=new Color(250,200,40);

    /** 글자 배열 픽셀 그림 (gray이면 노랑 대신 회색, 빈 별 표시용) */
    public static void pixelArt(Graphics2D g,String[] rows,int x,int y,int size,boolean gray) {
        for(int r=0;r<rows.length;r++)for(int c=0;c<rows[r].length();c++){
            Color color=switch(rows[r].charAt(c)){
                case 'k'->PIXEL_BROWN; case 'y'->gray?new Color(210,200,185):YELLOW; case 'r'->new Color(226,52,44);
                case 'w'->Color.WHITE; case 'b'->SKY; default->null;
            };
            if(color!=null){g.setColor(color);g.fillRect(x+c*size,y+r*size,size,size);}
        }
    }

    /** 손님 머리 위 유형 표시(VIP 왕관, 느긋한 손님 찻잔)와 감정 표시(식사 중 하트, 인내심 30% 미만 화남) */
    private static void customerMarks(Graphics2D g,int x,int y,int patience,CustomerType type) {
        if(type==CustomerType.VIP)pixelArt(g,CROWN,x-10,y-85,3,false);
        if(type==CustomerType.RELAXED)pixelArt(g,CUP,x-12,y-92,3,false);
        // 말풍선(오른쪽)과 겹치지 않도록 감정 표시는 머리 왼쪽에 그림
        if(patience<0){
            int rise=(int)(System.currentTimeMillis()/120%8);
            pixelArt(g,HEART,x-46,y-46-rise,3,false);
            pixelArt(g,HEART,x-30,y-66-rise/2,2,false);
        }else if(patience<300){
            pixelArt(g,ANGER,x-38,y-44,3,false);
        }
    }

    /** 인내심 막대: VIP 금색, 느긋한 손님 하늘색, 일반은 남은 양에 따라 초록, 노랑. 30% 미만은 모두 빨강 */
    private static Color patienceColor(int patience,CustomerType type) {
        if(patience<300)return RED;
        return switch(type){
            case VIP->GOLD_BAR;
            case RELAXED->SKY;
            case NORMAL->patience<600?new Color(226,173,62):new Color(100,183,92);
        };
    }

    /** Walking changes only the leg image; clothing, face and patience stay data-driven. */
    public static void customer(Graphics2D g,int x,int y,int patience,int appearance,int walkFrame,CustomerType type) {
        // 인내심 -1은 식사 중(서빙 완료) 손님이므로 웃는 얼굴, 대체 그림의 표정 기준과 같음
        int mood=patience<0?0:patience<300?2:patience<600?1:0;
        int variant=Math.floorMod(appearance,6);
        var body=image("/sprites/customer-"+variant+"-"+mood+".png");
        var feet=image("/sprites/customer-legs-"+(walkFrame<0?0:1+(walkFrame&1))+".png");
        if(body.isPresent()&&feet.isPresent()){
            Graphics2D pixels=(Graphics2D)g.create();
            pixels.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            pixels.setColor(new Color(0,0,0,40));pixels.fillOval(x-20,y+20,40,7);
            pixels.drawImage(feet.get(),x-18,y+1,36,26,null);
            pixels.drawImage(body.get(),x-28,y-53,56,70,null);
            pixels.dispose();
            if(patience>=0){
                rounded(g,x-20,y-62,40,6,4,new Color(94,72,49),null);
                rounded(g,x-18,y-61,36*patience/1000,4,3,patienceColor(patience,type),null);
            }
            customerMarks(g,x,y,patience,type);
            return;
        }
        g.setColor(new Color(0,0,0,40));g.fillOval(x-16,y+19,32,7);
        var legs = walkFrame < 0 ? java.util.Optional.<java.awt.image.BufferedImage>empty()
                : image("/sprites/customer-step-" + (walkFrame & 1) + ".png");
        if (legs.isPresent()) g.drawImage(legs.get(), x-18, y+2, null);
        else {g.setColor(new Color(60,45,35));g.fillRoundRect(x-10,y+8,7,16,4,4);g.fillRoundRect(x+4,y+8,7,16,4,4);}
        g.setColor(Color.getHSBColor((appearance%20)/20f,.55f,.72f));g.fillRoundRect(x-17,y-17,34,32,12,12);
        g.setColor(new Color(255,208,160));g.fillOval(x-13,y-44,27,29);
        g.setColor(new Color(54,38,29));g.fillArc(x-14,y-48,28,24,0,180);
        if(appearance%3==0)g.fillOval(x-5,y-54,12,10);
        g.fillOval(x-7,y-34,3,4);g.fillOval(x+5,y-34,3,4);
        if(patience<0||patience>=600)g.drawArc(x-5,y-32,11,10,180,180);
        else if(patience>=300)g.drawLine(x-4,y-25,x+5,y-25);
        else {g.drawArc(x-5,y-26,11,8,0,180);text(g,"♯",x+10,y-42,14,RED);}
        if(patience>=0) {
            rounded(g,x-20,y-62,40,6,4,new Color(94,72,49),null);
            rounded(g,x-18,y-61,36*patience/1000,4,3,patienceColor(patience,type),null);
        }
        customerMarks(g,x,y,patience,type);
    }
    public static void bubble(Graphics2D g,String value,int x,int y) {
        g.setFont(font(14, Font.BOLD));int w=g.getFontMetrics().stringWidth(supportedText(value))+22;
        x=Math.min(x,492-w-4);
        rounded(g,x,y-32,w,32,8,Color.WHITE,INK);
        g.setColor(Color.WHITE);g.fillPolygon(new int[]{x+6,x+12,x+6},new int[]{y-1,y-1,y+6},3);
        text(g,value,x+11,y-9,14,RED);
    }
    private static void orderBubble(Graphics2D g,Menu menu,int x,int y) {
        int bx=Math.min(x+23,436),by=y-108;
        rounded(g,bx,by,52,43,8,Color.WHITE,INK);
        g.setColor(Color.WHITE);
        g.fillPolygon(new int[]{bx+7,bx+15,bx+7},new int[]{by+41,by+41,by+49},3);
        menuFood(g,menu,bx+5,by+3,42,36);
    }
    public static void table(Graphics2D g,int x,int y,int number,StoreSnapshot.TableView table) {
        table(g,x,y,number,table,CustomerType.NORMAL);
    }

    /** 바닥에 닿는 물체 아래 타원 그림자 (가장자리를 흐리게 보이도록 바깥부터 겹쳐 그림) */
    public static void floorShadow(Graphics2D g,int cx,int cy,int w,int h) {
        for(int i=0;i<4;i++){
            int dw=w-i*w/8,dh=h-i*h/8;
            g.setColor(new Color(60,30,10,22));g.fillOval(cx-dw/2,cy-dh/2,dw,dh);
        }
    }

    public static void table(Graphics2D g,int x,int y,int number,StoreSnapshot.TableView table,CustomerType type) {
        floorShadow(g,x,y+31,104,16);
        var tableArt=image("/sprites/table-pixel.png");
        var chairArt=image("/sprites/chair-pixel.png");
        if(tableArt.isPresent()&&chairArt.isPresent()){
            Graphics2D pixels=(Graphics2D)g.create();
            pixels.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            pixels.drawImage(chairArt.get(),x-20,y-56,40,36,null);
            pixels.dispose();
            if(table.state()!=TableState.EMPTY&&table.state()!=TableState.DIRTY){
                customer(g,x,y-35,table.patience(),table.appearance(),-1,type);
                if(table.state()==TableState.WAITING_ORDER)bubble(g,"주문!",x+22,y-83);
                if(table.state()==TableState.WAITING_FOOD&&table.menu()!=null)orderBubble(g,table.menu(),x,y);
                if(table.state()==TableState.EATING)text(g,"냠냠",x+14,y-91,10,INK);
            }
            pixels=(Graphics2D)g.create();
            pixels.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            pixels.drawImage(tableArt.get(),x-56,y-28,112,68,null);
            pixels.drawImage(chairArt.get(),x-20,y+35,40,36,null);
            pixels.dispose();
            if(table.state()==TableState.EATING)plate(g,table.menu(),x,y-3,38);
            if(table.state()==TableState.DIRTY){plate(g,null,x-10,y-3,38);text(g,"+"+table.gold(),x+6,y-14,12,new Color(146,93,20));}
            g.setColor(RED);g.fillOval(x+39,y+3,18,18);center(g,""+number,x+48,y+16,11,Color.WHITE);
            return;
        }
        g.setColor(new Color(134,26,19));g.fillRect(x-9,y-38,3,16);g.fillRect(x+5,y-38,3,16);
        g.setColor(RED);g.fillOval(x-13,y-39,26,11);
        if(table.state()!=TableState.EMPTY&&table.state()!=TableState.DIRTY) {
            customer(g,x,y-35,table.patience(),table.appearance(),-1,type);
            if(table.state()==TableState.WAITING_ORDER)bubble(g,"주문!",x+22,y-83);
            if(table.state()==TableState.WAITING_FOOD&&table.menu()!=null)orderBubble(g,table.menu(),x,y);
            if(table.state()==TableState.EATING)text(g,"냠냠",x+14,y-91,10,INK);
        }
        g.setColor(new Color(0,0,0,32));g.fillOval(x-49,y-14,98,46);
        g.setPaint(new GradientPaint(x,y-23,new Color(232,240,242),x,y+23,new Color(162,180,187)));
        g.fillOval(x-46,y-23,92,44);g.setColor(new Color(116,136,144));g.setStroke(new BasicStroke(2));g.drawOval(x-46,y-23,92,44);
        if(table.state()==TableState.EATING)plate(g,table.menu(),x,y-3,32);
        if(table.state()==TableState.DIRTY) {plate(g,null,x-10,y-3,32);text(g,"+"+table.gold(),x+6,y-14,12,new Color(146,93,20));g.setColor(YELLOW);g.fillOval(x+14,y-3,17,10);g.setColor(new Color(176,119,14));g.drawOval(x+14,y-3,17,10);}
        g.setColor(RED);g.fillOval(x+32,y+4,16,16);center(g,""+number,x+40,y+16,11,Color.WHITE);
        g.setColor(new Color(134,26,19));g.fillRect(x-9,y+32,3,16);g.fillRect(x+5,y+32,3,16);
        g.setColor(RED);g.fillOval(x-13,y+29,26,11);
    }
    public static void awning(Graphics2D g,int width,int height) {
        for(int x=0;x<width;x+=142) {g.setColor(RED);g.fillRoundRect(x,-height,71,height*2,60,60);g.setColor(Color.WHITE);g.fillRoundRect(x+71,-height,71,height*2,60,60);}
        g.setColor(new Color(0,0,0,20));g.fillRect(0,0,width,4);
    }
    public static void background(Graphics2D g,int width,int height) {
        g.setColor(new Color(255,249,237));g.fillRect(0,0,width,height);
        g.setColor(new Color(244,231,210));g.setStroke(new BasicStroke(1));
        for(int y=0;y<height;y+=28){g.drawLine(0,y,width,y);for(int x=(y/28%2)*28;x<width;x+=56)g.drawLine(x,y,x,y+28);}
    }
    public static void stationKitchen(Graphics2D g) {
        rounded(g,492,91,141,380,8,new Color(182,207,218),new Color(91,123,137));
    }

    public static void cookStation(Graphics2D g, Menu menu, int x, int y, Long remainingMs) {
        int top=y-22;
        rounded(g,497,top,134,44,5,new Color(255,247,227),new Color(91,123,137));
        menuFood(g,menu,502,top+2,66,39);
        if(remainingMs==null){
            rounded(g,579,top+11,43,22,4,new Color(104,117,122),null);
            center(g,"대기",600,top+27,10,Color.WHITE);
        }else if(remainingMs==0){
            // 조리 완료: 메뉴판, 버튼과 같은 빨간 "완료!" 배지와 작은 반짝임
            rounded(g,576,top+11,48,22,6,new Color(168,41,27),null);
            rounded(g,577,top+10,46,21,6,RED,new Color(120,24,14));
            center(g,"완료!",600,top+26,11,YELLOW);
            g.setColor(YELLOW);g.fillRect(621,top+5,2,6);g.fillRect(619,top+7,6,2);
            g.setColor(Color.WHITE);g.fillRect(577,top+33,2,4);g.fillRect(576,top+34,4,2);
        }else{
            g.setColor(new Color(75,94,105));g.setStroke(new BasicStroke(2));g.drawOval(589,top+6,16,16);
            g.drawLine(597,top+9,597,top+14);g.drawLine(597,top+14,602,top+16);
            rounded(g,576,top+30,48,8,5,new Color(86,102,110),null);
            int width=(int)(45*Math.max(0,1.0-remainingMs/(double)menu.cookTimeMs));
            rounded(g,578,top+32,width,4,3,YELLOW,null);
        }
    }

    public static void kitchenBin(Graphics2D g, int x, int y, String label) {
        String path=label.equals("폐기")?"/sprites/trash-pixel.png":"/sprites/sink-pixel-wide.png";
        var art=image(path);
        if(art.isPresent()){
            Graphics2D pixels=(Graphics2D)g.create();
            pixels.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            if(label.equals("폐기")){floorShadow(pixels,x,y+24,40,10);pixels.drawImage(art.get(),x-21,y-25,42,50,null);}
            else {floorShadow(pixels,x,y+17,92,12);pixels.drawImage(art.get(),x-46,y-19,92,38,null);}
            pixels.dispose();
            return;
        }
        rounded(g,x-23,y-12,46,24,6,new Color(83,101,110),null);
        center(g,label,x,y+4,11,Color.WHITE);
    }

    public static void kitchen(Graphics2D g) {
        rounded(g,491,92,143,380,5,new Color(186,198,203),new Color(122,140,148));
        for(int y=96;y<470;y+=24){g.setColor(new Color(153,169,175));g.drawLine(493,y,632,y);}
        rounded(g,494,96,31,371,5,new Color(211,220,223),new Color(132,150,158));
        for(int i=0;i<3;i++) {
            rounded(g,539,102+i*73,91,56,5,new Color(123,143,151),null);
            g.setColor(new Color(255,246,222));g.fillRoundRect(544,107+i*73,81,44,4,4);
            plate(g,Menu.values()[i],584,129+i*73,48);
        }
        g.setColor(new Color(218,228,230));g.fillOval(555,318,57,57);g.setColor(new Color(125,144,152));g.setStroke(new BasicStroke(2));g.drawOval(555,318,57,57);g.fillOval(578,341,13,7);
        rounded(g,534,389,96,68,5,new Color(202,157,99),null);rounded(g,541,400,50,15,15,new Color(29,47,26),null);
        plate(g,Menu.GIMBAP,557,431,20);plate(g,Menu.GIMBAP,579,431,20);plate(g,Menu.GIMBAP,601,431,20);
        for(int i=0;i<3;i++){g.setColor(new Color(255,255,255,110));g.drawArc(565+i*19,80-i*3,10,24,80,140);}
    }
}
