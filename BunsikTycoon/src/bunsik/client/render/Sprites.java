package bunsik.client.render;

import bunsik.common.*;
import bunsik.common.Menu;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Locale;

/** 픽셀 그림 리소스 그리기 (리소스가 없으면 Java2D 대체 그림) */
public final class Sprites {
    private Sprites() { }
    private static final boolean PIXELS = !Boolean.getBoolean("bunsik.classic")
            && System.getProperty("bunsik.downtown") == null;
    static boolean pixelStyle() { return PIXELS; }
    private static final int COCOA=0x512c32, SKIN=0xffd5a4, SHADE=0xe99771, ROSE=0xfa8077,
            JAM=0xdf3541, CHERRY=0x9d2738, BUTTER=0xffce49, MILK=0xfff7df;

    private static void block(Graphics2D g,int color,int x,int y,int w,int h) {
        g.setColor(new Color(color));
        g.fillRect(x,y,w,h);
    }

    // 자른 모서리와 1픽셀 외곽선 공통 사용
    private static void box(Graphics2D g,int color,int x,int y,int w,int h) {
        block(g,COCOA,x+1,y,w-2,h);
        block(g,COCOA,x,y+1,w,h-2);
        block(g,color,x+1,y+1,w-2,h-2);
    }

    private record Pose(int person,int mood,ChefWalk.Facing facing,int step) {}
    private static final java.util.Map<Pose,BufferedImage> poses = new java.util.HashMap<>();
    private static final int[] SHIRTS={0x68b883,0x649fe2,0xf79759,0xffce49,0xde70a2,0x9982ce};
    private static final int[] HAIR={0x824027,0x43313e,0xb75a34,0x61312d,0x39293b,0x87434b};

