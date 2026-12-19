import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * LEÇON 1 : parler à un LLM sans framework.
 *
 * Objectif : voir ce que Spring AI fait à votre place. Ici, tout est à la main :
 * une requête HTTP, du JSON en texte, une réponse en JSON.
 *
 * Lancer (aucune dépendance, aucun Maven, juste le JDK 21) :
 *   & "C:\Program Files\Eclipse Adoptium\jdk-21.0.11.10-hotspot\bin\java.exe" Lecon01.java
 *
 * Accents mal affichés dans PowerShell ? Lancez d'abord : chcp 65001
 */
public class Lecon01 {

	static final String OLLAMA = "http://localhost:11434/api/chat";
	static final String MODELE = "qwen3:8b";

	static final HttpClient CLIENT = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(5))
			.build();

	public static void main(String[] args) throws Exception {

		// ─────────────────────────────────────────────────────────────────────────────
		// EXERCICE 1 : la requête minimale. Lancez tel quel et LISEZ le JSON brut.
		//   Repérez : message.content      → la réponse
		//             prompt_eval_count    → tokens envoyés (votre prompt)
		//             eval_count           → tokens générés (la réponse)
		//             total_duration       → durée totale, en nanosecondes
		// ─────────────────────────────────────────────────────────────────────────────
		String corps = """
				{
				  "model": "%s",
				  "stream": false,
				  "think": false,
				  "messages": [
				    {"role": "user", "content": "Explique en une phrase ce qu'est une franchise en assurance."}
				  ]
				}
				""".formatted(MODELE);

		String reponse = appeler(corps);
		System.out.println(reponse);

		// ─────────────────────────────────────────────────────────────────────────────
		// EXERCICE 2 : n'afficher que l'essentiel.
		//   Écrivez extraireTexte(reponse) et extraireEntier(reponse, "eval_count")
		//   pour afficher : la réponse, puis "tokens envoyés : X / générés : Y".
		//   Indice : sans librairie JSON, une expression régulière suffit pour cet exercice.
		//   (En vrai projet, on laisse Jackson ou Spring AI faire ce travail.)
		// ─────────────────────────────────────────────────────────────────────────────

		// TODO

		// ─────────────────────────────────────────────────────────────────────────────
		// EXERCICE 3 : le message "system".
		//   Ajoutez AVANT le message user :
		//     {"role": "system", "content": "Tu es un gestionnaire sinistres. Réponds en 20 mots maximum, sans jargon."}
		//   Comparez la réponse avec celle de l'exercice 1. Qu'est-ce qui a changé ?
		// ─────────────────────────────────────────────────────────────────────────────

		// TODO

		// ─────────────────────────────────────────────────────────────────────────────
		// EXERCICE 4 : l'API n'a PAS de mémoire.
		//   a) Appel 1 : "Bonjour, mon numéro de dossier est SIN-2026-0042."
		//      Appel 2 (nouvelle requête) : "Quel est mon numéro de dossier ?"
		//      → Que répond le modèle ?
		//   b) Refaites l'appel 2 en renvoyant TOUT l'historique :
		//      user (appel 1), assistant (sa réponse à l'appel 1), user (la question).
		//      → Et maintenant ? Regardez aussi prompt_eval_count : que remarquez-vous ?
		// ─────────────────────────────────────────────────────────────────────────────

		// TODO

		// ─────────────────────────────────────────────────────────────────────────────
		// EXERCICE 5 : la température.
		//   Ajoutez dans la requête : "options": {"temperature": 0}
		//   Demandez 3 fois de suite : "Propose un nom pour une application d'assurance."
		//   Recommencez avec "temperature": 1.5. Notez la différence.
		//   → Quelle température choisiriez-vous pour extraire les montants d'une facture ? Pourquoi ?
		// ─────────────────────────────────────────────────────────────────────────────

		// TODO

		// ─────────────────────────────────────────────────────────────────────────────
		// BONUS : les tokens.
		//   Envoyez la même phrase en français puis en anglais, et comparez prompt_eval_count.
		//   Envoyez le contenu de docassist/exemples/facture-plombier.txt : combien de tokens ?
		// ─────────────────────────────────────────────────────────────────────────────

		// TODO
	}

	/** Envoie un corps JSON à Ollama et renvoie la réponse brute (JSON). */
	static String appeler(String corpsJson) throws Exception {
		HttpRequest requete = HttpRequest.newBuilder(URI.create(OLLAMA))
				.header("Content-Type", "application/json")
				.timeout(Duration.ofMinutes(3))
				.POST(HttpRequest.BodyPublishers.ofString(corpsJson))
				.build();

		long debut = System.currentTimeMillis();
		HttpResponse<String> reponse = CLIENT.send(requete, HttpResponse.BodyHandlers.ofString());
		System.out.printf("%n[HTTP %d en %d ms]%n", reponse.statusCode(), System.currentTimeMillis() - debut);
		return reponse.body();
	}

}
