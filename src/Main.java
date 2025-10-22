import view.MainView; // importe a sua view

public class Main {
    public static void main(String[] args) {
        // Inicializa a MainView na thread do Swing
        javax.swing.SwingUtilities.invokeLater(() -> {
            MainView mainView = new MainView();
            mainView.setVisible(true);
        });
    }
}
