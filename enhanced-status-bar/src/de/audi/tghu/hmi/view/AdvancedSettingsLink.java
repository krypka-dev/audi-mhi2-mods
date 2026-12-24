package de.audi.tghu.hmi.view;

/** A line of a settings list that opens another screen. */
public final class AdvancedSettingsLink extends SubmenuWidget {
    private final String text;

    public AdvancedSettingsLink(String text,int event) {
        this.text=text;
        setWidgetName("advancedSettings");
        setBitmaps(new int[]{8047,8260,8109,8110});
        setBitmapsRtl(new int[]{8047,9030,9031,9032});
        setEvent(event);
    }
    public String getText() { return text; }
    protected void setCurrentLineDescription(LineDescription line) {
        super.setCurrentLineDescription(line);
        if(cells==null || cells.length<1) return;
        LabelCellWidget label=(LabelCellWidget)cells[0];
        if(label!=null) label.setText(getText());
    }
}
