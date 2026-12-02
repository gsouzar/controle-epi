package br.edu.unisenai.controleepi.data;

import android.content.Context;
import br.edu.unisenai.controleepi.model.Colaborador;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskCompletionSource;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.*;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ColaboradorRepository {
  private static final String CARACTERES = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%";
  private final FirebaseFirestore db = FirebaseFirestore.getInstance();

  public ListenerRegistration observar(EventListener<QuerySnapshot> callback) {
    return db.collection("colaboradores")
        .orderBy("nome")
        .addSnapshotListener(MetadataChanges.INCLUDE, callback);
  }

  /** Creates the Auth account without changing the technician's active Firebase session. */
  public Task<Void> cadastrar(Context context, String email, Colaborador colaborador) {
    TaskCompletionSource<Void> resultado = new TaskCompletionSource<>();
    FirebaseApp app = null;
    try {
      app = FirebaseApp.initializeApp(
          context.getApplicationContext(),
          FirebaseApp.getInstance().getOptions(),
          "colaborador_" + UUID.randomUUID().toString().replace("-", ""));
    } catch (RuntimeException e) {
      resultado.setException(e);
      return resultado.getTask();
    }

    FirebaseAuth auth = FirebaseAuth.getInstance(app);
    FirebaseApp appSecundario = app;
    auth.createUserWithEmailAndPassword(email, senhaInicial())
        .addOnCompleteListener(
            criar -> {
              if (!criar.isSuccessful() || criar.getResult() == null
                  || criar.getResult().getUser() == null) {
                Exception erro = criar.getException() != null
                    ? criar.getException()
                    : new IllegalStateException("O Firebase não retornou a conta criada.");
                descartar(appSecundario, auth);
                resultado.trySetException(erro);
                return;
              }

              FirebaseUser usuario = criar.getResult().getUser();
              String uid = usuario.getUid();
              Map<String, Object> perfil = new HashMap<>();
              perfil.put("perfil", "colaborador");
              perfil.put("email", email);

              WriteBatch lote = db.batch();
              lote.set(db.collection("usuarios").document(uid), perfil);
              lote.set(db.collection("colaboradores").document(uid), colaborador);
              lote.commit().addOnCompleteListener(
                  gravacao -> {
                    if (!gravacao.isSuccessful()) {
                      Exception erro = gravacao.getException() != null
                          ? gravacao.getException()
                          : new IllegalStateException("O Firestore não confirmou o cadastro.");
                      if (!erroDefinitivo(erro)) {
                        descartar(appSecundario, auth);
                        resultado.trySetException(
                            new ProvisionamentoColaboradorException(
                                false, true, erro));
                        return;
                      }
                      usuario.delete().addOnCompleteListener(
                          exclusao -> {
                            descartar(appSecundario, auth);
                            if (exclusao.isSuccessful()) resultado.trySetException(erro);
                            else resultado.trySetException(
                                new ProvisionamentoColaboradorException(
                                    false, true, exclusao.getException()));
                          });
                      return;
                    }

                    auth.sendPasswordResetEmail(email).addOnCompleteListener(
                        redefinicao -> {
                          descartar(appSecundario, auth);
                          if (redefinicao.isSuccessful()) resultado.trySetResult(null);
                          else resultado.trySetException(
                              new ProvisionamentoColaboradorException(
                                  true, false, redefinicao.getException()));
                        });
                  });
            });
    return resultado.getTask();
  }

  private static boolean erroDefinitivo(Exception erro) {
    if (!(erro instanceof FirebaseFirestoreException)) return false;
    FirebaseFirestoreException.Code codigo = ((FirebaseFirestoreException) erro).getCode();
    return codigo == FirebaseFirestoreException.Code.PERMISSION_DENIED
        || codigo == FirebaseFirestoreException.Code.ALREADY_EXISTS
        || codigo == FirebaseFirestoreException.Code.INVALID_ARGUMENT
        || codigo == FirebaseFirestoreException.Code.FAILED_PRECONDITION
        || codigo == FirebaseFirestoreException.Code.NOT_FOUND
        || codigo == FirebaseFirestoreException.Code.UNAUTHENTICATED;
  }

  private static String senhaInicial() {
    SecureRandom random = new SecureRandom();
    StringBuilder senha = new StringBuilder(32);
    for (int i = 0; i < 32; i++) senha.append(CARACTERES.charAt(random.nextInt(CARACTERES.length())));
    return senha.toString();
  }

  private static void descartar(FirebaseApp app, FirebaseAuth auth) {
    auth.signOut();
    app.delete();
  }
}
