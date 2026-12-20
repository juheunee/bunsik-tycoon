package bunsik.client.render;

import bunsik.common.*;
import bunsik.common.Menu;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

// 한 식당의 테이블과 손님, 주방, 요리사를 같은 좌표계에 그린다.
public final class StoreRenderer {
    private StoreRenderer() { }
    public static void paint(Graphics2D g,StoreSnapshot state,int x,int y,boolean left, Consumer<Graphics2D> kitchen, String action) {
        paint(g, state, x, y, left, kitchen, action, null, 0);
    }
    public static void paint(Graphics2D g,StoreSnapshot state,int x,int y,boolean left,
            Consumer<Graphics2D> kitchen, String action, CustomerWalkAnimator animator, long nowMs) {
        paint(g,state,x,y,left,kitchen,action,animator,nowMs,null,null,null);
    }

    /** info: 같은 틱의 STORE_INFO (손님 유형 표시용, 아직 없으면 null이고 모두 일반 손님으로 그림) */
    public static void paint(Graphics2D g,StoreSnapshot state,int x,int y,boolean left,
            Consumer<Graphics2D> kitchen, String action, CustomerWalkAnimator animator, long nowMs,
            DowntownInterior interior, ChefWalk walk, StoreInfo info) {
        Sprites.quality(g);
        List<CustomerWalkAnimator.Visible> moving = animator == null ? List.of() : animator.visible(nowMs);
        if (interior != null) Sprites.downtownRoom(g, interior);
        else if (Sprites.pixelStyle()) Sprites.pixelRoom(g);
        else {
            g.setColor(new Color(56,37,25));g.fillRect(0,0,640,480);
            for(int ty=0;ty<480;ty+=36)for(int tx=0;tx<640;tx+=36){g.setColor((ty/36+tx/36)%2==0?new Color(255,246,222):new Color(244,221,176));g.fillRect(tx,ty,36,36);g.setColor(new Color(209,186,149));g.drawRect(tx,ty,36,36);}
            g.setColor(new Color(224,218,202));g.fillRect(12,92,92,380);
            for(int i=0;i<160;i++){int px=18+(i*37)%81,py=101+(i*53)%362;g.setColor(i%2==0?new Color(249,243,225):new Color(200,188,164));g.fillOval(px,py,2,2);}
        }
        g.setColor(new Color(174,150,111));g.fillRect(100,92,3,380);
        Sprites.center(g,"줄 서는 곳",57,121,10,new Color(125,90,54));
        for(var p:StoreLayout.QUEUE)Sprites.rounded(g,p.x()-16,p.y()+25,32,8,7,new Color(255,207,70),new Color(204,160,49));
        Sprites.rounded(g,22,438,70,25,4,new Color(177,40,21),null);Sprites.center(g,"어서오세요",57,455,10,Color.WHITE);
        // 화면 하단 그림자: 바닥 아래쪽 가장자리를 어둡게 해 깊이감 표현
        g.setPaint(new GradientPaint(0,452,new Color(60,30,10,0),0,480,new Color(60,30,10,90)));g.fillRect(0,452,640,28);
        if (kitchen==null) Sprites.kitchen(g);
        else kitchen.accept(g);
        var tablePositions=StoreLayout.tablesFor(state.tables().size());
        for(int i=0;i<state.tables().size();i++){
            var p=tablePositions.get(i);
            boolean walking = isWalking(moving, CustomerWalkAnimator.Destination.TABLE, i);
            var table = walking ? new StoreSnapshot.TableView(TableState.EMPTY, null, -1, 0, 0) : state.tables().get(i);
            Sprites.table(g,p.x(),p.y(),table,type(info,CustomerWalkAnimator.Destination.TABLE,i),interior);
        }
        for(int i=0;i<state.queue().size();i++){
            boolean walking = isWalking(moving, CustomerWalkAnimator.Destination.QUEUE, i);
            if (!walking) {var p=StoreLayout.QUEUE.get(i);var c=state.queue().get(i);Sprites.customer(g,p.x(),p.y(),c.patience(),c.appearance(),-1,type(info,CustomerWalkAnimator.Destination.QUEUE,i));}
        }
        for (var customer : moving) {
            int patience = customer.destination() == CustomerWalkAnimator.Destination.QUEUE
                    ? state.queue().get(customer.index()).patience()
                    : state.tables().get(customer.index()).patience();
            Sprites.customer(g,(int)Math.round(customer.x()),(int)Math.round(customer.y()),
                    patience,customer.appearance(),customer.frame(),customer.facing(),type(info,customer.destination(),customer.index()));
        }
        if (Sprites.pixelStyle() && walk != null)
            Sprites.walkingChef(g,x,y,walk,state.hands().get(0),state.hands().get(1));
        else Sprites.chef(g, x, y, left, state.hands().get(0), state.hands().get(1));
        if (!action.isEmpty()) {
            int hintX=Math.max(65,Math.min(StoreLayout.WIDTH-65,x));
            int hintY=y-81<85?y+21:y-81;
            Sprites.rounded(g,hintX-65,hintY,130,19,14,new Color(74,51,27),null);
            Sprites.center(g,action,hintX,hintY+14,10,Sprites.YELLOW);
        }
        Sprites.storeHeader(g, interior != null || Sprites.pixelStyle());
    }

    private static CustomerType type(StoreInfo info, CustomerWalkAnimator.Destination destination, int index) {
        if (info == null) return CustomerType.NORMAL;
        var types = destination == CustomerWalkAnimator.Destination.QUEUE ? info.queueTypes() : info.tableTypes();
        return index < types.size() ? types.get(index) : CustomerType.NORMAL;
    }

    // 걷는 손님이 목적지에도 겹쳐 그려지지 않도록 이동 중인지 확인한다.
    private static boolean isWalking(List<CustomerWalkAnimator.Visible> moving,
            CustomerWalkAnimator.Destination destination, int index) {
        for (var customer : moving) {
            if (customer.destination() == destination && customer.index() == index) return true;
        }
        return false;
    }
}
