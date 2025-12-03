 Exemplo 1 — Acesso a método de um objeto nulo
public class Exemplo1 {
    public static void main(String[] args) {
        String nome = null;

        System.out.println(nome.length());  // NullPointerException
    }
}


Motivo: a variável nome está null, então não existe objeto para chamar length().

Como evitar:

if (nome != null) {
    System.out.println(nome.length());
}

 Exemplo 2 — Atributo não inicializado
class Pessoa {
    String nome; // não inicializado
}

public class Exemplo2 {
    public static void main(String[] args) {
        Pessoa p = new Pessoa();
        System.out.println(p.nome.length());   // NullPointerException
    }
}


Motivo: p.nome é null.

Como evitar:

p.nome = "";
System.out.println(p.nome.length());

 Exemplo 3 — Array com elementos nulos
public class Exemplo3 {
    public static void main(String[] args) {
        String[] lista = new String[3];
        lista[0] = "Java";
        // lista[1] e lista[2] são null

        System.out.println(lista[1].toUpperCase()); // NullPointerException
    }
}


Como evitar:

if (lista[1] != null) {
    System.out.println(lista[1].toUpperCase());
}

 Exemplo 4 — Autoboxing com null
public class Exemplo4 {
    public static void main(String[] args) {
        Integer numero = null;
        int x = numero; // unboxing → NullPointerException
    }
}


Como evitar:

Integer numero = null;
int x = (numero != null ? numero : 0);



/####################/

1. Exemplo de Hard-Coded (Hardcoded Credentials)

Este é um erro clássico e extremamente comum.

 Código vulnerável:
public class LoginService {
    public boolean autenticar(String usuario, String senha) {
        // hardcoded credentials (NUNCA fazer isso!)
        String userPadrao = "admin";
        String senhaPadrao = "123456";

        return usuario.equals(userPadrao) && senha.equals(senhaPadrao);
    }
}

 Por que é vulnerável?

Segredo exposto no código-fonte

Fácil de vazar em GitHub

Ferramentas SAST detectam automaticamente como "Hardcoded Password"

Facilita ataques


Forma correta (boa prática):
public class LoginService {
    public boolean autenticar(String usuario, String senha) {

        String userPadrao = System.getenv("APP_USER");
        String senhaPadrao = System.getenv("APP_PASS");

        if (userPadrao == null || senhaPadrao == null) {
            throw new IllegalStateException("Credenciais não configuradas.");
        }

        return usuario.equals(userPadrao) && senha.equals(senhaPadrao);
    }
}


Melhor prática: usar Vault (HashiCorp), AWS Secrets Manager, Azure KeyVault, GCP Secret Manager.

💉 2. Exemplo de SQL Injection em Java (Statement)
 Código vulnerável (SQL Injection):
public User buscarUsuario(String nome) throws Exception {
    String sql = "SELECT * FROM usuarios WHERE nome = '" + nome + "'";

    Connection conn = DriverManager.getConnection(DB_URL);
    Statement stmt = conn.createStatement();
    ResultSet rs = stmt.executeQuery(sql);

    if (rs.next()) {
        return new User(rs.getInt("id"), rs.getString("nome"));
    }

    return null;
}

Como o ataque ocorre?

O atacante envia no campo “nome”:

' OR '1'='1


A query final fica:

SELECT * FROM usuarios WHERE nome = '' OR '1'='1'


 Retorna todos os usuários (grave).
 Dependendo do driver, pode até permitir DROP TABLE.


 Forma correta — PreparedStatement (seguro)
public User buscarUsuario(String nome) throws Exception {
    String sql = "SELECT * FROM usuarios WHERE nome = ?";

    Connection conn = DriverManager.getConnection(DB_URL);
    PreparedStatement stmt = conn.prepareStatement(sql);
    stmt.setString(1, nome);

    ResultSet rs = stmt.executeQuery();

    if (rs.next()) {
        return new User(rs.getInt("id"), rs.getString("nome"));
    }

    return null;
}