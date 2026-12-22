package ru.example.kolko_i_krzyzyk;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

@SuppressLint({"SetTextI18n", "DiscouragedApi"})
public class PVEActivity extends AppCompatActivity {

    Field[] buttons = new Field[9];
    TextView playerText;
    Tura turaGry = Tura.X;
    boolean gameOver = false;
    boolean isComputerThinking = false;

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

    protected boolean checkForWinner() {
        Tura[] board = new Tura[9];
        for (int i = 0; i < 9; i++) {
            board[i] = buttons[i].znak;
        }

        int score = evaluateBoard(board);
        if (score == 10) {
            win(Tura.O);
            return true;
        } else if (score == -10) {
            win(Tura.X);
            return true;
        } else if (isBoardFull(board)) {
            win(null); // Draw
            return true;
        }
        return false;
    }

    protected void buttonClicked(Button button, Tura tura, int index) {
        if (gameOver || buttons[index].znak != null || (tura == Tura.X && isComputerThinking)) return;

        if (tura == Tura.X) {
            button.setBackground(ContextCompat.getDrawable(this, R.drawable.cross));
        } else {
            button.setBackground(ContextCompat.getDrawable(this, R.drawable.circle));
        }
        buttons[index].setCharacter(tura);

        if (!checkForWinner()) {
            turaGry = turaGry.next();
            playerText.setText("Tura: " + turaGry.name());
            
            if (turaGry == Tura.O) {
                isComputerThinking = true;
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    isComputerThinking = false;
                    makeComputerMove();
                }, 500);
            }
        }
    }
    
    private void makeComputerMove() {
        if (gameOver) return;
        
        Tura[] board = new Tura[9];
        for (int i = 0; i < 9; i++) {
            board[i] = buttons[i].znak;
        }
        
        int bestMove = findBestMove(board);
        if (bestMove != -1) {
            buttonClicked(buttons[bestMove].btn, Tura.O, bestMove);
        }
    }

    protected Button getButton(String name) {
        int resID = getResources().getIdentifier(name, "id", getPackageName());
        return findViewById(resID);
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
            tmp.setOnClickListener(v -> {
                if (turaGry == Tura.X) {
                    buttonClicked(tmp, turaGry, index);
                }
            });
        }
        
        Button btnReset = findViewById(R.id.btnReset);
        if (btnReset != null) {
            btnReset.setOnClickListener(v -> resetGame());
        }
    }
    
    private void resetGame() {
        gameOver = false;
        isComputerThinking = false;
        turaGry = Tura.X;
        playerText.setText("Tura: " + turaGry.name());
        for (int i = 0; i < 9; i++) {
            buttons[i].znak = null;
            buttons[i].btn.setBackground(buttons[i].defaultBackground);
        }
    }

    private int evaluateBoard(Tura[] board) {
        // Rzędy
        if (board[0] != null && board[0] == board[1] && board[1] == board[2]) return board[0] == Tura.O ? 10 : -10;
        if (board[3] != null && board[3] == board[4] && board[4] == board[5]) return board[3] == Tura.O ? 10 : -10;
        if (board[6] != null && board[6] == board[7] && board[7] == board[8]) return board[6] == Tura.O ? 10 : -10;
        // Kolumny
        if (board[0] != null && board[0] == board[3] && board[3] == board[6]) return board[0] == Tura.O ? 10 : -10;
        if (board[1] != null && board[1] == board[4] && board[4] == board[7]) return board[1] == Tura.O ? 10 : -10;
        if (board[2] != null && board[2] == board[5] && board[5] == board[8]) return board[2] == Tura.O ? 10 : -10;
        // Skosy
        if (board[0] != null && board[0] == board[4] && board[4] == board[8]) return board[0] == Tura.O ? 10 : -10;
        if (board[2] != null && board[2] == board[4] && board[4] == board[6]) return board[2] == Tura.O ? 10 : -10;

        return 0; 
    }

    private boolean isBoardFull(Tura[] board) {
        for (int i = 0; i < 9; i++) {
            if (board[i] == null) return false;
        }
        return true;
    }

    private int minimax(Tura[] board, int depth, boolean isMax) {
        int score = evaluateBoard(board);

        if (score == 10) return score - depth;
        if (score == -10) return score + depth;
        if (isBoardFull(board)) return 0;

        int best;
        if (isMax) {
            best = -1000;
            for (int i = 0; i < 9; i++) {
                if (board[i] == null) {
                    board[i] = Tura.O;
                    best = Math.max(best, minimax(board, depth + 1, false));
                    board[i] = null;
                }
            }
        } else {
            best = 1000;
            for (int i = 0; i < 9; i++) {
                if (board[i] == null) {
                    board[i] = Tura.X;
                    best = Math.min(best, minimax(board, depth + 1, true));
                    board[i] = null;
                }
            }
        }
        return best;
    }

    private int findBestMove(Tura[] board) {
        int bestVal = -1000;
        int bestMove = -1;

        for (int i = 0; i < 9; i++) {
            if (board[i] == null) {
                board[i] = Tura.O;
                int moveVal = minimax(board, 0, false);
                board[i] = null;

                if (moveVal > bestVal) {
                    bestMove = i;
                    bestVal = moveVal;
                }
            }
        }
        return bestMove;
    }
}
