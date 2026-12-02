package br.edu.unisenai.controleepi;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import br.edu.unisenai.controleepi.data.AuthRepository;
import br.edu.unisenai.controleepi.util.*;

public class LoginActivity extends AppCompatActivity {
  private EditText email, senha;
  private View entrar, cadastrar, redefinir, progresso;
  private TextView mensagem, statusLogin;
  private AuthRepository auth;
  private OperacaoViewModel operacao;

  @Override
  protected void onCreate(Bundle b) {
    super.onCreate(b);
    setContentView(R.layout.activity_login);
    Ui.inset(findViewById(R.id.loginRoot));
    email = findViewById(R.id.email);
    senha = findViewById(R.id.senha);
    entrar = findViewById(R.id.entrar);
    cadastrar = findViewById(R.id.cadastrar);
    redefinir = findViewById(R.id.esqueciSenha);
    progresso = findViewById(R.id.progresso);
    mensagem = findViewById(R.id.mensagem);
    statusLogin = findViewById(R.id.statusLogin);
    if (!ControleEpiApp.configurado()) {
      mensagem.setText(
          "Configuração necessária\n\n"
              + "Crie um projeto Firebase, registre br.edu.unisenai.controleepi e coloque"
              + " google-services.json em app/. Depois compile novamente. Consulte o README.");
      entrar.setEnabled(false);
      cadastrar.setEnabled(false);
      return;
    }
    auth = new AuthRepository();
    operacao = new androidx.lifecycle.ViewModelProvider(this).get(OperacaoViewModel.class);
    entrar.setOnClickListener(v -> entrar());
    cadastrar.setOnClickListener(v -> solicitarAcesso());
    redefinir.setOnClickListener(v -> redefinirSenha());
  }

  @Override
  protected void onStart() {
    super.onStart();
    if (auth != null) {
      if (auth.usuario() != null) abrir();
      else acompanhar();
    }
  }

  private void entrar() {
    if (operacao.autenticacao != null && !operacao.autenticacao.isComplete()) return;
    String e = email.getText().toString().trim(), s = senha.getText().toString();
    if (!Validacao.email(e)) {
      email.setError("Informe um e-mail válido.");
      return;
    }
    if (!Validacao.senha(s)) {
      senha.setError("Use pelo menos 6 caracteres.");
      return;
    }
    mensagem.setText("");
    operacao.criandoConta = false;
    operacao.autenticacao = auth.entrar(e, s);
    acompanhar();
  }

  private void acompanhar() {
    if (operacao == null || operacao.autenticacao == null) {
      ocupado(false);
      return;
    }
    statusLogin.setText(operacao.criandoConta ? R.string.criando_conta : R.string.entrando);
    ocupado(true);
    operacao.autenticacao.addOnCompleteListener(
        this,
        t -> {
          ocupado(false);
          operacao.autenticacao = null;
          if (t.isSuccessful()) abrir();
          else mensagem.setText(MensagensErro.traduzir(t.getException()));
        });
  }

  private void ocupado(boolean b) {
    entrar.setEnabled(!b);
    cadastrar.setEnabled(!b);
    redefinir.setEnabled(!b);
    progresso.setVisibility(b ? View.VISIBLE : View.GONE);
  }

  private void redefinirSenha() {
    String e = email.getText().toString().trim();
    if (!Validacao.email(e)) {
      email.setError("Informe o e-mail da conta.");
      return;
    }
    mensagem.setText("");
    statusLogin.setText("Enviando link de redefinição…");
    ocupado(true);
    auth.redefinirSenha(e)
        .addOnCompleteListener(
            this,
            tarefa -> {
              ocupado(false);
              mensagem.setText(
                  tarefa.isSuccessful()
                      ? "Se o e-mail estiver cadastrado, você receberá um link para definir uma nova senha."
                      : MensagensErro.traduzir(tarefa.getException()));
            });
  }

  private void solicitarAcesso() {
    new AlertDialog.Builder(this)
        .setTitle("Solicitar acesso")
        .setMessage(
            "Informe seu e-mail ao técnico de segurança. Ele fará o cadastro completo no app e"
                + " você receberá um link para definir a senha. Não crie uma conta por esta tela.")
        .setPositiveButton("Entendi", null)
        .show();
  }

  private void abrir() {
    startActivity(
        new Intent(this, AguardandoPerfilActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    finish();
  }
}
