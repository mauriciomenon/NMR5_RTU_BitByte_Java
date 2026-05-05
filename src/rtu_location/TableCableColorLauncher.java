package rtu_location;

import javax.swing.JFrame;

public final class TableCableColorLauncher {

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                createAndShowGUI();
            }
        });
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Codigo e Cores dos Cabos de UTRs");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        TableCableColor contentPane = new TableCableColor();
        contentPane.setOpaque(true);
        frame.setContentPane(contentPane);
        frame.pack();
        frame.setVisible(true);
    }

    private TableCableColorLauncher() {
    }
}
