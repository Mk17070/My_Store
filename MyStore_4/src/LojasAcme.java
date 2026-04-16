import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.text.ParseException;

public class LojasAcme extends JDialog{
    private JTextField tfNOme;
    private JTextField tfEmail;
    //private JTextField tfTelefone;
    private JTextField tfEndereco;
    private JPasswordField pfSenha;
    private JPasswordField pfConfirmaSenha;
    private JButton btnAdicionar;
    private JButton btnConsultar;
    private JButton btnExcluir;
    private JButton btnAtualizar;
    private JPanel AcmePanel;
    private JComboBox cb_Codigo;
    private JFormattedTextField tfTelefone;

    public LojasAcme(JFrame parent){
        super(parent);
        setTitle("Criar uma nova Conta");
        setContentPane(AcmePanel);
        setMinimumSize(new Dimension(1200, 800));
        setModal(true);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        MaskCampos maskCampos = new MaskCampos();
        try{
            new JFormattedTextField(maskCampos.maskTelefone(tfTelefone));
        }
        catch (ParseException e){
            e.printStackTrace();
        }


        /******************************************
         * Popular o ComboBox;
         *****************************************/
        DefaultComboBoxModel<Integer> comboBoxModel = new DefaultComboBoxModel<>();
        try{
            Connection comm = Conexao.getConnection();
            String Sql = "SELECT id FROM users";
            PreparedStatement statement = comm.prepareStatement(Sql);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()){
                int id = resultSet.getInt("id");
                comboBoxModel.addElement(id);
            }
        }
        catch (SQLException e){
            e.printStackTrace();
        }
        JComboBox<Integer> cb_Integer = new JComboBox<>(comboBoxModel);

        cb_Codigo.setModel(cb_Integer.getModel());
        Integer id = (Integer) cb_Codigo.getSelectedItem();
        ConsutarToDataBase(id);

        /****************************************
         * Fim do Popular ComboBox
         ***************************************/


