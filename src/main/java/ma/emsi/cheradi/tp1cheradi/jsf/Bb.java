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

// ✅ Imports LLM
import ma.emsi.cheradi.tp1cheradi.llm.JsonUtilPourGemini;
import ma.emsi.cheradi.tp1cheradi.llm.LlmInteraction;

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

    /** ✅ Injection de l’utilitaire JSON/LLM (Gemini) */
    @Inject
    private JsonUtilPourGemini jsonUtil;

    /** ✅ Champs pour le panel debug */
    private String texteRequeteJson;   // JSON envoyé
    private String texteReponseJson;   // JSON retourné
    private boolean debug = true;      // rendered="#{bb.debug}" (mets false en prod)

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

    /** ✅ Envoyer la question en utilisant l’API Gemini via JsonUtilPourGemini */
    public String envoyer() {
        if (question == null || question.isBlank()) {
            FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Texte question vide", "Il manque le texte de la question");
            facesContext.addMessage(null, message);
            return null;
        }

        try {
            // Première requête : on fige le rôle système et on l’envoie à l’utilitaire
            if (this.conversation.isEmpty()) {
                this.roleSystemeChangeable = false;
            }
            jsonUtil.setSystemRole(this.roleSysteme);

            // Appel LLM
            LlmInteraction interaction = jsonUtil.envoyerRequete(question);

            // ✅ Met à jour la réponse affichée et les JSON pour le panel debug
            this.reponse = interaction.reponseExtraite();
            this.texteRequeteJson = interaction.questionJson();
            this.texteReponseJson = interaction.reponseJson();

            // Historiser la conversation
            afficherConversation();

        } catch (Exception e) {
            FacesMessage message =
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Problème de connexion avec l'API du LLM",
                            "Problème de connexion avec l'API du LLM : " + e.getMessage());
            facesContext.addMessage(null, message);
        }

        return null; // rester sur la même page
    }

    private void afficherConversation() {
        // Optionnel : inclure le rôle en tête lors du tout premier échange
        if (this.conversation.isEmpty() && this.roleSysteme != null && !this.roleSysteme.isBlank()) {
            this.conversation.append("== Rôle système :\n")
                    .append(roleSysteme.toUpperCase(Locale.FRENCH))
                    .append("\n");
        }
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
            // 🌟 Nouveau rôle Bonus
            role = """
            You are a poetic mentor who answers every question with both wisdom and beauty.
            Your tone is kind, inspiring, and metaphorical.
            You mix practical advice with soft, poetic imagery to touch the reader’s emotions.
            """;
            this.listeRolesSysteme.add(new SelectItem(role, "Poète Conseiller"));
        }
        return this.listeRolesSysteme;
    }

    /** Nouveau chat : termine la portée view */
    public String nouveauChat() { return "index"; }
}
