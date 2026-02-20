import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

//GUI, janela principal
public class MainFrame extends JFrame {

    //campos da interface
    private final JTextField tfNome = new JTextField(20);
    private final JTextField tfTelefone = new JTextField(15);
    private final JTextField tfEmail = new JTextField(20);

    // Modelo para a JList que armazena os objetos Contato exibidos
    private final DefaultListModel<Contato> listModel = new DefaultListModel<>();
    private final JList<Contato> listaContatos = new JList<>(listModel);

    //persistencia do arquivo
    private final ContatoDAO dao;

    //lista que guarda os arquivos na memoria
    private final List<Contato> contatosEmMemoria = new ArrayList<>();

    //construtor
    public MainFrame(String caminhoArquivo) {
        super("Cadastro de Contatos - TDE 3");
        this.dao = new ContatoDAO(caminhoArquivo);
        initUI();
        carregarDados();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
    }


    //monta e organiza os componentes da interface
    private void initUI() {
        JPanel pCampos = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // linha 0, rótulo e campo do nome
        gbc.gridx = 0; gbc.gridy = 0;
        pCampos.add(new JLabel("Nome:"), gbc);
        gbc.gridx = 1;
        pCampos.add(tfNome, gbc);

        // Linha 1, rótulo e campo do telefone
        gbc.gridx = 0; gbc.gridy = 1;
        pCampos.add(new JLabel("Telefone:"), gbc);
        gbc.gridx = 1;
        pCampos.add(tfTelefone, gbc);

        // Linha 2, rótulo e campo do email
        gbc.gridx = 0; gbc.gridy = 2;
        pCampos.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        pCampos.add(tfEmail, gbc);

        //botoes de adicionar e remover cadastros
        JButton btnAdicionar = new JButton("Cadastrar");
        JButton btnExcluir = new JButton("Excluir");

        // ação do botão cadastrar
        btnAdicionar.addActionListener(e -> adicionarContato());

        // ação do botão excluir
        btnExcluir.addActionListener(e -> removerContato());

        JPanel pBotoes = new JPanel();
        pBotoes.add(btnAdicionar);
        pBotoes.add(btnExcluir);

        JScrollPane spLista = new JScrollPane(listaContatos);

        Container cp = getContentPane();
        cp.setLayout(new BorderLayout());
        cp.add(pCampos, BorderLayout.NORTH);
        cp.add(spLista, BorderLayout.CENTER);
        cp.add(pBotoes, BorderLayout.SOUTH);
    }


    //Lê do arquivo via DAO e coloca a lista em memória e a GUI
    //Chamado na inicialização para carregar contatos já salvos no contatos.txt
    private void carregarDados() {
        contatosEmMemoria.clear();
        contatosEmMemoria.addAll(dao.carregarTodos());
        atualizarListaGUI();
    }

    //Cria um objeto a partir do campo, adiciona na lista da memória e salva, tambem limpa os campos de entrada logo após adicionar
    private void adicionarContato() {
        String nome = tfNome.getText().trim();
        String telefone = tfTelefone.getText().trim();
        String email = tfEmail.getText().trim();

        //validacao pra ver se o nome não é vazio
        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "O nome é obrigatório.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        //cria um contanto novo e adiciona ele
        Contato novo = new Contato(nome, telefone, email);
        contatosEmMemoria.add(novo);
        dao.salvarTodos(contatosEmMemoria);
        atualizarListaGUI();
        limparCampos();
    }


    //remocao de um contato, atualiza a lista em memoria e regrava os arquivos.
    private void removerContato() {
        int indice = listaContatos.getSelectedIndex();
        if (indice == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um contato para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Contato selecionado = contatosEmMemoria.get(indice);
        int opcao = JOptionPane.showConfirmDialog(this,
                "Deseja realmente excluir o contato:\n" + selecionado.getNome() + "?",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION);

        if (opcao == JOptionPane.YES_OPTION) {
            contatosEmMemoria.remove(indice);
            dao.salvarTodos(contatosEmMemoria); // atualiza o arquivo
            atualizarListaGUI();
        }
    }



    //Atualiza a lista toda vez que algo muda no gui
    private void atualizarListaGUI() {
        listModel.clear();
        for (Contato c : contatosEmMemoria) {
            listModel.addElement(c);
        }
    }

    //muda os campos pra "" para facilitar na hora de cadastrar outro
    private void limparCampos() {
        tfNome.setText("");
        tfTelefone.setText("");
        tfEmail.setText("");
        tfNome.requestFocus();
    }
}
