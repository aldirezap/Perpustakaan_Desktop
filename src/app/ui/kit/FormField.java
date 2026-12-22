package app.ui.kit;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.text.JTextComponent;

/** Label di atas input + pesan error merah di bawahnya (ruangnya selalu disediakan agar tidak "loncat"). */
public class FormField extends JPanel {
    public final JComponent input;
    private final JLabel error = new JLabel(" ");

    public FormField(String label, JComponent input) {
        this.input = input;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(l.getFont().deriveFont(Font.BOLD));
        l.setLabelFor(input);
        l.setBorder(BorderFactory.createEmptyBorder(0, 2, 4, 0));
        error.setForeground(Theme.DANGER);
        error.setFont(error.getFont().deriveFont(11.5f));
        error.setBorder(BorderFactory.createEmptyBorder(3, 2, 0, 0));
        for (JComponent c : new JComponent[]{l, input, error}) c.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (input instanceof JTextComponent) {
            Object st = input.getClientProperty(FlatClientProperties.STYLE);
            input.putClientProperty(FlatClientProperties.STYLE, (st == null ? "" : st + ";") + "margin: 8,10,8,10");
        }
        input.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, Math.max(38, input.getPreferredSize().height)));
        input.setPreferredSize(new java.awt.Dimension(input.getPreferredSize().width, Math.max(38, input.getPreferredSize().height)));
        add(l);
        add(input);
        add(error);
    }

    public String getText() {
        if (input instanceof JTextComponent) return ((JTextComponent) input).getText().trim();
        if (input instanceof JComboBox) return String.valueOf(((JComboBox<?>) input).getSelectedItem());
        return "";
    }

    public void setText(Object v) {
        String s = v == null ? "" : v.toString();
        if (input instanceof JTextComponent) ((JTextComponent) input).setText(s);
        else if (input instanceof JComboBox) ((JComboBox<?>) input).setSelectedItem(s);
    }

    public void setError(String msg) {
        error.setText(msg == null ? " " : msg);
        input.putClientProperty(FlatClientProperties.OUTLINE, msg == null ? null : FlatClientProperties.OUTLINE_ERROR);
    }

}
