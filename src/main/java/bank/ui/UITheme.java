package bank.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class UITheme {
    private UITheme() {}
    public static final Color PRIMARY=new Color(0x4F46E5), PRIMARY_DARK=new Color(0x3730A3), PRIMARY_SOFT=new Color(0xEEF2FF);
    public static final Color ACCENT=new Color(0x06B6D4), SUCCESS=new Color(0x059669), WARNING=new Color(0xD97706), DANGER=new Color(0xDC2626);
    public static final Color BG=new Color(0xF6F7FB), CARD_BG=Color.WHITE, TEXT=new Color(0x172033), MUTED=new Color(0x6B7280), BORDER=new Color(0xE5E7EB), SIDEBAR=new Color(0x111827);
    public static final Font FONT_HERO=new Font("Segoe UI",Font.BOLD,34), FONT_TITLE=new Font("Segoe UI",Font.BOLD,24), FONT_SECTION=new Font("Segoe UI",Font.BOLD,18);
    public static final Font FONT_SUBTITLE=new Font("Segoe UI",Font.PLAIN,13), FONT_LABEL=new Font("Segoe UI",Font.BOLD,12), FONT_FIELD=new Font("Segoe UI",Font.PLAIN,14), FONT_BUTTON=new Font("Segoe UI",Font.BOLD,13);

    public static void install(){ try{UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());}catch(Exception ignored){} UIManager.put("OptionPane.messageFont",FONT_FIELD); UIManager.put("OptionPane.buttonFont",FONT_BUTTON); }
    public static JButton primaryButton(String text){return new RoundedButton(text,PRIMARY,Color.WHITE,PRIMARY_DARK);}
    public static JButton successButton(String text){return new RoundedButton(text,SUCCESS,Color.WHITE,new Color(0x047857));}
    public static JButton secondaryButton(String text){return new RoundedButton(text,PRIMARY_SOFT,PRIMARY,new Color(0xE0E7FF));}
    public static JButton dangerButton(String text){return new RoundedButton(text,new Color(0xFEE2E2),DANGER,new Color(0xFECACA));}
    public static JButton flatButton(String text){JButton b=new JButton(text);b.setFont(FONT_BUTTON);b.setForeground(PRIMARY);b.setContentAreaFilled(false);b.setBorderPainted(false);b.setFocusPainted(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));b.setBorder(new EmptyBorder(7,2,7,2));return b;}
    public static JTextField textField(){JTextField f=new JTextField();styleField(f);return f;}
    public static JPasswordField passwordField(){JPasswordField f=new JPasswordField();styleField(f);return f;}
    private static void styleField(JTextField f){f.setFont(FONT_FIELD);f.setForeground(TEXT);f.setBackground(Color.WHITE);f.setCaretColor(PRIMARY);f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER,1,true),new EmptyBorder(10,12,10,12)));}
    public static JPanel card(){RoundedPanel p=new RoundedPanel(20,CARD_BG);p.setBorder(new EmptyBorder(22,22,22,22));return p;}
    public static JLabel label(String text){JLabel l=new JLabel(text);l.setFont(FONT_LABEL);l.setForeground(TEXT);return l;}
    public static JLabel muted(String text){JLabel l=new JLabel(text);l.setFont(FONT_SUBTITLE);l.setForeground(MUTED);return l;}
    public static void styleTable(JTable t){t.setFont(FONT_FIELD);t.setForeground(TEXT);t.setBackground(Color.WHITE);t.setSelectionBackground(PRIMARY_SOFT);t.setSelectionForeground(TEXT);t.setGridColor(new Color(0xF0F1F5));t.setShowVerticalLines(false);t.setRowHeight(38);t.setIntercellSpacing(new Dimension(0,1));JTableHeader h=t.getTableHeader();h.setFont(FONT_LABEL);h.setForeground(MUTED);h.setBackground(new Color(0xF9FAFB));h.setPreferredSize(new Dimension(h.getWidth(),38));h.setBorder(BorderFactory.createMatteBorder(0,0,1,0,BORDER));}
    public static JScrollPane scroll(JComponent c){JScrollPane s=new JScrollPane(c);s.setBorder(BorderFactory.createLineBorder(BORDER));s.getViewport().setBackground(Color.WHITE);return s;}
    public static JPanel fieldGroup(String title,JComponent field){JPanel g=new JPanel();g.setOpaque(false);g.setLayout(new BoxLayout(g,BoxLayout.Y_AXIS));JLabel l=label(title);l.setAlignmentX(Component.LEFT_ALIGNMENT);field.setAlignmentX(Component.LEFT_ALIGNMENT);field.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));g.add(l);g.add(Box.createRigidArea(new Dimension(0,7)));g.add(field);return g;}
    public static final class RoundedPanel extends JPanel{private final int radius;private final Color fill;public RoundedPanel(int radius,Color fill){this.radius=radius;this.fill=fill;setOpaque(false);}@Override protected void paintComponent(Graphics g){Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g2.setColor(fill);g2.fillRoundRect(0,0,getWidth(),getHeight(),radius,radius);g2.dispose();super.paintComponent(g);}}
    private static final class RoundedButton extends JButton{private Color current;private final Color base,hover;RoundedButton(String text,Color bg,Color fg,Color hover){super(text);this.current=bg;this.base=bg;this.hover=hover;setFont(FONT_BUTTON);setForeground(fg);setFocusPainted(false);setBorderPainted(false);setContentAreaFilled(false);setOpaque(false);setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));setBorder(new EmptyBorder(11,18,11,18));addMouseListener(new MouseAdapter(){public void mouseEntered(MouseEvent e){current=RoundedButton.this.hover;repaint();}public void mouseExited(MouseEvent e){current=base;repaint();}});}@Override protected void paintComponent(Graphics g){Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g2.setColor(current);g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);g2.dispose();super.paintComponent(g);}}
}
