package ma.emsi.cheradi.tp1cheradi.jsf;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Named
@ViewScoped
public class Bb implements Serializable {

    private static final long serialVersionUID = 1L;

    private String roleSysteme;
    private boolean roleSystemeChangeable = true;
    private List<SelectItem> listeRolesSysteme;

    private String question;
    private String reponse;
    private StringBuilder conversation = new StringBuilder();

    @Inject
    private FacesContext facesContext;

    /** ✅ Ajouts pour le panel debug */
    private String texteRequeteJson;   // JSON envoyé
    private String texteReponseJson;   // JSON retourné
    private boolean debug = true;      // pour rendered="#{bb.debug}" dans la page (mets false en prod)

    public Bb() {}

    public String getRoleSysteme() { return roleSysteme; }
    public void setRoleSysteme(String roleSysteme) { this.roleSysteme = roleSysteme; }

    public boolean isRoleSystemeChangeable() { return roleSystemeChangeable; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getReponse() { return reponse; }
    public void setReponse(String reponse) { this.reponse = reponse; }

    public String getConversation() { return conversation.toString(); }
    public void setConversation(String conversation) { this.conversation = new StringBuilder(conversation); }

    /** ✅ Getters/Setters requis par le XHTML */
    public String getTexteRequeteJson() { return texteRequeteJson; }
    public void setTexteRequeteJson(String texteRequeteJson) { this.texteRequeteJson = texteRequeteJson; }

    public String getTexteReponseJson() { return texteReponseJson; }
    public void setTexteReponseJson(String texteReponseJson) { this.texteReponseJson = texteReponseJson; }

    public boolean isDebug() { return debug; }
    public void setDebug(boolean debug) { this.debug = debug; }

    /** ✅ Basculement du mode Debug/Normal (utilisé par le bouton) */
    public void toggleDebug() {
        this.setDebug(!isDebug());
    }

    public String envoyer() {
        if (question == null || question.isBlank()) {
            FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Texte question vide", "Il manque le texte de la question");
            facesContext.addMessage(null, message);
            return null;
        }

        // ✅ Simule le "JSON envoyé" (coté requête)
        this.texteRequeteJson = "{\n" +
                "  \"roleSysteme\": " + quote(roleSysteme) + ",\n" +
                "  \"question\": " + quote(question) + "\n" +
                "}";

        // Construction de la "réponse" actuelle
        this.reponse = "||";
        if (this.conversation.isEmpty()) {
            this.reponse += roleSysteme.toUpperCase(Locale.FRENCH) + "\n";
            this.roleSystemeChangeable = false;
        }
        this.reponse += question.toLowerCase(Locale.FRENCH) + "||";

        // ✅ Simule le "JSON retourné" (coté réponse)
        this.texteReponseJson = "{\n" +
                "  \"reponse\": " + quote(this.reponse) + ",\n" +
                "  \"statut\": \"OK\"\n" +
                "}";

        afficherConversation();
        return null;
    }

    private void afficherConversation() {
        this.conversation.append("== User:\n").append(question)
                .append("\n== Serveur:\n").append(reponse).append("\n");
    }

    public List<SelectItem> getRolesSysteme() {
        if (this.listeRolesSysteme == null) {
            this.listeRolesSysteme = new ArrayList<>();
            String role = """
                    You are a helpful assistant. You help the user to find the information they need.
                    If the user type a question, you answer it.
                    """;
            this.listeRolesSysteme.add(new SelectItem(role, "Assistant"));

            role = """
                    You are an interpreter. You translate from English to French and from French to English.
                    If the user type a French text, you translate it into English.
                    If the user type an English text, you translate it into French.
                    If the text contains only one to three words, give some examples of usage of these words in English.
                    """;
            this.listeRolesSysteme.add(new SelectItem(role, "Traducteur Anglais-Français"));

            role = """
                    Your are a travel guide. If the user type the name of a country or of a town,
                    you tell them what are the main places to visit in the country or the town
                    are you tell them the average price of a meal.
                    """;
            this.listeRolesSysteme.add(new SelectItem(role, "Guide touristique"));
        }
        return this.listeRolesSysteme;
    }

    /** ✅ Petite aide utilitaire pour échapper les guillemets dans le JSON */
    private static String quote(String s) {
        if (s == null) return "null";
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    /** Nouveau chat : termine la portée view */
    public String nouveauChat() { return "index"; }
}
