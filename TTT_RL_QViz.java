// Simplified template with Q-learning visualization hooks.
// NOTE: You must merge this manually with your project if class names differ.

import javax.swing.*;
import java.awt.*;
import java.io.Serializable;
import java.util.*;

public class TTT_RL_QViz extends JFrame {

    private final JTextArea qUpdateArea = new JTextArea(6, 40);

    public TTT_RL_QViz() {
        setTitle("TicTacToe Q-Learning Visualization");
        setSize(600, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        qUpdateArea.setEditable(false);
        qUpdateArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        add(new JScrollPane(qUpdateArea), BorderLayout.SOUTH);

        QLearningAgent agent = new QLearningAgent('O', 'X');
        agent.setListener((s,a,r,sPrime,oldQ,newQ,td,maxNext,terminal) -> {
            SwingUtilities.invokeLater(() -> {
                qUpdateArea.setText(
                    "State s:\n" + prettyBoard(s) +
                    "Action: " + a + "\n" +
                    "Reward r: " + r + "\n" +
                    (terminal ? "Terminal state\n" :
                        "max_a' Q(s',a'): " + maxNext + "\n" +
                        "Next s':\n" + prettyBoard(sPrime)) +
                    "Old Q: " + oldQ + "\n" +
                    "TD: " + td + "\n" +
                    "New Q: " + newQ + "\n"
                );
            });
        });
    }

    private String prettyBoard(String s) {
        char[] b = s.toCharArray();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 9; i++) {
            sb.append(b[i] == ' ' ? '.' : b[i]);
            if (i % 3 == 2) sb.append("\n");
            else sb.append(' ');
        }
        return sb.toString();
    }

    interface QUpdateListener {
        void onUpdate(String s, int a, double r, String sPrime,
                      double oldQ, double newQ, double td, double maxNext,
                      boolean terminal);
    }

    class QLearningAgent implements Serializable {
        private final char me, opp;
        private double alpha = 0.5, gamma = 0.9, epsilon = 0.2;
        private final Map<String,double[]> q = new HashMap<>();
        private transient QUpdateListener listener;

        QLearningAgent(char me, char opp) { this.me = me; this.opp = opp; }
        void setListener(QUpdateListener l){ this.listener = l; }

        private void ensureState(String s){
            if (!q.containsKey(s)) q.put(s, new double[9]);
        }

        private void updateQ(String s, int a, double r, String sPrime){
            ensureState(s); ensureState(sPrime);
            double[] rowS = q.get(s);
            double[] rowSp = q.get(sPrime);

            double oldQ = rowS[a];
            double maxNext = Arrays.stream(rowSp).max().orElse(0);
            double td = r + gamma * maxNext - oldQ;
            double newQ = oldQ + alpha * td;
            rowS[a] = newQ;

            if (listener != null)
                listener.onUpdate(s,a,r,sPrime,oldQ,newQ,td,maxNext,false);
        }

        private void updateQTerminal(String s, int a, double r){
            ensureState(s);
            double[] row = q.get(s);
            double oldQ = row[a];
            double td = r - oldQ;
            double newQ = oldQ + alpha * td;
            row[a] = newQ;

            if (listener != null)
                listener.onUpdate(s,a,r,null,oldQ,newQ,td,0,true);
        }
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> new TTT_RL_QViz().setVisible(true));
    }
}
