package br.edu.unisenai.controleepi.data;

/** Signals that a client-side account provisioning step needs a human-readable status. */
public final class ProvisionamentoColaboradorException extends Exception {
  private final boolean cadastroSalvo;
  private final boolean verificarFirebase;

  public ProvisionamentoColaboradorException(
      boolean cadastroSalvo, boolean verificarFirebase, Throwable causa) {
    super(causa);
    this.cadastroSalvo = cadastroSalvo;
    this.verificarFirebase = verificarFirebase;
  }

  public boolean cadastroSalvo() {
    return cadastroSalvo;
  }

  public boolean verificarFirebase() {
    return verificarFirebase;
  }
}