        btnAdicionar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                RegistraUsuario();
            }
        });
        btnConsultar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                    JOptionPane.showMessageDialog(LojasAcme.this, "A Consulta " +
                        "é Realizada Selecionando o ID no ComboBox", "NÃO DESENVOLVIDO",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
        btnAtualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int resposta = JOptionPane.showOptionDialog(null,
                        "Você Gostaria de Atualizar os Dados?", "Pergunta",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null,null,null);

                if(resposta == JOptionPane.YES_NO_OPTION){
                    tfNOme.setEditable(true);
                    tfEmail.setEditable(true);
                    tfTelefone.setEditable(true);
                    tfEndereco.setEditable(true);
                    pfSenha.setEditable(true);
                    pfConfirmaSenha.setEditable(true);

                    AtualizarUsuario();
                }
            }
        });

        btnExcluir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ExcluirUsuario();
            }
        });
        setVisible(true);

    }

    private void RegistraUsuario(){
        String nome = tfNOme.getText();
        String email = tfEmail.getText();
        String telefone = tfTelefone.getText();
        String endereco = tfEndereco.getText();
        String senha = String.valueOf(pfSenha.getPassword());
        String confirmaSenha = String.valueOf(pfConfirmaSenha.getPassword());

        if (nome.isEmpty() || email.isEmpty() || telefone.isEmpty() || endereco.isEmpty() || senha.isEmpty()){
            JOptionPane.showMessageDialog(this, "Por favor, preencha todos os campos", "Tente Novamente", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if(!senha.equals(confirmaSenha)){
            JOptionPane.showMessageDialog(this, "Senha não corresponde", "Tente novamente", JOptionPane.ERROR_MESSAGE);
            return;
        }

        user = addUserToDatabase(nome, email, telefone, endereco, senha);
        if(user != null){
            dispose();
        }
        else{
            JOptionPane.showMessageDialog(this, "Falha ao registrar novo usuário", "Tente novamente", JOptionPane.ERROR_MESSAGE);
        }
    }

    public User user;
    private User addUserToDatabase(String nome, String email, String telefone, String endereco, String senha){
        User user = null;

        Connection conn = Conexao.getConnection();

        try {
            Statement stmt = conn.createStatement();
            String sql = "INSERT INTO users (nome, email, telefone, endereco, senha)" + "VALUES (?,?,?,?,?)";
            PreparedStatement preparedStatement = conn.prepareStatement(sql);
            preparedStatement.setString(1, nome);
            preparedStatement.setString(2, email);
            preparedStatement.setString(3,telefone);
            preparedStatement.setString(4, endereco);
            preparedStatement.setString(5,senha);

            int addedRows = preparedStatement.executeUpdate();
            if(addedRows>0){
                user = new User();
                user.nome=nome;
                user.email=email;
                user.telefone=telefone;
                user.endereco=endereco;
                user.senha=senha;
            }
            //stmt.close();
            //conn.close();
            JOptionPane.showMessageDialog(this, "Sucesso", "Confirme para retornar",JOptionPane.INFORMATION_MESSAGE);
            LojasAcme lojasAcme = new LojasAcme (null);
        }catch (Exception e){
            e.printStackTrace();
        }

        return user;
    }
    /*********************
     * Consutar Usuário
     * *********************/

    private User ConsutarToDataBase(Integer id){

        Connection comm = Conexao.getConnection();

        cb_Codigo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Integer SelectID = (Integer) cb_Codigo.getSelectedItem();
                if(SelectID != null){
                    try{
                        String Sql = "SELECT nome, email, telefone, endereco, senha FROM users WHERE id=?";
                        PreparedStatement statement = comm.prepareStatement(Sql);
                        statement.setInt(1,SelectID);

                        ResultSet resultSet = statement.executeQuery();

                        if(resultSet.next()){
                            String nome = resultSet.getString("nome");
                            String email = resultSet.getString("email");
                            String telefone = resultSet.getString("telefone");
                            String endereco = resultSet.getString("endereco");
                            String senha = resultSet.getString("senha");

                            tfNOme.setText(nome);
                            tfEmail.setText(email);
                            tfTelefone.setText(telefone);
                            tfEndereco.setText(endereco);
                            pfSenha.setText(senha);

                            tfNOme.setEditable(false);
                            tfEmail.setEditable(false);
                            tfTelefone.setEditable(false);
                            tfEndereco.setEditable(false);
                            pfSenha.setEditable(false);
                            pfConfirmaSenha.setEditable(false);

                            UIManager.put("OptionPane.yesButtonText", "Sim");
                            UIManager.put("OptionPane.noButtonText", "Não");


                            int resposta = JOptionPane.showConfirmDialog(null, "Você " +
                                    "Gostaria de Continuar?", "Pergunta",JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null);

                            if(resposta == JOptionPane.NO_OPTION){
                                tfNOme.setEditable(true);
                                tfEmail.setEditable(true);
                                tfTelefone.setEditable(true);
                                tfEndereco.setEditable(true);
                                pfSenha.setEditable(true);
                                pfConfirmaSenha.setEditable(true);

                                tfNOme.setText("");
                                tfEmail.setText("");
                                tfTelefone.setText("");
                                tfEndereco.setText("");
                                pfSenha.setText("");
                                pfConfirmaSenha.setText("");

                                tfNOme.requestFocus();
                            }
                        }
                    }
                    catch (Exception ex){
                        ex.printStackTrace();
                    }
                }
            }
        });
        return user;
    }
    /*********************
     * Fim do Consutar Usuário
     * *********************/

    /*******************
    * Atualizar Usuario
     *******************/
    public void AtualizarUsuario(){
        Integer idUsuario = (Integer) cb_Codigo.getSelectedItem();

        String Nome = tfNOme.getText();
        String Email = tfEmail.getText();
        String Telefone = tfTelefone.getText();
        String Endereco = tfEndereco.getText();
        String Senha = String.valueOf(pfSenha.getPassword());
        String ConfirmaSenha = String.valueOf(pfConfirmaSenha.getPassword());

        tfNOme.requestFocus();

        if(Nome.isEmpty() || Email.isEmpty() || Telefone.isEmpty() ||
                Endereco.isEmpty() || Senha.isEmpty()){
            JOptionPane.showMessageDialog(this, "Por Favor, " +
                    "Preencha Todos os Campos", "Tente Novamente", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if(!Senha.equals(ConfirmaSenha)){
            JOptionPane.showMessageDialog(this, "A Senha Não Corresponde",
                    "Tente Novamente", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean Sucesso = AtualizarUsuarioNoBanco(idUsuario,Nome,Email,
                Telefone,Endereco,Senha);

        if(Sucesso){
            JOptionPane.showMessageDialog(this, "Dados Atualizados", "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE);

            tfNOme.setEditable(false);
            tfEmail.setEditable(false);
            tfTelefone.setEditable(false);
            tfEndereco.setEditable(false);
            pfSenha.setEditable(false);
            pfConfirmaSenha.setEditable(false);

            tfNOme.setText("");
            tfEmail.setText("");
            tfTelefone.setText("");
            tfEndereco.setText("");
            pfSenha.setText("");
            pfConfirmaSenha.setText("");

            tfNOme.requestFocus();
        }
        else{
            JOptionPane.showMessageDialog(this, "Falha ao Atualizar o Usuário", "Tente Novamente",
                    JOptionPane.ERROR_MESSAGE);
        }

    }
    private boolean AtualizarUsuarioNoBanco(Integer id, String nome, String email, String telefone,
                                            String endereco, String senha){
        boolean sucesso = false;

        try {
            Connection conn = Conexao.getConnection();
            String sql = "UPDATE users SET nome=?, email=?, telefone=?, endereco=?, senha=? WHERE id=?";
            PreparedStatement preparedStatement = conn.prepareStatement(sql);
            preparedStatement.setString(1, nome);
            preparedStatement.setString(2, email);
            preparedStatement.setString(3, telefone);
            preparedStatement.setString(4, endereco);
            preparedStatement.setString(5, senha);
            preparedStatement.setInt(6, id);

            int updateRows = preparedStatement.executeUpdate();

            if(updateRows > 0){
                sucesso = true;
            }

        }
        catch (Exception e){
            e.printStackTrace();
        }
        return sucesso;
    }
    /*******************
     * Fim Atualizar Usuario
     *******************/

    /*******************
     * Excluir Usuario
     *******************/

    private void ExcluirUsuario(){
        Integer idUsuario = (Integer) cb_Codigo.getSelectedItem();

        int confirmacao = JOptionPane.showConfirmDialog(this, "Tem Certeza de Que Deseja Excluir o Usuário?",
                "Confirmação de Exclusão", JOptionPane.YES_NO_OPTION);

        if(confirmacao == JOptionPane.YES_NO_OPTION){
            try{
                Connection conn = Conexao.getConnection();
                Statement stm = conn.createStatement();

                String sql = "DELETE FROM users WHERE id=?";
                PreparedStatement preparedStatement = conn.prepareStatement(sql);
                preparedStatement.setInt(1,idUsuario);

                int delRows = preparedStatement.executeUpdate();
                if(delRows > 0 ){
                    JOptionPane.showMessageDialog(this, "Usuário" +
                            "Excluído Com Sucesso", "Exclusão Realizaa", JOptionPane.INFORMATION_MESSAGE);
                }
                else {
                    JOptionPane.showMessageDialog(this, "Falha ao Excluir Usuário",
                            "Erro de Exclusão", JOptionPane.ERROR_MESSAGE);
                }
            }
            catch (Exception e){
                e.printStackTrace();
            }
            return;
        }
    }

    /*********************
     * Fim Excluir Usuario
     *********************/



}
