import com.mysql.cj.x.protobuf.MysqlxPrepare;

import java.sql.*;

public class conexao {
    public User user;
    private Object getAuthenticateUsers(String email, String password){

        User user = null;

        final String DB_URL = "jdbc:mysql://localhost:3306/myStore";
        final String USERNAME = "root";
        final String PASSWORD ="";

        try{
            Connection comm = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);

            Statement stmt = comm.createStatement();
            String sql = "SELECT * FROM users WHERE email=? AND senha=?";
            PreparedStatement preparedStatement = comm.prepareStatement(sql);
            preparedStatement.setString(1,email);
            preparedStatement.setString(2,password);

            ResultSet resultSet = preparedStatement.executeQuery();
            if(resultSet.next()){
                user = new User();
                user.nome=resultSet.getString("nome");
                user.email=resultSet.getString("email");
                user.telefone=resultSet.getString("telefone");
                user.endereco=resultSet.getString("endereco");
                user.senha=resultSet.getString("senha");
            }
            stmt.close();
            comm.close();
        }catch (Exception e){
            e.printStackTrace();
        }
        return user;
    }
}
