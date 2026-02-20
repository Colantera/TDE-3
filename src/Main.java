public class Main {
    public static void main(String[] args) {
        String caminho = "contatos.txt";
        javax.swing.SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(caminho);
            frame.setVisible(true);
        });
    }
}