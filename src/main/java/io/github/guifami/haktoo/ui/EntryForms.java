package io.github.guifami.haktoo.ui;

import io.github.guifami.haktoo.application.Accounts;
import io.github.guifami.haktoo.domain.Rules;
import io.github.guifami.haktoo.ui.App.Services;
import javax.swing.JPasswordField;

/** The forms that appear before the login. */
final class EntryForms {

    private EntryForms() {
    }

    static Form login(App app, Services services, Tasks tasks, String message) {
        var form = new Form(tasks).line(Look.title("Entre com a sua conta"), 0);
        var name = form.text("Usuário");
        var password = form.password("Senha");
        form.submit("Entrar",
                        () -> {
                            var typedName = name.getText();
                            var typedPassword = textOf(password);
                            return () -> services.accounts().logIn(typedName, typedPassword);
                        },
                        user -> app.showClassroom(services, user))
                .link("Esqueci a senha", () -> app.showRecovery(services))
                .link("Ainda não tem uma conta? Cadastre-se", () -> app.showRegistration(services))
                .show(message);
        return form;
    }

    static Form registration(App app, Services services, Tasks tasks) {
        var form = new Form(tasks).line(Look.title("Crie a sua conta"), 0);
        var name = form.text("Usuário");
        var email = form.text("E-mail");
        var enrollment = form.text("RA");
        var password = form.password("Senha");
        return form.submit("Cadastrar",
                        () -> {
                            var typedName = name.getText();
                            var typedEmail = email.getText();
                            var typedEnrollment = enrollment.getText();
                            var typedPassword = textOf(password);
                            return () -> services.accounts().register(
                                    typedName, typedEmail, typedEnrollment, typedPassword);
                        },
                        user -> app.showClassroom(services, user))
                .link("Já tenho uma conta", () -> app.showLogin(services, ""));
    }

    static Form recovery(App app, Services services, Tasks tasks) {
        var form = new Form(tasks)
                .line(Look.title("Crie outra senha"), 0)
                .line(Look.paragraph("Vamos enviar um código para o e-mail da conta."), 10);
        var enrollment = form.text("RA");
        var email = form.text("E-mail");
        return form.submit("Enviar código",
                        () -> {
                            var typedEnrollment = enrollment.getText();
                            var typedEmail = email.getText();
                            return () -> services.accounts().recover(typedEnrollment, typedEmail);
                        },
                        recovery -> app.showCode(services, recovery))
                .link("Voltar", () -> app.showLogin(services, ""));
    }

    static Form code(App app, Services services, Tasks tasks, Accounts.Recovery recovery) {
        var form = new Form(tasks)
                .line(Look.title("Confira o seu e-mail"), 0)
                .line(Look.paragraph("Digite o código de seis números. Ele vale por 15 minutos."), 10);
        var code = form.text("Código");
        return form.submit("Continuar",
                        () -> {
                            var typedCode = code.getText();
                            return () -> {
                                recovery.confirm(typedCode);
                                return recovery;
                            };
                        },
                        confirmed -> app.showNewPassword(services, confirmed))
                .link("Pedir outro código", () -> app.showRecovery(services));
    }

    static Form newPassword(App app, Services services, Tasks tasks, Accounts.Recovery recovery) {
        var form = new Form(tasks).line(Look.title("Escolha a nova senha"), 0);
        var password = form.password("Nova senha");
        var confirmation = form.password("Confirme a senha");
        return form.submit("Salvar",
                () -> {
                    var typedPassword = textOf(password);
                    var typedConfirmation = textOf(confirmation);
                    return () -> {
                        Rules.check(typedPassword.equals(typedConfirmation), "As senhas são diferentes.");
                        recovery.changePassword(typedPassword);
                        return "Senha alterada. Agora é só entrar.";
                    };
                },
                message -> app.showLogin(services, message));
    }

    private static String textOf(JPasswordField field) {
        return new String(field.getPassword());
    }
}
