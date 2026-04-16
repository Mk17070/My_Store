import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class LoginForm extends JDialog{
    private JTextField tfEmail;
    private JPasswordField pfSenha;
    private JButton btnOK;
    private JButton btnCancelar;
    private JPanel loginPanel;

    public LoginForm(JFrame parent){
        super(parent);
        setTitle("Acesso ao Sistema");
        setContentPane(loginPanel);
        setMinimumSize(new Dimension(800,600));
        setModal(true);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        btnOK.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String email = tfEmail.getText();
                String senha = String.valueOf(pfSenha.getPassword());

                user = (User) getAuthenticateUser(email, senha);

                if(user != null){
                    dispose();
                }
                else{
                    JOptionPane.showMessageDialog(LoginForm.this,
                            "E-mail e Senha Inválidos","Tente novamente",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        setVisible(true);
    }


    /**************************/
    /*********** ATENÇÃO ***************/
    /**************************/

    public User user;
    private Object getAuthenticateUser(String email, String senha){
        User user=null;

        Connection conn = Conexao.getConnection();
        try{
            Statement stmt = conn.createStatement();
            String sql = "SELECT * FROM users WHERE email=? AND senha=?";
            PreparedStatement preparedStatement = conn.prepareStatement(sql);
            preparedStatement.setString(1,email);
            preparedStatement.setString(2,senha);

            ResultSet resultSet = preparedStatement.executeQuery();
            if(resultSet.next()){
                user = new User();
                user.nome=resultSet.getString("nome");
                user.email=resultSet.getString("email");
                user.telefone=resultSet.getString("telefone");
                user.endereco=resultSet.getString("endereco");
                user.senha=resultSet.getString("senha");
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        return user;
    }

    /**************************/
    /********** ATENÇÃO ****************/
    /**************************/



    public static void main(String[] args) {
        LoginForm loginForm = new LoginForm(null);

        User user = loginForm.user;
        if(user!=null){
            String message = "Sucesso na Autenticação de: " +user.nome +
                    "\nE-mail: " + user.email +
                    "\nTelefone: " + user.telefone +
                    "\nEndereço: " + user.endereco;
            JOptionPane.showMessageDialog(null, message);
            LojasAcme lojasAcme = new LojasAcme (null);
        }
        else{
            JOptionPane.showMessageDialog(null,"Autenticação Cancelada");
        }
    }
}
