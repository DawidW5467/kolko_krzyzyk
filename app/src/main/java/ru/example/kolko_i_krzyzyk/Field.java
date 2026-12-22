package ru.example.kolko_i_krzyzyk;

import android.graphics.drawable.Drawable;
import android.widget.Button;

public class Field {

    public int index;
    public Tura znak = null;
    public Button btn;
    public Drawable defaultBackground;

    public Field(Button button, int index){
        this.btn = button;
        this.index = index;
        this.defaultBackground = button.getBackground();
    }

    public void setCharacter(Tura znak){
        this.znak = znak;
    }
}