    private static BufferedImage personArt(Pose p) {
        boolean chef=p.person<0, back=p.facing==ChefWalk.Facing.BACK;
        boolean side=p.facing==ChefWalk.Facing.RIGHT || p.facing==ChefWalk.Facing.LEFT;
        int shirt=chef?JAM:SHIRTS[p.person], hair=chef?0x73392b:HAIR[p.person];
        BufferedImage art=new BufferedImage(26,34,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=art.createGraphics();
        if(p.facing==ChefWalk.Facing.LEFT){g.translate(26,0);g.scale(-1,1);}
        for(int i=0;i<2;i++){
            int lift=Math.max(0,i==0?p.step:-p.step)*2;
            int foot=6+i*8+(side?p.step*(i==0?2:-2):0);
            box(g,0x614050,foot,26,6,8-lift);
            block(g,0xe89265,foot+1,32-lift,4,1);
        }
        g.translate(0,-Math.abs(p.step));
        box(g,shirt,5,18,16,11);
        block(g,chef?CHERRY:COCOA,6,26,14,2);
        for(int i=0;i<2;i++){
            int arm=2+16*i, swing=(i==0?1:-1)*p.step;
            box(g,chef?MILK:shirt,arm,20+swing,6,7);
            box(g,SKIN,arm,24+swing,6,4);
        }
        if(chef){
            for(int a:new int[]{9,16}) block(g,MILK,a,20,1,5);
            box(g,BUTTER,9,23,8,5);
            block(g,MILK,10,24,6,1);
            if(back) block(g,MILK,7,24,12,1);
        }else{
            block(g,MILK,10,20,6,2);
            block(g,MILK,8,24,10,1);
        }
        // 머리와 귀
        box(g,hair,3,6,20,13);
        box(g,hair,6,4,14,7);
        block(g,hair,5,7,16,5);
        block(g,0xae6750,7,6,7,1);
        if(p.person==2 || p.person==4) box(g,hair,1,4,7,6);
        if(p.person==3) box(g,JAM,5,5,16,4);
        if(p.person==5) box(g,0x7e5096,4,4,18,6);
        if(!back){
            int f=side?3:0;
            box(g,SKIN,4+f,10,18,11);
            block(g,SHADE,5+f,11,16,1);
            block(g,SHADE,7+f,19,12,1);
            block(g,hair,5+f,9,5,4);
            block(g,hair,10+f,9,3,3);
            if(!side) block(g,hair,18,9,3,4);
            for(int eye:new int[]{8+f,16+f}){
                block(g,COCOA,eye,13,2,3);
                block(g,ROSE,eye-1,16,4,1);
                if(p.mood==2) block(g,COCOA,eye+(eye<13?1:-1),12,2,1);
            }
            int mouth=p.mood==2?16:18;
            block(g,COCOA,11+f,mouth,4,1);
            if(p.mood!=1){
                block(g,COCOA,10+f,17,1,1);
                block(g,COCOA,15+f,17,1,1);
            }
            if(p.person==1){
                int frame=0x78464a;
                for(int lens:new int[]{6+f,14+f}){
                    block(g,frame,lens+1,12,4,1);
                    block(g,frame,lens,13,1,3);
                    block(g,frame,lens+5,13,1,3);
                    block(g,frame,lens+1,16,4,1);
                }
                block(g,frame,12+f,13,2,1);
            }
            if(p.person==4)box(g,0xff92ab,2,7,6,5);
        }
        if(chef){
            box(g,JAM,4,2,18,8);
            box(g,JAM,7,1,12,4);
            block(g,JAM,6,3,14,5);
            block(g,0xff8c79,7,3,5,1);
            block(g,CHERRY,5,7,16,2);
            box(g,JAM,side?9:4,8,17,3);
            block(g,0xff9383,side?10:5,9,8,1);
            box(g,BUTTER,side?15:10,3,6,5);
            block(g,MILK,side?17:12,4,2,2);
            if(back)box(g,CHERRY,9,7,8,4);
        }
        g.dispose();
        return art;
    }

    private static void person(Graphics2D source, int x,int feet,Pose pose){
        Graphics2D g=(Graphics2D)source.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setColor(new Color(80,36,35,48));
        g.fillOval(x-20,feet-5,40,8);
        int w=pose.person<0?64:56, h=pose.person<0?90:76;
        g.drawImage(poses.computeIfAbsent(pose,Sprites::personArt),x-w/2,feet-h,w,h,null);
        g.dispose();
    }

    static void walkingChef(Graphics2D g,int x,int y,ChefWalk walk,StoreSnapshot.Hand left,StoreSnapshot.Hand right){
        int feet=y+StoreLayout.CHEF_FOOT_OFFSET_Y;
        person(g,x,feet,new Pose(-1,0,walk.facing(),walk.step()));
        int swing=walk.facing()==ChefWalk.Facing.LEFT?-walk.step():walk.step();
        if(!left.empty())heldFood(g,left.menu(),x-28,feet-25+swing*3);
        if(!right.empty())heldFood(g,right.menu(),x+28,feet-25-swing*3);
    }

    /** 대기실 등에서 서 있는 요리사 (게임 화면과 같은 도트 인물의 정면, 이전 그림 방식이면 기존 요리사) */
    public static void standingChef(Graphics2D g,int x,int y){
        if(PIXELS)person(g,x,y+StoreLayout.CHEF_FOOT_OFFSET_Y,new Pose(-1,0,ChefWalk.Facing.FRONT,0));
        else chef(g,x,y,false,null);
    }

    private static void heldFood(Graphics2D g,Menu menu,int x,int y) {
        if(menu==null) plate(g,null,x,y,34);
        else foodArt(g,menu,"hand",x-18,y-12,36,24);
    }

    // 용도별 음식 그림이 없으면 메뉴판에 쓰는 그림으로 대신한다.
    private static void foodArt(Graphics2D source, Menu menu, String use, int x,int y,int w,int h) {
        var art=image("/food/"+use+"/"+menu.name().toLowerCase(Locale.ROOT)+".png");
        if(art.isEmpty()){
            menuFood(source,menu,x,y,w,h);
            return;
        }
        Graphics2D g=(Graphics2D)source.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(art.get(),x,y,w,h,null);
        g.dispose();
    }
    private static final Font PIXEL_FONT = loadFont();
    // DOS명조를 읽지 못하면 맑은 고딕을 사용한다.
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
    /** 클래스 경로 리소스 읽기 (없거나 손상되면 도형 그림 유지) */
    public static synchronized java.util.Optional<java.awt.image.BufferedImage> image(String path) {
        // 그림이 없는 경로도 저장해 화면을 다시 그릴 때마다 같은 파일을 찾지 않도록 한다.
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
                if (PIXELS) {
                    menuFood(source,menu,x-diameter/2,y-diameter/3,diameter,diameter*2/3);
                    return;
                }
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
    /** 투명 여백을 빼고 그려 메뉴판 안에서 음식이 크게 보이게 함 */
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
        if(bounds.width<=1||bounds.height<=1)return;
        if (PIXELS) {
            BufferedImage icon=scaledFood.computeIfAbsent(menu.name(),unused->scaledFoodArt(food,bounds,56,36));
            Graphics2D pixels=(Graphics2D)source.create();
            pixels.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            int h=Math.min(height,width*2/3);
            pixels.drawImage(icon,x,y+(height-h)/2,width,h,null);
            pixels.dispose();
            return;
        }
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
    private static void menuIllustration(Graphics2D source, Menu menu, int cx) {
        var art = image("/food/illustration/" + menu.name().toLowerCase(Locale.ROOT) + ".png");
        if (art.isEmpty()) {
            foodArt(source,menu,"menu",cx-33,9,66,39);
            return;
        }
        var food = art.get();
        // 가격표 바로 위에 접시를 맞추고, 큰 원본은 두 배 해상도까지 한 번만 축소
        int width = Math.min(70, Math.round(39f * food.getWidth() / food.getHeight()));
        int height = Math.round((float)width * food.getHeight() / food.getWidth());
        var scaled = scaledFood.computeIfAbsent("illustration:"+menu.name(), unused ->
                scaledFoodArt(food,new Rectangle(0,0,food.getWidth(),food.getHeight()),width*2,height*2));
        Graphics2D g = (Graphics2D)source.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(scaled,cx-width/2,49-height,width,height,null);
        g.dispose();
    }

    /** 시작 화면, 대기실, 결과 화면 아래 진열대의 메뉴 일러스트 (폭 width, 아래 끝 bottom, 그림이 없으면 기존 접시 그림) */
    public static void menuIllustration(Graphics2D source, Menu menu, int cx, int bottom, int width) {
        var art = image("/food/illustration/" + menu.name().toLowerCase(Locale.ROOT) + ".png");
        if (art.isEmpty()) {
            plate(source, menu, cx, bottom - 59, 82);
            return;
        }
        var food = art.get();
        int height = Math.round((float)width * food.getHeight() / food.getWidth());
        var scaled = scaledFood.computeIfAbsent("display:" + width + ":" + menu.name(), unused ->
                scaledFoodArt(food, new Rectangle(0, 0, food.getWidth(), food.getHeight()), width * 2, height * 2));
        Graphics2D g = (Graphics2D)source.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(scaled, cx - width / 2, bottom - height, width, height, null);
        g.dispose();
    }

    /** 식당 상단 간판 (메뉴판 높이와 식당의 게임 좌표는 그대로 유지) */
    static void storeHeader(Graphics2D g, boolean clipPattern) {
        Graphics2D pattern = (Graphics2D)g.create();
        if (clipPattern) pattern.clipRect(0,0,StoreLayout.WIDTH,85);
        background(pattern,640,85);
        pattern.dispose();
        rounded(g,8,7,80,32,4,RED,new Color(161,39,26));center(g,"분식왕",48,30,17,YELLOW);
        Graphics2D awning=(Graphics2D)g.create();awning.translate(0,40);awning.clipRect(0,0,90,29);
        awning.scale(.28,.43);awning(awning,320,60);awning.dispose();
        rounded(g,94,8,445,54,5,PIXELS?new Color(255,246,217):new Color(255,220,77),new Color(137,91,40));
        rounded(g,100,14,47,40,4,RED,null);center(g,"메뉴",124,41,15,Color.WHITE);
        int i=0;
        for(Menu menu:Menu.values()){
            int cx=PIXELS?187+i*77:184+i*70;
            if(PIXELS){
                menuIllustration(g,menu,cx);
                g.setColor(i%2==0?new Color(255,224,112):new Color(255,206,183));
                g.fillRect(cx-37,49,74,12);
            }else{
                menuFood(g,menu,cx-32,10,64,42);
                g.setColor(new Color(255,239,178,224));g.fillRect(cx-34,48,68,13);
            }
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
        // 대체 그림도 PNG와 같은 발바닥 위치(y+43)에 맞춤
        Graphics2D g=(Graphics2D)source.create();g.translate(x,y+StoreLayout.CHEF_FOOT_OFFSET_Y-21);g.scale(.78,.78);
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

    public static void customer(Graphics2D g,int x,int y,int patience,int appearance,int walkFrame,CustomerType type) {
        customer(g,x,y,patience,appearance,walkFrame,ChefWalk.Facing.FRONT,type);
    }

    /** 걸을 때는 다리 그림만 바꾸고, 옷, 얼굴, 인내심 표시는 손님 정보 기준으로 그림 */
    static void customer(Graphics2D g,int x,int y,int patience,int appearance,int walkFrame,ChefWalk.Facing facing,CustomerType type) {
        // 인내심 -1은 식사 중(서빙 완료) 손님이므로 웃는 얼굴, 대체 그림의 표정 기준과 같음
        int mood=patience<0?0:patience<300?2:patience<600?1:0;
        int variant=Math.floorMod(appearance,6);
        var body=image("/sprites/customer-"+variant+"-"+mood+".png");
        var feet=image("/sprites/customer-legs-"+(walkFrame<0?0:1+(walkFrame&1))+".png");
        if(PIXELS) {
            person(g,x,y+27,new Pose(variant,mood,facing,walkFrame<0?0:walkFrame==0?1:-1));
            if(patience>=0){
                Color bar=patienceColor(patience,type);
                if(x==StoreLayout.QUEUE.getFirst().x()){
                    int h=32*patience/1000;
                    rounded(g,x+31,y-20,6,36,3,INK,null);
                    rounded(g,x+32,y+14-h,4,h,2,bar,null);
                }else{
                    rounded(g,x-20,y-58,40,6,4,INK,null);
                    rounded(g,x-18,y-57,36*patience/1000,4,3,bar,null);
                }
            }
            if(x==StoreLayout.QUEUE.getFirst().x()){
                // 대기줄은 앞 손님과 겹치므로 유형 표시를 세로 게이지 바로 위에 작게 그림
                String[] mark=type==CustomerType.VIP?CROWN:type==CustomerType.RELAXED?CUP:null;
                if(mark!=null)pixelArt(g,mark,x+34-mark[0].length(),y-22-mark.length*2,2,false);
                customerMarks(g,x,y+24,patience,CustomerType.NORMAL);
            }else customerMarks(g,x,y+4,patience,type); // 도트 손님은 머리 위끝이 기존 그림보다 4px 낮음
            return;
        }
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
        if(PIXELS) foodArt(g,menu,"icon",bx+4,by+4,44,34);
        else menuFood(g,menu,bx+5,by+3,42,36);
    }
    private static Graphics2D grid(Graphics2D source,int x,int y){
        Graphics2D g=(Graphics2D)source.create();
        g.translate(x,y);
        g.scale(2,2);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_OFF);
        return g;
    }

    static void pixelRoom(Graphics2D source){
        Graphics2D g=grid(source,0,0);
        block(g,0xedd5af,0,0,320,240);
        for(int y=54;y<240;y+=20)for(int x=0;x<320;x+=20){
            block(g,(x+y)%40==14?0xfff4d9:0xffebce,x,y,19,19);
            block(g,0xfff9e9,x,y,19,1);
            block(g,0xe7be99,x+18,y+18,3,3);
        }
        block(g,0xffcdbc,6,48,44,188);
        for(int i=0;i<2;i++)block(g,0xfc9884,7+i*41,48,1,188);
        block(g,0xb96a55,0,42,320,12);
        for(int x=0;x<320;x+=12){
            block(g,0xffddc2,x,42,11,9);
            block(g,0xfff6dc,x,43,11,6);
        }
        block(g,0xed8070,0,51,320,2);
        g.dispose();
    }

    private static void diningTable(Graphics2D source,int x,int y){
        Graphics2D g=grid(source,x-54,y-26);
        for(int leg:new int[]{5,43})box(g,0xb86148,leg,19,6,13);
        box(g,0xc66445,0,3,54,23);
        box(g,0xffbb74,0,0,54,22);
        block(g,0xffe5a8,2,1,50,2);
        block(g,0xed8953,2,19,50,2);
        for(int i:new int[]{7,14})block(g,0xf6a564,1,i,52,1);
        box(g,0xfffaf0,15,3,24,15);
        block(g,0xffb4a4,17,5,20,1);
        block(g,0xffb4a4,17,15,20,1);
        g.dispose();
    }

    static void downtownRoom(Graphics2D source, DowntownInterior art) {
        Graphics2D g = (Graphics2D)source.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        for (int x=0; x<StoreLayout.WIDTH; x+=48) {
            for (int y=96; y<StoreLayout.HEIGHT; y+=48)
                g.drawImage(art.floor(),x,y,48,48,null);
            g.drawImage(art.wall(),x,42,48,64,null);
        }
        g.setColor(new Color(255,249,230,148));
        g.fillRect(0,106,StoreLayout.WIDTH,StoreLayout.HEIGHT-106);
        g.setColor(new Color(198,110,73,42));
        g.fillRect(12,106,88,366);
        g.dispose();
    }

    public static void downtownKitchen(Graphics2D source, DowntownInterior art) {
        Graphics2D g = (Graphics2D)source.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.clipRect(492,80,144,392);
        for (int x=492; x<636; x+=48) {
            for (int y=88; y<472; y+=96)
                g.drawImage(art.wall(),x,y,48,96,null);
            g.drawImage(art.counter(),x,105,48,48,null);
        }
        g.setColor(new Color(255,249,230,80));
        g.fillRect(492,120,144,352);
        g.drawImage(art.cups(),497,58,32,64,null);
        g.drawImage(art.plant(),596,57,32,64,null);
        g.dispose();
    }

    public static void table(Graphics2D g,int x,int y,StoreSnapshot.TableView table) {
        table(g,x,y,table,CustomerType.NORMAL,null);
    }

    /** 바닥에 닿는 물체 아래 타원 그림자 (가장자리를 흐리게 보이도록 바깥부터 겹쳐 그림) */
    public static void floorShadow(Graphics2D g,int cx,int cy,int w,int h) {
        for(int i=0;i<4;i++){
            int dw=w-i*w/8,dh=h-i*h/8;
            g.setColor(new Color(60,30,10,22));g.fillOval(cx-dw/2,cy-dh/2,dw,dh);
        }
    }

    static void table(Graphics2D g,int x,int y,StoreSnapshot.TableView table,CustomerType type,DowntownInterior interior) {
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
            if (PIXELS) diningTable(pixels,x,y);
            else if (interior == null) pixels.drawImage(tableArt.get(),x-56,y-28,112,68,null);
            else pixels.drawImage(interior.table(),x-56,y-46,112,96,null);
            pixels.drawImage(chairArt.get(),x-20,y+35,40,36,null);
            pixels.dispose();
            if(table.state()==TableState.EATING){
                if(PIXELS && table.menu()!=null) foodArt(g,table.menu(),"serving",x-24,y-19,48,30);
                else plate(g,table.menu(),x,y-3,38);
            }
            if(table.state()==TableState.DIRTY){plate(g,null,x-10,y-3,38);text(g,"+"+table.gold(),x+6,y-14,12,new Color(146,93,20));}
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
        if (PIXELS){
            Graphics2D p=grid(g,492,90);
            box(p,0x9e5145,0,0,71,191);
            for(int i=0;i<7;i++)block(p,0xffb078,2+i*10,1,9,13);
            for(int i=0;i<3;i++)box(p,MILK,6+i*6,4,6,8);
            box(p,ROSE,54,6,10,7);
            block(p,0x468854,52,4,6,3);
            block(p,0x72ad54,58,2,4,5);
            block(p,0x468854,62,4,4,3);
            block(p,0xffdeb2,1,142,69,48);
            for(int i=0;i<70;i+=10)block(p,0xeab48e,i,142,1,48);
            p.dispose();
            return;
        }
        rounded(g,492,91,141,380,8,new Color(182,207,218),new Color(91,123,137));
    }

    /** 조리대 칸, selected면 바깥 노란 빛과 노란 테두리로 강조 */
    public static void cookStation(Graphics2D g, StoreLayout.CookStation station, Long remainingMs, boolean selected) {
        Menu menu=station.menu();
        var bounds=station.bounds();
        int left=bounds.x(),top=bounds.y();
        if(selected){g.setColor(new Color(255,208,62,110));g.fillRoundRect(left-5,top-5,bounds.width()+10,bounds.height()+10,14,14);}
        rounded(g,left,top,bounds.width(),bounds.height(),5,new Color(255,247,227),PIXELS?INK:new Color(91,123,137));
        if(!PIXELS) menuFood(g,menu,left+5,top+2,66,39);
        if(PIXELS){
            pixelStation(g,menu,remainingMs,left,top);
        }else if(remainingMs==null){
            rounded(g,left+82,top+11,43,22,4,new Color(104,117,122),null);
            center(g,"대기",left+103,top+27,10,Color.WHITE);
        }else if(remainingMs==0){
            // 조리 완료: 메뉴판, 버튼과 같은 빨간 "완료!" 배지와 작은 반짝임
            rounded(g,left+79,top+11,48,22,6,new Color(168,41,27),null);
            rounded(g,left+80,top+10,46,21,6,RED,new Color(120,24,14));
            center(g,"완료!",left+103,top+26,11,YELLOW);
            g.setColor(YELLOW);g.fillRect(left+124,top+5,2,6);g.fillRect(left+122,top+7,6,2);
            g.setColor(Color.WHITE);g.fillRect(left+80,top+33,2,4);g.fillRect(left+79,top+34,4,2);
        }else{
            g.setColor(new Color(75,94,105));g.setStroke(new BasicStroke(2));g.drawOval(left+92,top+6,16,16);
            g.drawLine(left+100,top+9,left+100,top+14);g.drawLine(left+100,top+14,left+105,top+16);
            rounded(g,left+79,top+30,48,8,5,new Color(86,102,110),null);
            int width=(int)(45*Math.max(0,1.0-remainingMs/(double)menu.cookTimeMs));
            rounded(g,left+81,top+32,width,4,3,YELLOW,null);
        }
        if(selected){
            Graphics2D border=(Graphics2D)g.create();
            border.setStroke(new BasicStroke(4));border.setColor(INK);
            border.drawRoundRect(left-1,top-1,bounds.width()+2,bounds.height()+2,8,8);
            border.setStroke(new BasicStroke(2.5f));border.setColor(YELLOW);
            border.drawRoundRect(left,top,bounds.width(),bounds.height(),6,6);
            border.dispose();
        }
    }

    private static void pixelStation(Graphics2D g,Menu menu,Long remainingMs,int left,int top){
        g.setColor(new Color(107,52,38,65));
        g.fillRoundRect(left+5,top+33,96,10,8,8);
        foodArt(g,menu,"station",left+2,top,98,43);
        if(remainingMs!=null && remainingMs>0)
            cookingGlints(g,left,top,(int)(remainingMs/150%4));
        int cx=left+116;
        if(remainingMs==null){
            rounded(g,cx-14,top+11,28,22,4,new Color(104,117,122),null);
            center(g,"대기",cx,top+26,9,Color.WHITE);
        }else if(remainingMs==0){
            rounded(g,cx-15,top+10,30,22,5,RED,new Color(120,24,14));
            center(g,"완료!",cx,top+25,9,YELLOW);
            block(g,BUTTER,cx+10,top+4,2,8);
            block(g,BUTTER,cx+7,top+7,8,2);
        }else{
            g.setColor(new Color(75,94,105));
            g.setStroke(new BasicStroke(2));
            g.drawOval(cx-8,top+6,16,16);
            g.drawLine(cx,top+9,cx,top+14);
            g.drawLine(cx,top+14,cx+5,top+16);
            rounded(g,cx-15,top+29,30,8,4,new Color(86,102,110),null);
            int fill=(int)(26*Math.max(0,1.0-remainingMs/(double)menu.cookTimeMs));
            rounded(g,cx-13,top+31,fill,4,3,YELLOW,null);
        }
    }

    private static void cookingGlints(Graphics2D g,int x,int y,int frame){
        for(int i=0;i<3;i++){
            int phase=(frame+i)%4;
            int px=x+17+29*i, py=y+12-3*phase;
            block(g,0xffef95,px-3,py,7,2);
            block(g,0xffef95,px,py-3,2,7);
            block(g,0xffffff,px,py,2,2);
        }
    }

    public static void kitchenBin(Graphics2D g, int x, int y, String label) {
        if(PIXELS){
            Graphics2D p=grid(g,x,y);
            if(label.equals("폐기")){
                p.scale(2.0/3,2.0/3);
                box(p,CHERRY,-9,-8,18,20);
                block(p,JAM,-7,-6,12,16);
                box(p,ROSE,-10,-10,20,5);
                box(p,JAM,-4,-12,8,3);
                for(int i=-4;i<=4;i+=4)block(p,MILK,i,-2,1,9);
            }else{
                box(p,0x6596a3,-23,-5,46,14);
                box(p,0xc3e4dd,-23,-7,46,12);
                box(p,0x549bb2,-19,-5,38,8);
                block(p,0x8fdce6,-18,-2,36,4);
                block(p,MILK,-15,-1,9,1);
                block(p,MILK,0,0,4,1);
                box(p,0x95bac1,12,-12,4,10);
                box(p,0xe7faf4,6,-13,10,4);
                block(p,0x62c4d8,7,-9,2,8);
            }
            p.dispose();
            return;
        }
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
