package de.audi.tghu.hmi.view;

import de.audi.atip.hmi.event.KeyEvent;

/** One check box of Advanced settings: show or hide one value of the status line. */
public final class StatusLineCheck extends CheckBoxWidget {
    private static final String[] TEXT={"Status line: battery voltage","Status line: fuel level"};
    private static final String[] NAME={"statusLineVoltage","statusLineFuel"};
    private static final int KNOB_PRESS=17;
    private final int value;

    public StatusLineCheck(int value) {
        this.value=value;
        setWidgetName(NAME[value]);
        setBitmaps(new int[]{8213,8214});
    }
    public String getText() { return TEXT[value]; }

    protected void setCurrentLineDescription(LineDescription line) {
        super.setCurrentLineDescription(line);
        if(cells==null || cells.length<2) return;
        LabelCellWidget label=(LabelCellWidget)cells[0];
        if(label!=null) label.setText(getText());
        AbstractCheckBoxCellWidget box=(AbstractCheckBoxCellWidget)cells[1];
        if(box!=null) {
            assignBitmapNames();
            box.setMapping(null);
            box.setAlignment(3,0,0,-1);
            updateValue();
        }
    }
    protected void updateValue() {
        if(cells!=null && cells.length>1 && cells[1]!=null)
            ((AbstractCheckBoxCellWidget)cells[1]).setValue(StatusLineSettings.shown(value)?1:0);
    }
    public void connected(InitializationContext c) {
        super.connected(c);
        updateValue();
        StatusLineSettings.attach(this);
    }
    public void disconnecting() {
        StatusLineSettings.detach(this);
        super.disconnecting();
    }
    public void keyPressed(KeyEvent e) {
        if(e.isConsumed() || e.getKeyCode()!=KNOB_PRESS || !hasState(36)) return;
        e.consume(false);
        StatusLineSettings.toggle(value);
    }
    void settingsChanged() {
        updateValue();
        setCompositeDirty(0);
        notifyMenuManager();
        if(parent!=null) triggerRepaint();
    }
}
