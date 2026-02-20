import java.io.*;
import java.util.ArrayList;
import java.util.List;

//salvar e carregar os dados
//DAO = Data Access Object
public class ContatoDAO {

    //Atributos
    private final File arquivo;
    private final String separador = ";";

    //construtor
    public ContatoDAO(String caminhoArquivo) {
        this.arquivo = new File(caminhoArquivo);
    }

    //carregar cada contato
    public List<Contato> carregarTodos() {
        List<Contato> lista = new ArrayList<>();
        if (!arquivo.exists()) return lista;

        try (BufferedReader br = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] partes = linha.split(separador, -1);
                if (partes.length >= 3) {
                    lista.add(new Contato(partes[0], partes[1], partes[2]));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return lista;
    }

    //deixar salvo os contatos
    public void salvarTodos(List<Contato> contatos) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(arquivo, false))) {
            for (Contato c : contatos) {
                bw.write(c.getNome() + separador + c.getTelefone() + separador + c.getEmail());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
