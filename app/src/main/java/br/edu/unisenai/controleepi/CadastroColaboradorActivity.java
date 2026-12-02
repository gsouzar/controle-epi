package br.edu.unisenai.controleepi;

import android.os.Bundle;
import android.widget.*;
import br.edu.unisenai.controleepi.data.ColaboradorRepository;
import br.edu.unisenai.controleepi.data.ProvisionamentoColaboradorException;
import br.edu.unisenai.controleepi.model.Colaborador;
import br.edu.unisenai.controleepi.util.Validacao;

public class CadastroColaboradorActivity extends FormularioActivity {
  protected int layoutFormulario() {
    return R.layout.activity_cadastro_colaborador;
  }

  protected String colecao() {
    return "colaboradores";
  }

  protected void preparar(Bundle b) {
    titulo("Cadastrar colaborador");
    ((TextView) findViewById(R.id.ajuda))
        .setText(
            "Informe o e-mail e os dados funcionais. A conta, o perfil e a ficha serão criados no"
                + " Firebase; o colaborador receberá um link para definir a senha.");
  }

  @Override
  protected boolean podeConsultarPendente() {
    return false;
  }

  @Override
  protected void pendenciaSemTarefa() {
    String texto =
        "O cadastro foi interrompido antes de receber a confirmação do Firebase. Para evitar"
            + " uma conta duplicada, não envie novamente agora. Confira Authentication e as"
            + " coleções usuarios e colaboradores no Firebase antes de repetir.";
    ((TextView) findViewById(R.id.ajuda)).setText(texto);
    findViewById(R.id.salvar).setEnabled(false);
    travarFormulario();
    erro(texto);
  }

  @Override
  protected String mensagemSucesso() {
    EditText email = findViewById(R.id.emailColaborador);
    return "Cadastro salvo no Firebase. Link para definir a senha enviado para "
        + Ui.texto(email)
        + ".";
  }

  @Override
  protected boolean tratarFalha(Exception erro) {
    Throwable causa = erro;
    while (causa != null && !(causa instanceof ProvisionamentoColaboradorException))
      causa = causa.getCause();
    if (!(causa instanceof ProvisionamentoColaboradorException)) return false;

    ProvisionamentoColaboradorException estado = (ProvisionamentoColaboradorException) causa;
    String texto;
    if (estado.cadastroSalvo()) {
      texto =
          "A conta e a ficha foram salvas no Firebase, mas o link para definir a senha não foi"
              + " enviado. O colaborador pode usar ‘Esqueci minha senha’ na tela de entrada."
              + " Confira também Authentication > Modelos de e-mail.";
    } else if (estado.verificarFirebase()) {
      texto =
          "O Firebase não confirmou todas as etapas. Não tente cadastrar o mesmo e-mail de novo"
              + " ainda; confira Authentication, usuarios e colaboradores no Console Firebase.";
    } else {
      return false;
    }
    erro(texto);
    Button concluir = findViewById(R.id.salvar);
    concluir.setText("Concluir");
    concluir.setEnabled(true);
    concluir.setOnClickListener(v -> finish());
    return true;
  }

  private void travarFormulario() {
    findViewById(R.id.emailColaborador).setEnabled(false);
    findViewById(R.id.nome).setEnabled(false);
    findViewById(R.id.matricula).setEnabled(false);
    findViewById(R.id.setor).setEnabled(false);
  }

  protected void salvar() {
    EditText email = findViewById(R.id.emailColaborador),
        nome = findViewById(R.id.nome),
        matricula = findViewById(R.id.matricula),
        setor = findViewById(R.id.setor);
    String emailValor = Ui.texto(email).toLowerCase(java.util.Locale.ROOT);
    if (!Validacao.email(emailValor) || emailValor.length() > 254) {
      email.setError("Informe um e-mail válido.");
      return;
    }
    if (!Validacao.texto(Ui.texto(nome), 120)) {
      nome.setError("Informe o nome.");
      return;
    }
    if (!Validacao.texto(Ui.texto(matricula), 30)) {
      matricula.setError("Informe a matrícula (até 30 caracteres).");
      return;
    }
    if (!Validacao.texto(Ui.texto(setor), 80)) {
      setor.setError("Informe o setor.");
      return;
    }
    Colaborador colaborador = new Colaborador();
    colaborador.setNome(Ui.texto(nome).trim());
    colaborador.setMatricula(Ui.texto(matricula).trim());
    colaborador.setSetor(Ui.texto(setor).trim());
    enviar(new ColaboradorRepository().cadastrar(this, emailValor, colaborador));
  }
}
