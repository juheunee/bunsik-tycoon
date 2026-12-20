package bunsik.client.ui;

import bunsik.client.RecordBook;
import bunsik.client.render.Sprites;
import bunsik.common.Message;
import bunsik.common.MessageType;
import java.awt.*;
import java.util.List;
import javax.swing.*;

// 영업 결과를 보여 주고 1P 재시작이나 2P 대기실 복귀를 안내한다.
public final class ResultPanel extends JPanel {
    public record Score(String nickname,int satisfaction,int sales,int gold,int customers) { }
    private List<Score> scores=List.of();
    private int winner=-2;
    private int localSlot;
    // 내 기록이 같은 모드의 개인 최고 기록을 넘었는지 (내 만족도 아래 신기록 표시)
    private boolean newRecord;
    private final JButton retry,home;
    public ResultPanel(Runnable onRetry,Runnable onHome){
        setLayout(null);retry=UiKit.button("다시 하기",Sprites.RED,onRetry);home=UiKit.button("처음 화면으로",new Color(122,83,56),onHome);add(retry);add(home);
    }
    // GAME_OVER의 인원과 점수 항목을 검사하고 슬롯 순서대로 결과를 저장한다.
    public void showResult(Message message,int slot){
        if(message.type()!=MessageType.GAME_OVER)throw new IllegalArgumentException("Expected GAME_OVER");
        int count=message.getInt(1),win=message.getInt(0);
        if(count<1||count>2||slot<0||slot>=count||message.size()!=count+2||(count==1 ? win!=-2 : win < -1||win>=count))throw new IllegalArgumentException("Invalid result");
        var list=new java.util.ArrayList<Score>();
        for(int i=0;i<count;i++){
            String[] fields=message.get(i+2).split(":",-1);if(fields.length!=5)throw new IllegalArgumentException("Invalid score");
            int satisfaction=Integer.parseInt(fields[1]),sales=Integer.parseInt(fields[2]),gold=Integer.parseInt(fields[3]),customers=Integer.parseInt(fields[4]);
            if(satisfaction < -1||satisfaction>100||sales<0||gold<0||customers<0)throw new IllegalArgumentException("Invalid score values");
            list.add(new Score(fields[0],satisfaction,sales,gold,customers));
        }
        scores=List.copyOf(list);winner=win;localSlot=slot;newRecord=false;retry.setText(count==1?"다시 하기":"대기실로");repaint();
    }
    public void setNewRecord(boolean value){newRecord=value;repaint();}
    public void setRetryEnabled(boolean enabled) {
        retry.setEnabled(enabled);
        repaint();
    }
    String caption() {
        return switch (winner) {
            case -2 -> "오늘 영업도 수고하셨습니다!";
            case -1 -> "무승부";
            default -> winner == localSlot ? "승리" : "패배";
        };
    }
    @Override public void doLayout(){UiKit.bounds(this,retry,410,470,180,56);UiKit.bounds(this,home,610,470,180,56);}
    @Override protected void paintComponent(Graphics graphics){
        super.paintComponent(graphics);Graphics2D g=UiKit.canvas(this,graphics);UiKit.backdrop(g);
        Sprites.center(g,"영업 종료!",600,141,44,Color.WHITE);Sprites.center(g,"영업 종료!",600,137,42,Sprites.RED);
        Sprites.center(g,caption(),600,187,20,UiKit.INK);
        Sprites.rounded(g,285,220,640,172,14,new Color(0,0,0,35),null);
        Sprites.rounded(g,280,214,640,172,14,UiKit.CREAM,new Color(173,159,137));
        g.setColor(Sprites.RED);g.fillRoundRect(282,216,636,42,12,12);g.fillRect(282,237,636,21);
        String[] headers={"사장님","만족도","판매","골드","손님"};int[] xs={406,562,664,760,856};
        for(int i=0;i<headers.length;i++)Sprites.center(g,headers[i],xs[i],243,16,Color.WHITE);
        for(int row=0;row<scores.size();row++){
            if((winner>=0&&winner==row)||scores.size()==1){g.setColor(new Color(255,222,135));g.fillRect(283,258+row*64,634,64);}
            Score score=scores.get(row);
            String nickname = scores.size() == 2 && row == localSlot ? score.nickname()+" (나)" : score.nickname();
            String[] cells={nickname,score.satisfaction()<0?"-":score.satisfaction()+"%",""+score.sales(),""+score.gold(),""+score.customers()};
            for(int i=0;i<cells.length;i++)Sprites.center(g,cells[i],xs[i],299+row*64,20,i==1?new Color(181,39,26):UiKit.INK);
            // 이름 칸 왼쪽 위 별점 (만족도 기준 0~3개, 두 줄 모두 같은 자리), 빈 별은 회색
            int stars=RecordBook.stars(score.satisfaction());
            for(int i=0;i<3;i++)Sprites.pixelArt(g,Sprites.STAR,326+i*19,266+row*64-i*4,2,i>=stars);
            if(newRecord&&row==localSlot){
                Sprites.rounded(g,522,302+row*64,80,18,6,Sprites.RED,new Color(120,24,14));
                Sprites.center(g,"신기록!",562,315+row*64,12,Color.WHITE);
            }
        }
        if (scores.size() == 2) {
            String status = retry.isEnabled() ? "승리 기준: 만족도 → 판매 수" : "서버가 대기실을 준비하는 중";
            Sprites.center(g,status,600,449,13,new Color(144,103,73));
        }
        g.dispose();
    }
}
