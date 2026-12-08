package utilisateur;

import domaineskiable.Arc;
import domaineskiable.Piste;
import domaineskiable.RemonteeMecanique;
import enumeration.EtatArc;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Gestionnaire extends Utilisateur {

    public static final int MAX_TENTATIVES = 3;
    private static final String LOGIN_DEFAUT = "admin";
    private static final String MDP_DEFAUT = "admin123";

    private String login;
    private String motDePasseHash;
    private int nombreTentativesEchouees;

    public Gestionnaire(String profil) {
        super(profil);
        this.login = LOGIN_DEFAUT;
        this.motDePasseHash = hashMD5(MDP_DEFAUT);
        this.nombreTentativesEchouees = 0;
    }

    public Gestionnaire(String profil, String login, String motDePasse) {
        super(profil);
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("Le login du gestionnaire ne peut pas être nul ou vide.");
        }
        if (motDePasse == null || motDePasse.isBlank()) {
            throw new IllegalArgumentException("Le mot de passe ne peut pas être nul ou vide.");
        }
        this.login = login;
        this.motDePasseHash = hashMD5(motDePasse);
        this.nombreTentativesEchouees = 0;
    }

    @Override
    public String getTypeProfil() {
        return "GESTIONNAIRE";
    }

    public boolean authentifier(String login, String motDePasse) {
        if (nombreTentativesEchouees >= MAX_TENTATIVES) {
            return false;
        }
        if (login == null || motDePasse == null) {
            nombreTentativesEchouees++;
            return false;
        }
        boolean succes = this.login.equals(login) && this.motDePasseHash.equals(hashMD5(motDePasse));
        if (succes) {
            nombreTentativesEchouees = 0;
        } else {
            nombreTentativesEchouees++;
        }
        return succes;
    }

    public boolean authentifier(String mdp) {
        return authentifier(this.login, mdp);
    }

    public void modifierEtatArc(Arc arc, EtatArc nouvelEtat) {
        if (arc == null) {
            throw new IllegalArgumentException("L'arc à modifier ne peut pas être nul.");
        }
        if (nouvelEtat == null) {
            throw new IllegalArgumentException("Le nouvel état ne peut pas être nul.");
        }
        arc.setEtat(nouvelEtat);
    }

    public void modifierEtatPiste(Piste p, EtatArc e) {
        modifierEtatArc(p, e);
    }

    public void modifierEtatRemontee(RemonteeMecanique r, EtatArc e) {
        modifierEtatArc(r, e);
    }

    public boolean estVerrouille() {
        return nombreTentativesEchouees >= MAX_TENTATIVES;
    }

    public void reinitialiserVerrouillage() {
        this.nombreTentativesEchouees = 0;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("Le login ne peut pas être nul ou vide.");
        }
        this.login = login;
    }

    public void setMotDePasse(String nouveauMotDePasse) {
        if (nouveauMotDePasse == null || nouveauMotDePasse.isBlank()) {
            throw new IllegalArgumentException("Le nouveau mot de passe ne peut pas être nul ou vide.");
        }
        this.motDePasseHash = hashMD5(nouveauMotDePasse);
    }

    public int getNombreTentativesEchouees() {
        return nombreTentativesEchouees;
    }

    public void reinitialiserTentatives() {
        this.nombreTentativesEchouees = 0;
    }

    private String hashMD5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("L'algorithme MD5 n'est pas disponible.", e);
        }
    }
}
