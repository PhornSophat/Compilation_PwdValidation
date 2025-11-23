import java.io.*;

public class Main {
    public static void main(String[] args) throws Exception {
        Reader reader = new FileReader("input.txt");
        PasswordLexer lexer = new PasswordLexer(reader);
        while (lexer.yylex() != null) {
            // yylex() already prints tokens
        }
    }
}
