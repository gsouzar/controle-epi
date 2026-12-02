package br.edu.unisenai.controleepi;

import android.os.Bundle;

public class AguardandoPerfilActivity extends BaseActivity {
  @Override
  protected String perfilExigido() {
    return null;
  }

  @Override
  protected void criarTela(Bundle b) {
    getLayoutInflater().inflate(R.layout.activity_espera, corpo, true);
    titulo("Liberação de acesso");
  }

  @Override
  protected void carregar() {}
}
