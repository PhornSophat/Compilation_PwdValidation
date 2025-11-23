%%
%class PasswordLexer
%unicode
%public
%type String
%line
%column

%%

.+  {
        String pass = yytext();

        boolean hasLower = pass.matches(".*[a-z].*");
        boolean hasUpper = pass.matches(".*[A-Z].*");
        boolean hasDigit = pass.matches(".*[0-9].*");
        boolean hasSpecial = pass.matches(".*[@$!%*?&].*");
        boolean longEnough = pass.length() >= 8;

        if (hasLower && hasUpper && hasDigit && hasSpecial && longEnough) {
            System.out.println("Valid password: " + pass);
        } else {
            System.out.println("Invalid password: " + pass);
        }

        return "OK";
    }

[\r\n]+     { /* ignore */ }

<<EOF>>     { return null; }
