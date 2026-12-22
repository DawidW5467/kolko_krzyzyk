package ru.example.kolko_i_krzyzyk;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

@SuppressLint({"SetTextI18n", "DiscouragedApi"})
public class PVPActivity extends AppCompatActivity {

    Field[] buttons = new Field[9];
    TextView playerText;
    Tura turaGry = Tura.X;
    boolean gameOver = false;

    private void showGameOverDialog(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Koniec gry")
                .setMessage(message)
                .setPositiveButton("Zagraj ponownie", (dialog, which) -> resetGame())
                .setNegativeButton("OK", null)
                .setCancelable(false)
                .show();
    }

    protected void win(Tura winner) {
        gameOver = true;
        String message;
        if (winner == Tura.X) {
            message = "X zwyciężył!";
            playerText.setText("Koniec: X wygrywa");
        } else if (winner == Tura.O) {
            message = "O zwyciężył!";
            playerText.setText("Koniec: O wygrywa");
        } else {
            message = "Remis!";
            playerText.setText("Koniec: Remis");
        }
        showGameOverDialog(message);
    }

    private boolean checkLine(int a, int b, int c) {
        if (buttons[a].znak != null && buttons[a].znak == buttons[b].znak && buttons[b].znak == buttons[c].znak) {
            win(buttons[a].znak);
            return true;
        }
        return false;
    }

    protected void checkForWinner() {
        if (checkLine(0, 1, 2)) return;
        if (checkLine(3, 4, 5)) return;
        if (checkLine(6, 7, 8)) return;

        if (checkLine(0, 3, 6)) return;
        if (checkLine(1, 4, 7)) return;
        if (checkLine(2, 5, 8)) return;

        if (checkLine(0, 4, 8)) return;
        if (checkLine(2, 4, 6)) return;

        boolean full = true;
        for (int i = 0; i < 9; i++) {
            if (buttons[i].znak == null) {
                full = false;
                break;
            }
        }
        if (full) {
            win(null);
        }
    }

    protected void buttonClicked(Button button, Tura tura, int index) {
        if (gameOver || buttons[index].znak != null) return;

        if (tura == Tura.X) {
            button.setBackground(ContextCompat.getDrawable(this, R.drawable.cross));
        } else {
            button.setBackground(ContextCompat.getDrawable(this, R.drawable.circle));
        }

        buttons[index].setCharacter(tura);

        checkForWinner();

        if (!gameOver) {
            turaGry = turaGry.next();
            playerText.setText("Tura: " + turaGry.name());
        }
    }

    protected Button getButton(String name) {
        int resID = getResources().getIdentifier(name, "id", getPackageName());
        return findViewById(resID);
    }

    private void resetGame() {
        gameOver = false;
        turaGry = Tura.X;
        playerText.setText("Tura: " + turaGry.name());
        for (int i = 0; i < 9; i++) {
            buttons[i].znak = null;
            buttons[i].btn.setBackground(buttons[i].defaultBackground);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game);
        playerText = findViewById(R.id.tvStatus);

        for (int i = 0; i < 9; i++) {
            final int index = i;
            String buttonId = "btn_0" + (i + 1);
            Button tmp = getButton(buttonId);
            buttons[i] = new Field(tmp, i);
            tmp.setOnClickListener(v -> buttonClicked(tmp, turaGry, index));
        }

        Button btnReset = findViewById(R.id.btnReset);
        if (btnReset != null) {
            btnReset.setOnClickListener(v -> resetGame());
        }
    }
}
