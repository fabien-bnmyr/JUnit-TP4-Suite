package bowling;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Implémentation d'une partie de bowling pour plusieurs joueurs.
 * Chaque joueur dispose de sa propre instance de PartieMonoJoueur.
 */
public class PartieMultiJoueurs implements IPartieMultiJoueurs {

	private static final String FORMAT_PROCHAIN_TIR = "Prochain tir : joueur %s, tour n° %d, boule n° %d";
	private static final String MESSAGE_FIN = "Partie terminée";

	private final Map<String, PartieMonoJoueur> partiesParJoueur;
	private String[] joueurs;
	private int indexJoueurCourant;
	private boolean partieDemarree;

	public PartieMultiJoueurs() {
		this.partiesParJoueur = new LinkedHashMap<>();
		this.partieDemarree = false;
	}

	@Override
	public String demarreNouvellePartie(String[] nomsDesJoueurs) throws IllegalArgumentException {
		if (nomsDesJoueurs == null || nomsDesJoueurs.length == 0) {
			throw new IllegalArgumentException("Il faut au moins un joueur pour démarrer la partie.");
		}

		partiesParJoueur.clear();
		for (String nom : nomsDesJoueurs) {
			if (nom == null || nom.isBlank()) {
				throw new IllegalArgumentException("Le nom d'un joueur ne peut pas être vide.");
			}
			if (partiesParJoueur.containsKey(nom)) {
				throw new IllegalArgumentException("Les noms des joueurs doivent être distincts : " + nom);
			}
			partiesParJoueur.put(nom, new PartieMonoJoueur());
		}

		this.joueurs = nomsDesJoueurs.clone();
		this.indexJoueurCourant = 0;
		this.partieDemarree = true;

		return formaterMessageProchainTir();
	}

	@Override
	public String enregistreLancer(int nombreDeQuillesAbattues) throws IllegalStateException {
		if (!partieDemarree) {
			throw new IllegalStateException("La partie n'est pas démarrée.");
		}
		if (estTerminee()) {
			throw new IllegalStateException("La partie est déjà terminée.");
		}

		String nomJoueurActuel = joueurs[indexJoueurCourant];
		PartieMonoJoueur partieActuelle = partiesParJoueur.get(nomJoueurActuel);

		boolean tourContinue = partieActuelle.enregistreLancer(nombreDeQuillesAbattues);

		if (!tourContinue) {
			indexJoueurCourant = (indexJoueurCourant + 1) % joueurs.length;
		}

		if (estTerminee()) {
			return MESSAGE_FIN;
		}

		return formaterMessageProchainTir();
	}

	@Override
	public int scorePour(String nomDuJoueur) throws IllegalArgumentException {
		if (!partieDemarree || !partiesParJoueur.containsKey(nomDuJoueur)) {
			throw new IllegalArgumentException("Le joueur " + nomDuJoueur + " ne participe pas à cette partie.");
		}
		return partiesParJoueur.get(nomDuJoueur).score();
	}

	private boolean estTerminee() {
		String dernierJoueur = joueurs[joueurs.length - 1];
		return partiesParJoueur.get(dernierJoueur).estTerminee();
	}

	private String formaterMessageProchainTir() {
		String nomProchain = joueurs[indexJoueurCourant];
		PartieMonoJoueur partieProchaine = partiesParJoueur.get(nomProchain);
		return String.format(
				FORMAT_PROCHAIN_TIR,
				nomProchain,
				partieProchaine.numeroTourCourant(),
				partieProchaine.numeroProchainLancer()
		);
	}

}